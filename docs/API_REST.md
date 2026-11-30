# API REST — Ferretería "Don Pepe" (`/api/v1`)

Base: `http://localhost:8080/ferreteria-donpepe/api/v1` · Formato: JSON (UTF-8) · Implementación: Jakarta RESTful
Web Services 3.1 (JAX-RS, Jersey en GlassFish) + JSON Binding 3.0 (Yasson).

## Convenciones aplicadas

| Buena práctica | Cómo se aplica |
|---|---|
| Recursos con sustantivos en plural | `/productos`, `/categorias`, `/entradas`, `/ventas` |
| El método HTTP indica la acción | GET consulta · POST crea · PUT actualiza · DELETE da de baja |
| Versión en la URL | `/api/v1` (un cambio incompatible sería `/api/v2`) |
| Sub-recursos para relaciones | `/categorias/{id}/productos` |
| Filtros con parámetros de consulta | `/productos?q=martillo&stockBajo=true` |
| Códigos de estado con significado | 200, 201 + `Location`, 204, 400, 401, 404, 409, 500 |
| Errores con un formato único | `{ "estado", "error", "codigo", "mensaje", "ruta", "fecha" }` (`ErrorApiMapper`) |
| Sin sesión (stateless) | Cada petición protegida envía la cabecera `X-API-Key` (`ApiKeyFilter`) |
| No exponer datos internos | El precio de compra no sale en el JSON (`@JsonbTransient`) |
| CORS | Otras páginas web pueden consumir la API desde el navegador (`CorsFilter`) |

## Ejemplos (curl)

```bash
B=http://localhost:8080/ferreteria-donpepe/api/v1

# Consultas públicas (RN15)
curl $B/productos
curl "$B/productos?q=martillo"
curl "$B/productos?stockBajo=true"
curl $B/productos/1
curl $B/categorias/3/productos

# Crear (201 Created + cabecera Location)
curl -i -X POST $B/productos -H "Content-Type: application/json" -H "X-API-Key: donpepe-2026" \
     -d '{"codigo":"HM-010","nombre":"Wincha 5 m","idCategoria":1,"marca":"Stanley",
          "precioCompra":12.50,"precioVenta":19.90,"stock":10,"stockMinimo":3}'

# Actualizar (200) y dar de baja (204)
curl -i -X PUT $B/productos/15 -H "Content-Type: application/json" -H "X-API-Key: donpepe-2026" \
     -d '{"codigo":"HM-010","nombre":"Wincha 5 m magnética","idCategoria":1,"precioCompra":12.50,
          "precioVenta":21.50,"stock":10,"stockMinimo":3}'
curl -i -X DELETE $B/productos/15 -H "X-API-Key: donpepe-2026"

# Datos protegidos
curl -H "X-API-Key: donpepe-2026" "$B/ventas?desde=2026-11-01&hasta=2026-11-30"
curl -H "X-API-Key: donpepe-2026" $B/entradas/1
```

En Windows (PowerShell) se puede usar `curl.exe` con las mismas opciones, o Postman: método, URL, pestaña
*Headers* (`X-API-Key`) y pestaña *Body → raw → JSON*.

## Respuestas de ejemplo

`GET /productos/1` → **200 OK**
```json
{"idProducto":1,"codigo":"HM-001","nombre":"Martillo de uña 16 oz","idCategoria":1,
 "nombreCategoria":"Herramientas manuales","marca":"Stanley","unidadMedida":"UNIDAD","precioVenta":35.00,
 "stock":25,"stockMinimo":5,"stockBajo":false,"estado":"ACTIVO","fechaRegistro":"2026-11-29T19:15:34"}
```

`GET /productos/999` → **404 Not Found**
```json
{"estado":404,"error":"Not Found","codigo":"PRD","mensaje":"El producto no existe.",
 "ruta":"/productos/999","fecha":"2026-11-29T19:16:04"}
```

`POST /productos` con un código repetido → **409 Conflict** (regla RN01) · con precio negativo → **400 Bad Request**
(RN11) · sin `X-API-Key` → **401 Unauthorized** · con JSON mal escrito → **400 Bad Request** (`codigo: "JSON"`).
