# Sistema Automatico de Gestion de Inventario y Abastecimiento

Proyecto academico para la Ferreteria El Tornillo Feliz.

## Tecnologias

- Java 21
- Spring Boot 3.5.14
- Spring Security 6
- JWT
- PostgreSQL 16
- JPA / Hibernate
- Bean Validation
- MapStruct
- Swagger / OpenAPI
- Apache POI para reportes Excel

## Estructura principal

```text
src/main/java/com/tornillofeliz/inventario
|-- config              # OpenAPI
|-- controller          # Endpoints REST sin reglas de seguridad embebidas
|-- domain
|   |-- entity          # Entidades JPA
|   `-- enums           # Roles, tipos de movimiento, alertas
|-- dto                 # DTOs de entrada y salida
|-- exception           # Manejo global de errores
|-- mapper              # MapStruct
|-- repository          # Spring Data JPA
|-- security            # JWT, filtros y reglas de autorizacion
`-- service             # Reglas de negocio
```

## Configuracion

La aplicacion no inserta usuarios, productos, proveedores ni movimientos de ejemplo al iniciar.
Toda la informacion debe existir en la base de datos o cargarse mediante la API.

Variables recomendadas:

```bash
DB_URL=jdbc:postgresql://localhost:5432/tornillo_feliz
DB_USERNAME=postgres
DB_PASSWORD=postgres
JWT_SECRET=base64-secret-de-al-menos-32-bytes
JWT_EXPIRATION_MS=86400000
```

## Ejecucion rapida

1. Levantar PostgreSQL:

```bash
docker compose up -d
```

2. Ejecutar la aplicacion:

```bash
mvn spring-boot:run
```

3. Abrir el frontend:

```text
http://localhost:8080/login.html
```

4. Abrir Swagger:

```text
http://localhost:8080/swagger-ui/index.html
```

## Primer usuario

Como no hay datos estaticos, debes crear el primer usuario administrador directamente en la base de datos o con un script operativo propio. Despues de eso, el endpoint `/api/v1/auth/register` queda protegido para usuarios con rol `ADMIN`.

Roles soportados:

- `ADMIN`
- `COMPRAS`
- `VENDEDOR`
- `CONTADOR`

## Flujo basico

1. Iniciar sesion en `/api/v1/auth/login`.
2. Copiar el token recibido.
3. En Swagger, presionar Authorize y pegar: `Bearer TOKEN`.
4. Probar modulos segun rol:
   - ADMIN: usuarios, productos, proveedores, compras, ventas, abastecimiento, alertas, movimientos, dashboard y reportes Excel.
   - COMPRAS: registrar compras, consultar alertas y gestionar abastecimiento.
   - VENDEDOR: registrar ventas y consultar stock de productos.
   - CONTADOR: consultar productos en solo lectura, visualizar metricas financieras, movimientos y exportar Excel.

El dashboard muestra metricas y graficos con datos reales de movimientos: ventas del dia, semana, mes, ganancia estimada mensual, ventas de los ultimos seis meses y productos con mas o menos ventas. Si no hay productos o movimientos cargados en la base de datos, los paneles aparecen vacios o en cero.

## Ejemplo de login

```json
{
  "email": "usuario@empresa.com",
  "password": "contrasena-segura"
}
```

## Endpoints principales

| Modulo | Ruta base |
|---|---|
| Autenticacion | `/api/v1/auth` |
| Usuarios | `/api/v1/usuarios` |
| Productos | `/api/v1/productos` |
| Proveedores | `/api/v1/proveedores` |
| Producto-Proveedor | `/api/v1/producto-proveedores` |
| Compras | `/api/v1/compras` |
| Ventas | `/api/v1/ventas` |
| Alertas | `/api/v1/alertas` |
| Movimientos | `/api/v1/movimientos` |
| Dashboard | `/api/v1/dashboard` |
| Reportes | `/api/v1/reportes` |
