# Makers Crédito

Prueba técnica full-stack para gestionar solicitudes de préstamos. Un cliente puede crear y consultar sus solicitudes; un administrador puede revisarlas, aprobarlas o rechazarlas. La solución usa Spring Boot, Angular y NgRx.

## Cómo ejecutar

Requisitos: Java 21, Maven 3.9+ y Node.js `^22.22.3`, `^24.15.0` o `^26.0.0`.

Backend:

```bash
cd backend
mvn spring-boot:run
```

Frontend, en otra terminal:

```bash
cd frontend
npm install
npm run dev
```

Abre `http://localhost:5173`.

| Perfil | Correo | Contraseña |
|---|---|---|
| Cliente | `usuario@test.com` | `123` |
| Administrador | `admin@test.com` | `123` |
