# NOVA-AI-MCP

Servidor MCP remoto para listar, leer y escribir archivos en `Reiner955dev/NOVA-AI`.

## Despliegue en Render

Este repositorio debe contener `server.js`, `package.json` y `render.yaml`.
Render detectará `render.yaml` al crear un servicio desde el repositorio.

Configura estas variables privadas en Render:
- `GITHUB_APP_ID`: App ID de NOVA-AI-MCP.
- `GITHUB_PRIVATE_KEY`: contenido completo del archivo `.pem` descargado de GitHub.
- `GITHUB_REPOSITORY`: `Reiner955dev/NOVA-AI`.
- `MCP_ACCESS_TOKEN`: crea una contraseña aleatoria larga, privada y única.

No subas el archivo `.pem` ni el token al repositorio. El endpoint MCP será `/mcp` y requiere `Authorization: Bearer <MCP_ACCESS_TOKEN>`.
