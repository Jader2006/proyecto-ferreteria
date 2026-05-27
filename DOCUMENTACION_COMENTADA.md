# Documentacion comentada del proyecto

Esta guia comenta el proyecto archivo por archivo. Explica que hace cada bloque importante, que datos recibe, que datos devuelve y hacia donde se envia cada cosa.

## Raiz del proyecto

### `.gitignore`
- Ignora carpetas del IDE como `.idea/` y `.vscode/`.
- Ignora compilados como `target/`, `dist/` y `build/`.
- Ignora `.env` para que las credenciales reales no se suban a GitHub.
- Ignora ZIPs y archivos temporales.

### `.env.example`
- Plantilla de variables de entorno.
- `VITE_API_URL` indica la URL base del frontend hacia la API.
- `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` son usados por Spring Boot para conectarse a PostgreSQL.
- `JWT_SECRET` y `JWT_EXPIRATION_MS` configuran los tokens JWT.
- Este archivo no guarda secretos reales; solo muestra que variables se deben crear.

### `application.properties.example`
- Ejemplo alternativo de configuracion Spring.
- Muestra como declarar datasource, usuario, password, JPA y dialecto PostgreSQL.
- No lo usa directamente la app si `application.yml` esta presente; sirve como referencia.

### `docker-compose.yml`
- Levanta un contenedor PostgreSQL local.
- Crea la base `tornillo_feliz`.
- Usa `POSTGRES_PASSWORD` desde variable de entorno, y si no existe usa `change-me`.
- Monta `database/schema.sql` para crear tablas al iniciar una base nueva.

### `package-lock.json`
- Archivo minimo de Node/NPM.
- No controla el backend Java.
- Se conserva porque venia en el paquete original, pero el frontend actual usa HTML/CSS/JS plano.

### `README_COMPLETO.txt`
- Documento corto de referencia general del paquete.

## Base de datos

### `database/schema.sql`
- Elimina tablas existentes con `DROP TABLE IF EXISTS ... CASCADE`.
- Crea tablas:
  - `usuarios`: cuentas, roles y estado activo.
  - `proveedores`: datos de proveedores.
  - `productos`: catalogo, precio, stock actual y stock minimo.
  - `producto_proveedor`: relacion de abastecimiento entre producto y proveedor.
  - `movimientos`: compras, ventas y ajustes de inventario.
  - `alertas`: alertas por stock bajo o sin stock.
- Usa `CHECK` para validar enums como roles y tipos de movimiento.
- Crea indices para busquedas por codigo, nombre, fecha y estado.
- No inserta datos. Si la tabla aparece llena es porque los datos ya existen en la base o se crearon por API.

## Frontend standalone

Estos archivos estan en `frontend/`. Son utiles si quieres probar el frontend separado del backend. La copia servida por Spring esta en `tornillo-feliz-inventario/src/main/resources/static`.

### `frontend/login.html`
- Pantalla de inicio de sesion.
- Carga `style.css` para estilos y `script.js` para logica.
- Muestra el logo en `assets/logo.png`.
- Tiene un formulario con `email` y `password`.
- Al enviar el formulario, `script.js` llama a `POST /api/v1/auth/login`.
- Si el login funciona, guarda token y usuario en `localStorage` y redirige a `index.html`.

### `frontend/index.html`
- Panel principal despues del login.
- Sidebar:
  - `Panel`
  - `Usuarios`
  - `Productos`
  - `Proveedores`
  - `Compras y ventas`
  - `Abastecimiento`
  - `Alertas`
  - `Movimientos`
- Cada seccion tiene un `id` que `script.js` muestra u oculta segun rol.
- Formularios:
  - Producto: envia a `/api/v1/productos`.
  - Proveedor: envia a `/api/v1/proveedores`.
  - Usuario: envia a `/api/v1/usuarios`.
  - Venta: envia a `/api/v1/ventas`.
  - Compra: envia a `/api/v1/compras`.
  - Abastecimiento: envia a `/api/v1/producto-proveedores`.
- El boton de exportar Excel llama a `/api/v1/reportes/movimientos/excel`.

### `frontend/style.css`
- Define la apariencia visual del login y dashboard.
- Variables `:root` guardan colores, sombras y superficies.
- Bloques principales:
  - Login: `.login-body`, `.login-shell`, `.login-hero`, `.login-card`.
  - Layout: `.app-shell`, `.sidebar`, `.main`, `.topbar`.
  - Tablas y paneles: `.panel`, `.table-wrap`, `table`, `.badge`.
  - Modales: `.modal`, `.modal-card`, `.modal-actions`.
  - Graficos: `.analytics-panel`, `.bar-chart`, `.rank-chart`.
- No envia datos; solo controla presentacion responsive.

### `frontend/script.js`
- Define `API_BASE`.
  - Si corre desde `localhost:8080`, usa `/api/v1`.
  - Si corre por fuera, usa `http://localhost:8080/api/v1`.
- `state` guarda token, usuario, productos, proveedores, usuarios, alertas, movimientos y productividad.
- `initLogin()`:
  - Lee email/password.
  - Envia `POST /auth/login`.
  - Guarda `tf_token` y `tf_user`.
  - Redirige a `index.html`.
- `initApp()`:
  - Conecta eventos.
  - Aplica permisos por rol.
  - Carga datos iniciales desde la API.
- `applyRoleAccess()`:
  - ADMIN ve todo.
  - COMPRAS ve productos, proveedores, compras, abastecimiento y alertas.
  - VENDEDOR ve productos y ventas.
  - CONTADOR ve dashboard, productos y movimientos.
- `loadProducts()`, `loadSuppliers()`, `loadUsers()`, `loadMovements()`, `loadAlerts()`:
  - Consultan API y renderizan tablas.
- `loadProductivity()`:
  - Consulta `/dashboard/productividad`.
  - Alimenta graficos de ventas y productos.
- `saveSale()`:
  - Lee producto y cantidad.
  - Envia `POST /ventas`.
  - El backend descuenta stock y crea movimiento.
- `savePurchase()`:
  - Lee producto, proveedor, cantidad y precio.
  - Envia `POST /compras`.
  - El backend aumenta stock y crea movimiento.
- `saveUser()`:
  - Crea o edita usuarios en `/usuarios`.
- `downloadReport()`:
  - Descarga un blob Excel desde `/reportes/movimientos/excel`.
- `api()`:
  - Agrega `Authorization: Bearer TOKEN`.
  - Centraliza errores 401/403.

### `frontend/assets/logo.png`
- Logo usado en login y sidebar.
- No ejecuta logica; solo se carga como imagen.

## Backend Spring Boot

### `InventarioApplication.java`
- Punto de entrada.
- Ejecuta `SpringApplication.run(...)`.
- Desde aqui Spring levanta controladores, servicios, repositorios, seguridad y recursos estaticos.

## Configuracion

### `config/OpenApiConfig.java`
- Configura Swagger/OpenAPI.
- Sirve para documentar y probar endpoints desde navegador.
- No procesa negocio; solo descripcion tecnica de API.

### `src/main/resources/application.yml`
- Configura puerto `8080`.
- Lee conexion a base desde variables `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.
- Configura JPA con `ddl-auto: update`.
- Configura JWT con `JWT_SECRET` y expiracion.
- Configura Swagger en `/swagger-ui.html`.

## Seguridad

### `security/SecurityConfig.java`
- Define el filtro de seguridad principal.
- Desactiva CSRF porque la API usa JWT stateless.
- Permite sin token:
  - `/`
  - `/login.html`
  - `/index.html`
  - `/style.css`
  - `/script.js`
  - `/assets/**`
  - Swagger y health.
- Permite login en `POST /api/v1/auth/login`.
- Protege rutas por rol:
  - `/usuarios`: solo ADMIN.
  - `/dashboard` y `/reportes`: ADMIN y CONTADOR.
  - `/movimientos`: ADMIN y CONTADOR.
  - `/alertas`: ADMIN y COMPRAS.
  - `/compras`: ADMIN y COMPRAS.
  - `/ventas`: ADMIN y VENDEDOR.
  - `/producto-proveedores`: ADMIN y COMPRAS.
  - productos GET: todos los roles.
  - productos POST/PUT/DELETE: ADMIN.
- Crea `PasswordEncoder` BCrypt.
- Crea `AuthenticationManager` para login.

### `security/JwtAuthenticationFilter.java`
- Intercepta cada request.
- Lee header `Authorization`.
- Si viene `Bearer TOKEN`, extrae email desde el JWT.
- Busca usuario en base con `UserDetailsService`.
- Si el token es valido, crea autenticacion en `SecurityContextHolder`.
- Despues de eso, Spring Security puede aplicar roles.

### `security/JwtService.java`
- Genera tokens JWT al iniciar sesion.
- Extrae username/email del token.
- Valida expiracion y que el token pertenezca al usuario.
- Usa `JWT_SECRET` como clave de firma.

## Controladores

Los controladores reciben HTTP, validan DTOs con `@Valid` y delegan a servicios. No hacen reglas de negocio pesadas.

### `controller/ApiRoutes.java`
- Guarda constantes de rutas base:
  - `/api/v1/auth`
  - `/api/v1/usuarios`
  - `/api/v1/productos`
  - `/api/v1/proveedores`
  - `/api/v1/compras`
  - `/api/v1/ventas`
  - `/api/v1/dashboard`
- Evita repetir strings en controladores y seguridad.

### `controller/AuthController.java`
- `POST /api/v1/auth/login`:
  - Recibe `LoginRequest`.
  - Envia datos a `AuthService.login`.
  - Devuelve `AuthResponse` con token y datos del usuario.
- `POST /api/v1/auth/register`:
  - Recibe `RegisterRequest`.
  - Crea usuario desde `AuthService.register`.
  - En la seguridad queda protegido para ADMIN.

### `controller/UsuarioController.java`
- `GET /api/v1/usuarios`:
  - Lista usuarios desde `UsuarioService`.
  - Lo usa el panel ADMIN.
- `POST /api/v1/usuarios`:
  - Crea usuario con rol.
  - Guarda password cifrada.
- `PUT /api/v1/usuarios/{id}`:
  - Edita nombre, email, rol, estado y opcionalmente password.
- `DELETE /api/v1/usuarios/{id}`:
  - No borra fisicamente; marca `activo=false`.

### `controller/ProductoController.java`
- `GET /api/v1/productos`:
  - Lista productos.
  - Acepta query `q` para busqueda.
- `GET /api/v1/productos/{id}`:
  - Obtiene un producto especifico.
- `POST /api/v1/productos`:
  - Crea producto.
  - Solo ADMIN por seguridad.
- `PUT /api/v1/productos/{id}`:
  - Edita producto.
- `DELETE /api/v1/productos/{id}`:
  - Desactiva o elimina segun servicio.
- `GET /api/v1/productos/stock-bajo`:
  - Lista productos con stock actual menor o igual al minimo.

### `controller/ProveedorController.java`
- `GET /api/v1/proveedores`:
  - Lista proveedores.
- `GET /api/v1/proveedores/{id}`:
  - Obtiene proveedor por id.
- `POST /api/v1/proveedores`:
  - Crea proveedor.
- `PUT /api/v1/proveedores/{id}`:
  - Edita proveedor.
- `DELETE /api/v1/proveedores/{id}`:
  - Elimina/desactiva proveedor.

### `controller/ProductoProveedorController.java`
- `GET /api/v1/producto-proveedores`:
  - Lista asociaciones activas producto-proveedor.
- `POST /api/v1/producto-proveedores`:
  - Crea o actualiza abastecimiento.
  - Recibe producto, proveedor, precio compra y dias de entrega.
- `GET /api/v1/producto-proveedores/producto/{productoId}/mejor-proveedor`:
  - Devuelve proveedor activo mas barato para el producto.
- `DELETE /api/v1/producto-proveedores/{id}`:
  - Marca asociacion como inactiva.

### `controller/CompraController.java`
- `POST /api/v1/compras`:
  - Recibe `CompraRequest`.
  - Envia a `InventarioTransaccionalService.registrarCompra`.
  - El servicio aumenta stock y crea movimiento COMPRA.

### `controller/VentaController.java`
- `POST /api/v1/ventas`:
  - Recibe `VentaRequest`.
  - Envia a `InventarioTransaccionalService.registrarVenta`.
  - El servicio descuenta stock y crea movimiento VENTA.

### `controller/AlertaController.java`
- `GET /api/v1/alertas/pendientes`:
  - Lista alertas pendientes.
- `GET /api/v1/alertas`:
  - Lista historial de alertas.
- `PUT /api/v1/alertas/{id}/atender`:
  - Marca una alerta como atendida.

### `controller/MovimientoController.java`
- `GET /api/v1/movimientos`:
  - Devuelve ultimos movimientos.
  - Lo usan ADMIN y CONTADOR.

### `controller/DashboardController.java`
- `GET /api/v1/dashboard/metricas`:
  - Devuelve totales generales.
- `GET /api/v1/dashboard/productividad`:
  - Devuelve ventas del dia, semana, mes, ultimos seis meses y ranking de productos.
  - Alimenta graficos del frontend.

### `controller/ReporteController.java`
- `GET /api/v1/reportes/movimientos/excel`:
  - Genera archivo Excel.
  - Devuelve bytes con `Content-Disposition` para descarga.

## Entidades

Las entidades representan tablas de la base. JPA las convierte a SQL.

### `domain/entity/Usuario.java`
- Tabla `usuarios`.
- Implementa `UserDetails` para integrarse con Spring Security.
- Campos: nombre, email, password, role, activo, fechas.
- `getAuthorities()` convierte rol en `ROLE_ADMIN`, `ROLE_COMPRAS`, etc.
- Si `activo=false`, el usuario no queda habilitado.

### `domain/entity/Producto.java`
- Tabla `productos`.
- Campos de catalogo: codigo, nombre, descripcion, categoria.
- Campos operativos: precio venta, stock actual, stock minimo, activo.
- `@PrePersist` y `@PreUpdate` manejan fechas.

### `domain/entity/Proveedor.java`
- Tabla `proveedores`.
- Guarda nombre, NIT, telefono, email, direccion y estado.
- Se usa en compras y abastecimiento.

### `domain/entity/ProductoProveedor.java`
- Tabla `producto_proveedor`.
- Relaciona un producto con un proveedor.
- Guarda precio de compra y tiempo de entrega.
- Permite gestionar abastecimiento.

### `domain/entity/Movimiento.java`
- Tabla `movimientos`.
- Registra compras, ventas y ajustes.
- Guarda producto, proveedor opcional, usuario, cantidad, stock anterior/nuevo, precio, total y fecha.
- Es la fuente de reportes, dashboard y Excel.

### `domain/entity/Alerta.java`
- Tabla `alertas`.
- Relacionada con producto.
- Guarda tipo, estado, mensaje, fecha creacion y fecha atencion.
- Se crea cuando el stock queda bajo.

## Enums

### `domain/enums/Role.java`
- Roles del sistema:
  - ADMIN
  - COMPRAS
  - VENDEDOR
  - CONTADOR

### `domain/enums/TipoMovimiento.java`
- Tipos de movimiento:
  - COMPRA
  - VENTA
  - AJUSTE

### `domain/enums/TipoAlerta.java`
- Tipos de alerta:
  - STOCK_BAJO
  - SIN_STOCK

### `domain/enums/EstadoAlerta.java`
- Estados:
  - PENDIENTE
  - ATENDIDA

## DTOs

Los DTOs son objetos que entran o salen por la API. Evitan exponer directamente entidades JPA.

### Auth
- `LoginRequest`: email y password que llegan desde login.
- `RegisterRequest`: datos para registrar usuario.
- `AuthResponse`: token, tipo, expiracion, nombre, email y rol.

### Usuario
- `UsuarioRequest`: crea usuario desde el panel admin.
- `UsuarioUpdateRequest`: edita usuario, con password opcional.
- `UsuarioResponse`: devuelve usuario sin exponer password.

### Producto
- `ProductoRequest`: datos que entran para crear/editar producto.
- `ProductoResponse`: datos que salen al frontend.

### Proveedor
- `ProveedorRequest`: datos que entran para crear/editar proveedor.
- `ProveedorResponse`: datos que salen al frontend.

### Producto-proveedor
- `ProductoProveedorRequest`: producto, proveedor, precio compra y entrega.
- `ProductoProveedorResponse`: asociacion lista para mostrar en abastecimiento.

### Movimiento
- `CompraRequest`: producto, proveedor, cantidad, precio unitario y observacion.
- `VentaRequest`: producto, cantidad y observacion.
- `MovimientoResponse`: detalle de movimiento para tablas/reportes.

### Alerta
- `AlertaResponse`: alerta lista para mostrar en frontend.

### Dashboard
- `MetricasResponse`: totales generales del panel.
- `ProductividadResponse`: resumen financiero y graficos.
- `PeriodoVentaResponse`: total por mes.
- `ProductoVentaResponse`: cantidad y total vendido por producto.

## Repositorios

Los repositorios hablan con la base de datos.

### `repository/UsuarioRepository.java`
- Busca usuarios por email.
- Verifica si un email ya existe.
- Lo usan login, JWT y gestion de usuarios.

### `repository/ProductoRepository.java`
- Lista productos activos.
- Busca por codigo/nombre/categoria.
- Calcula valor de inventario.
- Lista stock bajo.

### `repository/ProveedorRepository.java`
- Lista proveedores activos.
- Busca por texto.
- Lo usan compras y abastecimiento.

### `repository/ProductoProveedorRepository.java`
- Busca relacion producto-proveedor.
- Lista asociaciones activas ordenadas.
- Busca mejor proveedor por precio.

### `repository/MovimientoRepository.java`
- Lista ultimos 100 movimientos.
- Cuenta compras y ventas.
- Suma totales por tipo.
- Calcula ventas por rango de fechas.
- Consulta ventas por mes y rankings de productos.
- Alimenta dashboard y reportes.

### `repository/AlertaRepository.java`
- Lista alertas pendientes.
- Cuenta alertas por estado.
- Busca alertas de un producto para cerrar o evitar duplicados.

## Servicios

Los servicios contienen reglas de negocio.

### `service/AuthService.java`
- `login`:
  - Valida credenciales con `AuthenticationManager`.
  - Busca usuario por email.
  - Genera JWT.
- `register`:
  - Crea usuario con password cifrada.
  - Devuelve token.

### `service/UsuarioService.java`
- Lista usuarios.
- Crea usuarios con BCrypt.
- Edita usuarios y cambia password solo si se envio una nueva.
- Elimina de forma suave dejando `activo=false`.

### `service/ProductoService.java`
- Crea, actualiza, obtiene y lista productos.
- Valida existencia.
- Gestiona productos activos y stock bajo.

### `service/ProveedorService.java`
- Crea, actualiza, obtiene y lista proveedores.
- Busca entidad para compras y abastecimiento.

### `service/ProductoProveedorService.java`
- Crea o actualiza la asociacion producto-proveedor.
- Busca el proveedor mas barato.
- Desactiva asociaciones.

### `service/InventarioTransaccionalService.java`
- Registra ventas:
  - Valida stock.
  - Resta cantidad.
  - Crea movimiento VENTA.
  - Genera alerta si queda stock bajo.
- Registra compras:
  - Suma cantidad.
  - Crea movimiento COMPRA.
  - Cierra alertas si el stock se recupera.
- Asocia el movimiento al usuario autenticado.

### `service/AlertaService.java`
- Genera alertas por stock bajo o sin stock.
- Evita duplicar alertas pendientes.
- Cierra alertas cuando se recupera el stock.
- Marca alertas como atendidas.

### `service/MovimientoService.java`
- Devuelve los ultimos movimientos.
- Usa mapper para transformar entidad a DTO.

### `service/DashboardService.java`
- Calcula metricas generales:
  - productos activos
  - proveedores activos
  - alertas pendientes
  - ventas/compras registradas
  - valor inventario
- Calcula productividad:
  - ventas dia, semana y mes
  - compras mes
  - ganancia estimada
  - ventas ultimos seis meses
  - productos mas y menos vendidos

### `service/ReporteService.java`
- Genera Excel con Apache POI.
- Lee movimientos desde base.
- Escribe columnas y filas en memoria.
- Devuelve `byte[]` al controlador.

## Mappers

Los mappers convierten entidades JPA a DTOs.

### `mapper/ProductoMapper.java`
- Producto -> ProductoResponse.

### `mapper/ProveedorMapper.java`
- Proveedor -> ProveedorResponse.

### `mapper/ProductoProveedorMapper.java`
- ProductoProveedor -> ProductoProveedorResponse.
- Incluye nombres de producto/proveedor para mostrar en tablas.

### `mapper/MovimientoMapper.java`
- Movimiento -> MovimientoResponse.
- Incluye producto, proveedor y usuario.

### `mapper/AlertaMapper.java`
- Alerta -> AlertaResponse.
- Incluye nombre del producto.

## Excepciones

### `exception/ApiException.java`
- Excepcion personalizada con `HttpStatus`.
- Los servicios la lanzan cuando algo no existe, hay conflicto o datos invalidos.

### `exception/ApiError.java`
- Formato estandar de error que devuelve la API.
- Incluye estado, mensaje, errores, ruta y fecha.

### `exception/GlobalExceptionHandler.java`
- Captura excepciones del sistema.
- Convierte errores en respuestas JSON ordenadas.
- Maneja:
  - ApiException
  - validaciones `@Valid`
  - credenciales incorrectas
  - acceso denegado
  - errores internos

## Recursos estaticos de Spring

### `src/main/resources/static/login.html`
- Copia del login que Spring sirve desde `http://localhost:8080/login.html`.

### `src/main/resources/static/index.html`
- Copia del dashboard que Spring sirve desde `http://localhost:8080/index.html`.

### `src/main/resources/static/style.css`
- Estilos servidos por Spring.

### `src/main/resources/static/script.js`
- Logica JS servida por Spring.
- Llama a la API con rutas relativas `/api/v1`.

### `src/main/resources/static/assets/logo.png`
- Logo servido desde `http://localhost:8080/assets/logo.png`.

## Flujo completo de datos

### Login
1. Usuario escribe email/password en `login.html`.
2. `script.js` envia `POST /api/v1/auth/login`.
3. `AuthController` llama a `AuthService`.
4. `AuthService` valida con Spring Security.
5. `JwtService` genera token.
6. Frontend guarda token en `localStorage`.

### Crear producto
1. ADMIN llena modal producto.
2. `script.js` envia `POST /api/v1/productos`.
3. `ProductoController` llama `ProductoService`.
4. `ProductoService` guarda en `ProductoRepository`.
5. PostgreSQL guarda en tabla `productos`.

### Registrar venta
1. VENDEDOR o ADMIN filtra producto por texto.
2. Selecciona producto y cantidad.
3. `script.js` envia `POST /api/v1/ventas`.
4. `VentaController` llama `InventarioTransaccionalService`.
5. El servicio valida stock, descuenta, crea movimiento y revisa alertas.
6. Se actualizan tablas `productos`, `movimientos` y posiblemente `alertas`.

### Registrar compra
1. COMPRAS o ADMIN filtra producto.
2. Selecciona proveedor, cantidad y precio.
3. `script.js` envia `POST /api/v1/compras`.
4. `CompraController` llama `InventarioTransaccionalService`.
5. El servicio suma stock, crea movimiento y puede cerrar alertas.

### Dashboard
1. Frontend llama `/dashboard/metricas` y `/dashboard/productividad`.
2. `DashboardService` consulta repositorios.
3. `MovimientoRepository` agrega ventas por fechas/productos.
4. Frontend pinta tarjetas y graficos.

### Exportar Excel
1. ADMIN o CONTADOR presiona Exportar Excel.
2. `script.js` llama `/api/v1/reportes/movimientos/excel`.
3. `ReporteController` llama `ReporteService`.
4. `ReporteService` crea archivo Excel en memoria.
5. Frontend descarga `movimientos_inventario.xlsx`.
