# Ferretería Los Maestros — Backend (Forma E · EFT)

API REST para el proyecto **Ferretería Los Maestros**, desarrollada con Java 21, Spring Boot, Spring Security (JWT), JPA/Hibernate y MySQL en Amazon RDS.

## Tecnologías

- Java 21
- Spring Boot 4.1.2
- Spring Security, Spring Data JPA y JWT
- MySQL 8.4 en Amazon RDS
- Amazon EC2
- Swagger / OpenAPI

La aplicación se conecta a la base de datos `ferreteria` en Amazon RDS. Los usuarios, productos, pedidos y movimientos de cuenta corriente se persisten en MySQL.

## Documentación de la API

- **Swagger UI:** http://98.91.99.212:8080/swagger-ui/index.html
- **OpenAPI JSON:** http://98.91.99.212:8080/v3/api-docs

La IP pública corresponde a la instancia EC2 actual.

## Endpoints disponibles

| Método | Ruta | Acceso | Descripción |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Público | Registro de usuario con rol `CLIENTE` y contraseña hasheada. |
| `POST` | `/api/auth/login` | Público | Autenticación y emisión de token JWT Bearer. |
| `GET` | `/api/productos` | Público / Auth | Listado del catálogo con stock, categoría y umbral mínimo. |
| `GET` | `/api/productos/{codigo}` | Público / Auth | Consulta de detalle de un producto por código. |
| `POST / PUT / DELETE` | `/api/productos/**` | `ADMIN` / `VENDEDOR` | Creación, actualización y eliminación de productos. |
| `POST` | `/api/pedidos` | `CLIENTE` | Confirma pedido/cotización, valida stock (`409` si es insuficiente) y descuenta inventario. |
| `GET` | `/api/pedidos/mios` | `CLIENTE` | Consulta historial de pedidos, estados, comprobantes y saldo pendiente del cliente autenticado. |
| `GET` | `/api/admin/pedidos` | `ADMIN` / `VENDEDOR` | Listado completo de pedidos para gestión operativa y reportes. |
| `PATCH` | `/api/admin/pedidos/{id}/estado` | `ADMIN` / `VENDEDOR` | Cambia estado (`PENDIENTE`, `EN_PREPARACION`, `EN_DESPACHO`, `ENTREGADO`, `ANULADO` con reposición de stock). |
| `GET / PUT / DELETE` | `/api/admin/usuarios/**` | `ADMIN` | Administración de usuarios, roles y desactivación lógica (`403` para otros roles). |

El registro asigna el rol `CLIENTE` desde el servidor. Las contraseñas se procesan con un codificador antes de guardarse. El endpoint DELETE de usuarios desactiva la cuenta lógicamente sin eliminar su historial.

## Ejecución

Requisitos: Java 21 y acceso a la base de datos MySQL en RDS.

Configura las variables de entorno en la terminal antes de iniciar la aplicación (no subas contraseñas, secretos ni archivos `.env` al repositorio):

```bash
export DB_URL='jdbc:mysql://[ferreteria-mysql.ctrywgul46ak.us-east-1.rds.amazonaws.com:3306/ferreteria](https://ferreteria-mysql.ctrywgul46ak.us-east-1.rds.amazonaws.com:3306/ferreteria)'
export DB_USERNAME='admin'
export DB_PASSWORD='<CONTRASEÑA_RDS>'
export JWT_SECRET="$(openssl rand -hex 32)"
export CORS_ORIGINS='http://localhost:5173'
export ADMIN_CORREO='admin@duoc.cl'
export ADMIN_PASSWORD='<CLAVE_ADMIN>'

./mvnw spring-boot:run
```

## Repositorios

- Frontend: https://github.com/SebastianMaquera/Ferreteria-Los-Maestros.git
- Backend: https://github.com/SebastianMaquera/Ferreteria-Los-Maestros-BACKEND.git

## Equipo y responsabilidades

- Sebastián Maquera: catálogo e inventario.
- Camilo Alarcón: usuarios, roles, pedidos y autenticación.
- Jonathan Ulloa: Swagger, DTOs y vistas administrativas.
## Material complementario y entregables EFT
- **Documentación del proyecto (Carpeta Google Drive):** https://drive.google.com/drive/folders/1XaGwKaUQraLO8E9ryJK_40Y7IYYEFXcd?usp=sharing
- **Video de presentación EFT (Enlace directo MP4):** https://drive.google.com/drive/folders/141KmcfB0sJ3c7uvcmk8FVoUT-FUSpOcn?usp=sharing
- **Documentos oficiales anteriores (ERS Anexo 4 y Planilla Anexo 2):** https://docs.google.com/document/d/1gn2ftEl9BwI0thx5feYQeSx5lzhmrtxi4Wu2zjdwkgE/edit?tab=t.0
- **Documento oficial ERS V.5:** https://docs.google.com/document/d/1uGNs1J1Zlzm2nwWm3vUxz1UXhbaM9Dn6aHWHhMNf-84/edit?usp=sharing
