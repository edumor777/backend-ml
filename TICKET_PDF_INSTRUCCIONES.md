# Descarga de ticket PDF

Se agregó el endpoint protegido:

```http
GET /api/v1/ventas/{id}/ticket
Authorization: Bearer <token>
```

Reglas:

- El cliente solo puede descargar tickets de sus propias compras.
- El administrador puede descargar el ticket de cualquier venta.
- La venta debe estar en estado `PAGADO`.
- La respuesta se descarga como `mercadito-libre-ticket-{id}.pdf`.

## Frontend

Agrega este método en `apiService.js`:

```javascript

descargarTicket: async (idVenta) => {
  const token = localStorage.getItem('token');
  const response = await fetch(`${API_URL}ventas/${idVenta}/ticket`, {
    headers: { Authorization: `Bearer ${token}` },
  });

  if (!response.ok) {
    const mensaje = await response.text();
    throw new Error(mensaje || 'No fue posible descargar el ticket.');
  }

  const blob = await response.blob();
  const url = window.URL.createObjectURL(blob);
  const enlace = document.createElement('a');
  enlace.href = url;
  enlace.download = `mercadito-libre-ticket-${idVenta}.pdf`;
  document.body.appendChild(enlace);
  enlace.click();
  enlace.remove();
  window.URL.revokeObjectURL(url);
},
```

Muestra el botón únicamente cuando `venta.estadoPago === 'PAGADO'`:

```jsx
<button onClick={() => apiService.descargarTicket(venta.id)}>
  Descargar ticket PDF
</button>
```
