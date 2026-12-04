# Respira y Sigue — Frontend (solo diseño)

Este repositorio es **solo para el diseño**: plantillas HTML con Thymeleaf y CSS.
Toda la lógica está en Laravel ([respira-y-sigue-backend](https://github.com/Jei-98/respira-y-sigue-backend)).

El único archivo Java es `src/main/java/co/respirasigue/frontend/puente/PuenteController.java` (el **puente**).
Pide a Laravel los datos de cada página y le envía los formularios. **No se modifica**, salvo para agregar la ruta de una página nueva.

## Cómo encenderlo

Con los dos repos clonados lado a lado en `C:\dev\respira`:

    cd C:\dev\respira\respira-y-sigue-backend
    docker compose up --build

- Página: http://localhost:8080
- Correos de prueba: http://localhost:8025

Para diseñar **no hace falta Docker**: abre el `.html` con doble clic y ve el diseño con el texto de ejemplo.

## Reglas para Front 1 y Front 2

- Solo se tocan archivos dentro de `src/main/resources/templates/` (los `.html`) y `src/main/resources/static/` (CSS e imágenes). **Nunca** archivos `.java`, `pom.xml` ni `Dockerfile`.
- **Sin JavaScript.** Todo se hace con HTML, CSS y atributos de Thymeleaf (`th:text`, `th:each`, `th:if`, `th:href`, `th:action`).
- Escribe texto de ejemplo dentro de cada etiqueta, así puedes abrir el `.html` con doble clic y ver el diseño:
  `<h2 th:text="${ejercicio.titulo}">Respiración 4-7-8</h2>`
- Enlaza el CSS así:
  `<link rel="stylesheet" href="../static/css/estilos.css" th:href="@{/css/estilos.css}">`
- Respeta **exactamente** los nombres de la tabla de abajo: Laravel envía los datos con esos nombres.
- En todas las páginas también tienes: `${usuario}` (o `null` si no ha iniciado sesión), `${mensaje}` (éxito), `${error}` (error general), `${errores}` (un mensaje por campo, por ejemplo `${errores['email']}`) y `${viejo}` (lo que la persona había escrito antes de un error, sin contraseñas).
- `estilos.css` es para lo común (lo hace D1). Cada página nueva usa su propio CSS (`css/cuenta.css`, `css/ejercicios.css`…) para no chocar.
- Las vistas actuales de la versión Laravel están en `resources/views` del repo del backend, y sus estilos en `public/css`: úsalas como base.
- Trabaja en una rama (por ejemplo `diseno/D3-inicio`) y abre un pull request hacia `main`. Lo revisa Back 1 o Back 2.

## Contrato de plantillas

Todas las rutas de archivo empiezan en `src/main/resources/templates/`.

| Tarea | Archivo | Datos que recibe | Formulario |
|---|---|---|---|
| D1 | `fragments/layout.html` y `static/css/estilos.css` | `usuario` (o `null`), `mensaje`, `error` | `POST /logout` |
| D2 | `login.html` | `error` | `POST /login`: `email`, `password` |
| D2 | `registro.html` | `errores` (campo → mensaje) | `POST /registro`: `name`, `email`, `password`, `password_confirmation` |
| D2 | `olvide-contrasena.html` | `mensaje` | `POST /olvide-contrasena`: `email` |
| D2 | `restablecer.html` | `token`, `email`, `errores` | `POST /restablecer`: `token`, `email`, `password`, `password_confirmation` |
| D3 | `index.html` | `frase`, `animoHoy` (1 a 5 o `null`), `resultado` (`mensaje`, `sugerencia.titulo`, `sugerencia.url`) | `POST /animo`: `valor` (1 a 5), `nota` |
| D4 | `recordatorios.html` | `recordatorios` (`id`, `icono`, `titulo`, `hora`, `dias`, `notificarCorreo`, `activo`) | `POST /recordatorios`: `titulo`, `hora`, `icono`, `dias[]`, `notificar_correo` · `POST /recordatorios/{id}/alternar`, `/eliminar`, `/probar` |
| D5 | `ejercicios.html` | `ejercicios` (`id`, `titulo`, `categoria`, `descripcion`, `duracionMinutos`, `favorito`), `racha`, `categoria`, `buscar` | `GET /ejercicios`: `categoria`, `buscar` · `POST /ejercicios/{id}/favorito` |
| D5 | `ejercicio-detalle.html` | `ejercicio` (`titulo`, `descripcion`, `instrucciones`, `duracionMinutos`, `categoria`) | `POST /ejercicios/{id}/completar`: `animo_despues`, `minutos` |
| D6 | `dashboard.html` | `usuario`, `animoHoy`, `racha`, `proximoRecordatorio` (`titulo`, `hora`), `sugerencia` (`titulo`, `url`), `historial` (`dia`, `valor`) | — |
| D6 | `perfil.html` | `usuario` (`name`, `email`) | `POST /perfil`: `name` |
| D7 | `recursos.html` | `recursos` (`id`, `titulo`, `tipo`, `icono`, `descripcion`, `minutosLectura`, `favorito`), `recomendados`, `pagina`, `totalPaginas`, `tipo`, `buscar` | `GET /recursos`: `tipo`, `buscar`, `page` · `POST /recursos/{id}/favorito` |
| D7 | `recurso-detalle.html` | `recurso` (`titulo`, `tipo`, `contenido`, `url`, `embedUrl`) | — |
| D8 | `test-emocional.html` | `preguntas` (`id`, `texto`, `opciones` con `valor` y `texto`) | `POST /test-emocional`: un grupo de radios `p` + id por pregunta (`p1`, `p2`…) |
| D8 | `test-emocional-resultado.html` | `test` (`puntaje`, `nivel`, `mensaje`) | — |
| D9 | `ayuda.html` y `error/404.html` | `lineas` (`nombre`, `telefono`, `descripcion`, `url`) | — |

Si alguien necesita un dato nuevo, primero se agrega a esta tabla y se avisa al equipo: Laravel lo envía y diseño lo usa.
