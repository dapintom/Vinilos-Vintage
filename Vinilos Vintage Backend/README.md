# Vinilos Vintage Backend
Java 21, Maven, Spring Boot. Ejecutar VinilosVintageApplication en IntelliJ o mvn spring-boot:run. H2: http://localhost:8080/h2-console, JDBC jdbc:h2:file:./data/vinilosvintage, sa, contraseña vacía. Swagger: http://localhost:8080/swagger-ui.html. Usuarios locales: admin@vinilosvintage.cl / Admin123; vendedor@vinilosvintage.cl / Vendedor123. Solo pruebas locales. POST /api/ordenes guarda cliente, orden, detalles, pago simulado y stock en una transacción. Imágenes SVG ilustrativas, precios y formatos de demostración. No JWT.


## Permisos de inventario
Solo ADMIN puede modificar manualmente el stock. VENDEDOR consulta catálogo, ventas y boletas; las compras descuentan stock automáticamente. PATCH /api/productos/{id}/stock devuelve 403 para VENDEDOR y 401 sin sesión.
