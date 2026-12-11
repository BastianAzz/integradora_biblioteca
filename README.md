# Biblioteca: proyecto integrador

Bot de Telegram -> servicio-principal (Spring + MySQL) -> servicio-multas (Spring)

- URL servicio principal: http://localhost:8080
- URL servicio de multas: http://localhost:8081
- Username del bot: Integradora_Bastianbot
- Credenciales de prueba (Basic Auth): admin / Biblioteca2026

## Tarifa de multa por dia
Infantil $3, General $5, Referencia $10

## Endpoints
GET /api/libros, GET /api/libros/{id}, GET /api/autores, GET /api/autores/{id}/libros
POST /api/libros (Basic Auth): {"titulo":"...","seccion":"General","autorId":1}
Multas: GET /api/multas?seccion=Infantil&dias=3

## Como correr el bot
1. Crea bot-telegram/token.txt con el token de BotFather y bot-telegram/credenciales.txt con usuario:contrasena.
2. Pon el username del bot en ConexionBot.java y la URL del principal en ClienteApi.java.
3. Corre la clase Main.