package co.respirasigue.frontend.puente;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * PUENTE entre las plantillas (HTML + CSS) y Laravel.
 *
 * Aqui NO hay logica de Respira y Sigue: toda la logica vive en Laravel.
 * Este archivo solo hace dos cosas:
 *
 *  1. Mostrar una pagina (GET):
 *     pide a Laravel  GET /api/paginas/<ruta>  y Laravel responde
 *     { "vista": "ejercicios", "datos": { ... } }.
 *     El puente pinta templates/<vista>.html con esos datos.
 *
 *  2. Enviar un formulario (POST):
 *     manda los campos a Laravel  POST /api/acciones/<ruta>  y Laravel responde
 *     { "redirigir": "/ejercicios", "flash": { "mensaje": "..." } }.
 *     El puente redirige a esa pagina mostrando el mensaje.
 *     Si Laravel responde "token", se guarda la sesion; si responde
 *     "cerrarSesion": true, se cierra.
 *
 * Para agregar una pagina o un formulario nuevo, SOLO hay que agregar su ruta
 * en una de las dos listas de abajo (PAGINAS o ACCIONES). No toquen nada mas.
 *
 * 3. Descargar un archivo (GET /perfil/reporte): Laravel genera el PDF
 *    en  GET /api/archivos/reporte  y el puente lo entrega tal cual.
 */
@Controller
public class PuenteController {

    private static final String TOKEN = "token";

    private final RestClient api;
    private final String apiUrl;

    public PuenteController(@Value("${api.url}") String apiUrl) {
        this.apiUrl = apiUrl.endsWith("/") ? apiUrl.substring(0, apiUrl.length() - 1) : apiUrl;
        this.api = RestClient.create();
    }

    // ------------------------------------------------------------------
    // 1. PAGINAS (GET). Agreguen aqui la ruta de cada pagina nueva.
    // ------------------------------------------------------------------
    @GetMapping({
            "/", "/login", "/registro", "/olvide-contrasena", "/restablecer",
            "/dashboard", "/perfil",
            "/ejercicios", "/ejercicios/{id}",
            "/recursos", "/recursos/{id}",
            "/recordatorios",
            "/test-emocional", "/test-emocional/resultado/{id}",
            "/ayuda",
            // Administrador (solo usuarios con permiso; Laravel responde 403 a los demas)
            "/admin", "/admin/{seccion}", "/admin/{seccion}/nuevo", "/admin/{seccion}/{id}/editar"
    })
    public String pagina(HttpServletRequest request, HttpSession session, Model model) {
        String ruta = request.getRequestURI();
        if (ruta.equals("/")) {
            ruta = "/inicio";
        }
        String query = request.getQueryString();
        URI uri = URI.create(apiUrl + "/paginas" + ruta + (query != null ? "?" + query : ""));

        Map<String, Object> respuesta;
        try {
            respuesta = api.get()
                    .uri(uri)
                    .accept(MediaType.APPLICATION_JSON)
                    .headers(h -> ponerToken(h, session))
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});
        } catch (RestClientResponseException e) {
            int estado = e.getStatusCode().value();
            if (estado == 401) {
                session.removeAttribute(TOKEN);
                return "redirect:/login";
            }
            if (estado == 403 || estado == 404) {
                throw new ResponseStatusException(HttpStatus.valueOf(estado));
            }
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Laravel respondio " + estado);
        }

        if (respuesta == null || !(respuesta.get("vista") instanceof String vista)
                || !vista.matches("[a-z0-9/\\-]+")) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Laravel no indico una vista valida");
        }

        // Los mensajes que vienen de un formulario (flash) tienen prioridad.
        if (respuesta.get("datos") instanceof Map<?, ?> datos) {
            datos.forEach((clave, valor) -> {
                String nombre = String.valueOf(clave);
                if (!model.containsAttribute(nombre)) {
                    model.addAttribute(nombre, valor);
                }
            });
        }
        return vista;
    }

    // ------------------------------------------------------------------
    // 2. FORMULARIOS (POST). Agreguen aqui la ruta de cada formulario nuevo.
    // ------------------------------------------------------------------
    @PostMapping({
            "/login", "/registro", "/logout", "/olvide-contrasena", "/restablecer",
            "/animo", "/perfil",
            "/ejercicios/{id}/completar", "/ejercicios/{id}/favorito",
            "/recursos/{id}/favorito",
            "/recordatorios", "/recordatorios/{id}/alternar",
            "/recordatorios/{id}/eliminar", "/recordatorios/{id}/probar",
            "/test-emocional",
            // Administrador: crear, guardar cambios y eliminar
            "/admin/{seccion}", "/admin/{seccion}/{id}", "/admin/{seccion}/{id}/eliminar"
    })
    public String accion(HttpServletRequest request, HttpSession session, RedirectAttributes flash) {
        String ruta = request.getRequestURI();
        Map<String, Object> campos = leerCampos(request);

        try {
            Map<String, Object> respuesta = api.post()
                    .uri(URI.create(apiUrl + "/acciones" + ruta))
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .headers(h -> ponerToken(h, session))
                    .body(campos)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});
            if (respuesta == null) {
                respuesta = Map.of();
            }

            if (Boolean.TRUE.equals(respuesta.get("cerrarSesion"))) {
                session.removeAttribute(TOKEN);
            }
            if (respuesta.get("token") instanceof String token) {
                session.setAttribute(TOKEN, token);
            }
            if (respuesta.get("flash") instanceof Map<?, ?> mensajes) {
                mensajes.forEach((clave, valor) -> flash.addFlashAttribute(String.valueOf(clave), valor));
            }
            return "redirect:" + destinoSeguro(respuesta.get("redirigir"), "/");

        } catch (RestClientResponseException e) {
            int estado = e.getStatusCode().value();
            if (estado == 401) {
                session.removeAttribute(TOKEN);
                flash.addFlashAttribute("error", "Tu sesion termino. Entra de nuevo.");
                return "redirect:/login";
            }
            if (estado == 422) {
                // Errores de validacion de Laravel: { "message": "...", "errors": { "email": ["..."] } }
                flash.addFlashAttribute("errores", erroresDeValidacion(e));
                flash.addFlashAttribute("viejo", sinContrasenas(campos));
                return "redirect:" + paginaAnterior(request);
            }
            flash.addFlashAttribute("error", "Algo salio mal. Intenta de nuevo en un momento.");
            return "redirect:" + paginaAnterior(request);
        }
    }

    // ------------------------------------------------------------------
    // 3. ARCHIVOS (descargas). Laravel genera el archivo y el puente lo entrega tal cual.
    // ------------------------------------------------------------------
    @GetMapping("/perfil/reporte")
    public ResponseEntity<byte[]> reporte(HttpSession session) {
        try {
            ResponseEntity<byte[]> respuesta = api.get()
                    .uri(URI.create(apiUrl + "/archivos/reporte"))
                    // JSON primero: asi, si la sesion vencio, Laravel responde 401 en vez de redirigir
                    .accept(MediaType.APPLICATION_JSON, MediaType.APPLICATION_PDF)
                    .headers(h -> ponerToken(h, session))
                    .retrieve()
                    .toEntity(byte[].class);

            String disposicion = respuesta.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION);
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            disposicion != null ? disposicion : "attachment; filename=\"reporte-respira-y-sigue.pdf\"")
                    .body(respuesta.getBody());

        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 401) {
                session.removeAttribute(TOKEN);
                return ResponseEntity.status(HttpStatus.FOUND).location(URI.create("/login")).build();
            }
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "No se pudo generar el reporte");
        }
    }

    // ------------------------------------------------------------------
    // Ayudas internas
    // ------------------------------------------------------------------

    private void ponerToken(HttpHeaders headers, HttpSession session) {
        if (session.getAttribute(TOKEN) instanceof String token) {
            headers.setBearerAuth(token);
        }
    }

    /** Convierte los campos del formulario. Un campo llamado "dias[]" siempre se envia como lista. */
    private Map<String, Object> leerCampos(HttpServletRequest request) {
        Map<String, Object> campos = new LinkedHashMap<>();
        request.getParameterMap().forEach((nombre, valores) -> {
            if (nombre.endsWith("[]")) {
                campos.put(nombre.substring(0, nombre.length() - 2), Arrays.asList(valores));
            } else if (valores.length == 1) {
                campos.put(nombre, valores[0]);
            } else {
                campos.put(nombre, Arrays.asList(valores));
            }
        });
        return campos;
    }

    /** Deja un solo mensaje por campo: { "email": "El correo es obligatorio." }. */
    private Map<String, String> erroresDeValidacion(RestClientResponseException e) {
        Map<String, String> errores = new LinkedHashMap<>();
        try {
            Map<?, ?> cuerpo = e.getResponseBodyAs(Map.class);
            if (cuerpo != null && cuerpo.get("errors") instanceof Map<?, ?> porCampo) {
                porCampo.forEach((campo, mensajes) -> {
                    if (mensajes instanceof List<?> lista && !lista.isEmpty()) {
                        errores.put(String.valueOf(campo), String.valueOf(lista.get(0)));
                    } else {
                        errores.put(String.valueOf(campo), String.valueOf(mensajes));
                    }
                });
            }
        } catch (RuntimeException ignorado) {
            // Si Laravel no mando el formato esperado, se muestra un error general.
        }
        if (errores.isEmpty()) {
            errores.put("general", "Revisa los datos del formulario.");
        }
        return errores;
    }

    /** Lo escrito en el formulario, para volver a llenarlo; nunca las contrasenas. */
    private Map<String, Object> sinContrasenas(Map<String, Object> campos) {
        Map<String, Object> copia = new LinkedHashMap<>(campos);
        new ArrayList<>(copia.keySet()).forEach(campo -> {
            if (campo.toLowerCase().contains("password")) {
                copia.remove(campo);
            }
        });
        return copia;
    }

    /** Solo permite redirigir dentro del mismo sitio. */
    private String destinoSeguro(Object destino, String porDefecto) {
        if (destino instanceof String d && d.startsWith("/") && !d.startsWith("//")) {
            return d;
        }
        return porDefecto;
    }

    /** La pagina desde la que se envio el formulario (para volver a ella con los errores). */
    private String paginaAnterior(HttpServletRequest request) {
        String referer = request.getHeader(HttpHeaders.REFERER);
        if (referer != null) {
            try {
                URI uri = URI.create(referer);
                String ruta = uri.getRawPath();
                if (uri.getRawQuery() != null) {
                    ruta += "?" + uri.getRawQuery();
                }
                return destinoSeguro(ruta, "/");
            } catch (IllegalArgumentException ignorado) {
                // referer raro: volvemos al inicio
            }
        }
        return "/";
    }
}
