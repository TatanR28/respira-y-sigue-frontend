# Respira y Sigue — Frontend (Spring Boot + Thymeleaf)

Este proyecto es **solo la presentación**: páginas HTML (Thymeleaf) y CSS.
Toda la lógica, la base de datos y los correos viven en el backend (Laravel).

```
Navegador ──► Spring Boot :8080 ──► Laravel :8000/api ──► MySQL
              (este proyecto)        (respira-y-sigue-backend)
```

## Cómo se levanta

Las dos carpetas deben estar una al lado de la otra:

```
C:\dev\respira\
├── respira-y-sigue-backend\    ← aquí está docker-compose.yml
└── respira-y-sigue-frontend\   ← este proyecto
```

Desde la carpeta del **backend**:

```bash
docker compose up -d --build
```

Luego abre:

| Qué | Dirección |
|---|---|
| La app | http://localhost:8080 |
| Correos de prueba (Mailpit) | http://localhost:8025 |

Usuario de prueba: `test@example.com` / `password`

## Cómo funciona el puente

Todo está en `src/main/java/co/respirasigue/frontend/puente/PuenteController.java`.

* **Ver una página (GET)**: el puente pide a Laravel `GET /api/paginas/<ruta>`.
  Laravel responde `{ "vista": "ejercicios", "datos": {...} }` y el puente pinta
  `templates/ejercicios.html` con esos datos.
* **Enviar un formulario (POST)**: el puente manda los campos a
  `POST /api/acciones/<ruta>`. Laravel responde a dónde ir (`redirigir`) y qué
  mensaje mostrar (`flash`).
* Si la sesión venció (401), lleva a `/login`. Si hay errores de validación (422),
  vuelve al formulario con los errores (`errores`) y lo que se había escrito (`viejo`).

## Páginas

| Ruta | Plantilla | Necesita sesión |
|---|---|---|
| `/` | `index.html` | No |
| `/login`, `/registro` | `login.html`, `registro.html` | No |
| `/olvide-contrasena`, `/restablecer` | `olvide-contrasena.html`, `restablecer.html` | No |
| `/ayuda` | `ayuda.html` | No |
| `/dashboard` | `dashboard.html` | Sí |
| `/perfil` | `perfil.html` | Sí |
| `/ejercicios`, `/ejercicios/{id}` | `ejercicios.html`, `ejercicio-detalle.html` | Sí |
| `/recursos`, `/recursos/{id}` | `recursos.html`, `recurso-detalle.html` | Sí |
| `/recordatorios` | `recordatorios.html` | Sí |
| `/test-emocional`, `/test-emocional/resultado/{id}` | `test-emocional.html`, `test-emocional-resultado.html` | Sí |
| errores | `error/404.html`, `error/403.html`, `error.html` | — |

Las piezas que se repiten (menú lateral, mensajes, aviso y botón ☰) están en
`templates/fragments/comunes.html`.

## Estilos

* `static/css/*.css`: los estilos originales de cada página.
* `static/css/extras.css`: lo nuevo (mensajes, caritas de ánimo, gráfica, favoritos,
  buscador, paginación, líneas de ayuda).

## Agregar una página nueva

1. En Laravel: crear la ruta `GET /api/paginas/<ruta>` que responda con `pagina('<vista>', [...])`.
2. Aquí: crear `templates/<vista>.html` y agregar la ruta en la lista `@GetMapping` del puente.
