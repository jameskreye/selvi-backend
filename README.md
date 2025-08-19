# Selvi - Plataforma de Servicios Chilena

Backend para plataforma tipo TaskRabbit enfocada en servicios de limpieza y cuidado de niños en Chile.

## 🚀 Características

### **Core Features**
- **Usuarios**: Registro, login, búsqueda de servicios, creación de reservas
- **Proveedores**: Registro, gestión de servicios, aceptación de trabajos
- **Servicios**: Limpieza, Babysitting, Jardinería
- **Reservas**: Sistema completo de gestión con estados
- **Pagos**: Preparado para integración con MercadoPago (20% comisión)
- **Calificaciones**: Sistema de reseñas mutuas (1-5 estrellas)

### **Features Avanzados**
- **🔐 Verificación de Proveedores**: Cédula, antecedentes, referencias
- **📍 Geolocalización**: Búsqueda por radio, cálculo de distancias
- **⚡ Selvi Express**: Servicio en 2 horas con recargo 100%
- **🚨 Servicios de Emergencia**: Recargo 50% para urgencias
- **📅 Disponibilidad Tiempo Real**: Control de horarios proveedores
- **💳 Suscripciones**: Planes semanales, quincenales, mensuales con descuentos
- **👥 Sistema de Referidos**: Bonos por referir nuevos usuarios
- **💰 Propinas**: Sistema de propinas sugeridas (10%)
- **🌙 Recargos Inteligentes**: Nocturno (30%), fin de semana (20%)
- **🚗 Costo de Traslado**: Entre comunas automático

## 🛠️ Tecnologías

- Java 17
- Spring Boot 3.5.4
- PostgreSQL
- Spring Security + JWT
- Maven

## 📋 Requisitos

- Java 17+
- PostgreSQL 12+
- Maven 3.6+

## 🔧 Instalación

1. **Clonar el repositorio**
```bash
git clone <repository-url>
cd selvi
```

2. **Instalar PostgreSQL**
```bash
# Windows (con Chocolatey)
choco install postgresql

# O descargar desde: https://www.postgresql.org/download/
```

3. **Crear base de datos**
```sql
CREATE DATABASE selvi;
CREATE USER postgres WITH PASSWORD 'postgres';
GRANT ALL PRIVILEGES ON DATABASE selvi TO postgres;
```

4. **Ejecutar la aplicación**
```bash
mvn spring-boot:run
```

La aplicación estará disponible en: `http://localhost:8080`

## 📚 Documentación API

### **🔗 Swagger UI (Recomendado)**
Documentación interactiva completa disponible en:
```
http://localhost:8080/swagger-ui.html
```

**Características:**
- ✅ Interfaz interactiva para probar endpoints
- ✅ Autenticación JWT integrada
- ✅ Ejemplos de request/response
- ✅ Documentación detallada de cada endpoint
- ✅ Esquemas de datos completos

### **📋 Endpoints Principales**

#### Autenticación
- `POST /api/auth/usuario/registro` - Registro de usuario
- `POST /api/auth/proveedor/registro` - Registro de proveedor
- `POST /api/auth/login` - Login

#### Servicios
- `GET /api/servicios` - Listar todos los servicios
- `GET /api/servicios/categoria/{categoria}` - Servicios por categoría
- `GET /api/servicios/buscar?servicio=X&zona=Y` - Buscar proveedores

#### Reservas
- `POST /api/reservas` - Crear reserva
- `PUT /api/reservas/{id}/confirmar` - Confirmar reserva (proveedor)
- `PUT /api/reservas/{id}/completar` - Completar reserva
- `GET /api/reservas/usuario/{id}` - Historial usuario
- `GET /api/reservas/proveedor/{id}` - Historial proveedor

#### Calificaciones
- `POST /api/calificaciones` - Crear calificación
- `GET /api/calificaciones/{id}` - Ver calificaciones

#### Servicios Express
- `POST /api/express/crear` - Crear servicio express
- `GET /api/express/pendientes` - Servicios express pendientes
- `POST /api/express/{id}/buscar-proveedor` - Buscar proveedor express

#### Suscripciones
- `POST /api/suscripciones/crear` - Crear suscripción
- `GET /api/suscripciones/usuario/{id}` - Ver suscripción usuario
- `PUT /api/suscripciones/{id}/cancelar` - Cancelar suscripción

> 💡 **Tip**: Para documentación completa con ejemplos y testing interactivo, usa Swagger UI

## 🧪 Ejemplos de Uso

### Registro de Usuario
```json
POST /api/auth/usuario/registro
{
  "nombre": "Juan Pérez",
  "email": "juan@email.com",
  "password": "123456",
  "telefono": "+56912345678",
  "direccion": "Av. Providencia 123",
  "comuna": "Providencia",
  "region": "Metropolitana"
}
```

### Registro con Referido
```json
POST /api/auth/usuario/registro
{
  "nombre": "Juan Pérez",
  "email": "juan@email.com",
  "password": "123456",
  "telefono": "+56912345678",
  "direccion": "Av. Providencia 123",
  "comuna": "Providencia",
  "region": "Metropolitana",
  "codigoReferido": "MARIA123"
}
```

### Crear Reserva Express
```json
POST /api/reservas
{
  "usuarioId": "1",
  "proveedorId": "2",
  "servicioId": "1",
  "fechaHoraServicio": "2024-01-15T22:00:00",
  "duracionHoras": 3,
  "direccionServicio": "Av. Las Condes 456",
  "comuna": "Las Condes",
  "montoTotal": 24000,
  "esExpress": true,
  "esEmergencia": false,
  "propinaSugerida": true,
  "notasCliente": "Casa de 3 habitaciones"
}
```

### Crear Suscripción
```json
POST /api/suscripciones/crear
{
  "usuarioId": 1,
  "tipo": "MENSUAL"
}
```

## 🔐 Autenticación

Usar header `Authorization: Bearer <token>` para endpoints protegidos.

## 💰 Sistema de Pagos

- Pago 100% por adelantado
- Comisión Selvi: 20%
- Preparado para integración con MercadoPago

## 🌟 Features Implementados

✅ **Sistema de Verificación** - Proveedores verificados
✅ **Geolocalización** - Búsqueda por distancia
✅ **Selvi Express** - Servicio en 2 horas
✅ **Servicios de Emergencia** - Recargos por urgencia
✅ **Suscripciones** - Planes con descuentos
✅ **Sistema de Referidos** - Bonos por referir
✅ **Recargos Inteligentes** - Nocturno, fin de semana
✅ **Propinas** - Sistema de propinas sugeridas
✅ **Disponibilidad Tiempo Real** - Control de horarios
✅ **Cálculo Automático** - Todos los costos y descuentos

## 🔄 Próximas Funcionalidades

- Integración completa con MercadoPago
- Sistema de notificaciones push
- Dashboard administrativo
- Más categorías de servicios
- Chat en tiempo real

## 📝 Notas de Desarrollo

- Base de datos: `selvi` en PostgreSQL local
- Puerto: 8080
- JWT expira en 24 horas
- Passwords encriptados con BCrypt
- Hibernate DDL: update (crea tablas automáticamente)

## 🤝 Contribuir

1. Fork el proyecto
2. Crear feature branch
3. Commit cambios
4. Push al branch
5. Crear Pull Request