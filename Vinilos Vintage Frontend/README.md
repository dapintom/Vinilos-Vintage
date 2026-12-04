# Vinilos Vintage Frontend
Ejecutar backend primero. npm install y npm run dev. Abrir http://localhost:5173 
Carrito independiente de sesión, persistido en localStorage. Pago simulado.


## Permisos de inventario
Solo ADMIN puede modificar manualmente el stock. VENDEDOR consulta catálogo, ventas y boletas.

las compras descuentan stock automáticamente. PATCH /api/productos/{id}/stock devuelve 403 para VENDEDOR y 401 sin sesión.
