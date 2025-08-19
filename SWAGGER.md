# 📚 Documentación API con Swagger

## 🚀 Acceso a la Documentación

Una vez que la aplicación esté ejecutándose, puedes acceder a la documentación interactiva de la API:

### **Swagger UI (Interfaz Interactiva)**
```
http://localhost:8080/swagger-ui.html
```

### **OpenAPI JSON**
```
http://localhost:8080/v3/api-docs
```

## 🔐 Autenticación en Swagger

Para probar endpoints protegidos:

1. **Obtener Token JWT**:
   - Usa el endpoint `POST /api/auth/login` 
   - Copia el token de la respuesta

2. **Configurar Autenticación**:
   - Haz clic en el botón **"Authorize"** 🔒 en la parte superior
   - Pega el token JWT (sin "Bearer ")
   - Haz clic en **"Authorize"**

3. **Probar Endpoints**:
   - Ahora puedes probar todos los endpoints protegidos

## 📋 Endpoints Documentados

### **🔐 Autenticación**
- `POST /api/auth/usuario/registro` - Registro de usuario
- `POST /api/auth/proveedor/registro` - Registro de proveedor  
- `POST /api/auth/login` - Login

### **🛍️ Servicios**
- `GET /api/servicios` - Listar servicios
- `GET /api/servicios/{id}` - Obtener servicio
- `GET /api/servicios/categoria/{categoria}` - Servicios por categoría
- `GET /api/servicios/buscar` - Buscar proveedores

### **📅 Reservas**
- `POST /api/reservas` - Crear reserva con pago
- `PUT /api/reservas/{id}/confirmar` - Confirmar reserva
- `PUT /api/reservas/{id}/completar` - Completar reserva
- `GET /api/reservas/usuario/{id}` - Historial usuario
- `GET /api/reservas/proveedor/{id}` - Historial proveedor

### **⚡ Selvi Express**
- `POST /api/express/crear` - Crear servicio express
- `GET /api/express/pendientes` - Servicios pendientes
- `POST /api/express/{id}/buscar-proveedor` - Buscar proveedor

### **💳 Suscripciones**
- `POST /api/suscripciones/crear` - Crear suscripción
- `GET /api/suscripciones/usuario/{id}` - Ver suscripción
- `PUT /api/suscripciones/{id}/cancelar` - Cancelar suscripción

### **⭐ Calificaciones**
- `POST /api/calificaciones` - Crear calificación
- `GET /api/calificaciones/{id}` - Ver calificaciones

## 💡 Características de la Documentación

### **Información Detallada**
- ✅ Descripción completa de cada endpoint
- ✅ Parámetros requeridos y opcionales
- ✅ Ejemplos de request y response
- ✅ Códigos de estado HTTP
- ✅ Esquemas de datos

### **Funcionalidades Avanzadas Documentadas**
- 🔐 **Verificación de Proveedores**: Cédula, antecedentes, referencias
- 📍 **Geolocalización**: Búsqueda por radio, cálculo de distancias
- ⚡ **Selvi Express**: Servicio en 2 horas con recargo 100%
- 🚨 **Servicios de Emergencia**: Recargo 50% para urgencias
- 💳 **Suscripciones**: Planes con descuentos automáticos
- 👥 **Sistema de Referidos**: Bonos por referir nuevos usuarios
- 💰 **Propinas**: Sistema de propinas sugeridas (10%)
- 🌙 **Recargos Inteligentes**: Nocturno (30%), fin de semana (20%)

### **Ejemplos de Uso**

#### **Registro con Referido**
```json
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

#### **Crear Reserva Express**
```json
{
  "usuarioId": 1,
  "servicioId": 1,
  "fechaHoraServicio": "2024-01-15T22:00:00",
  "duracionHoras": 3,
  "direccionServicio": "Av. Las Condes 456",
  "comuna": "Las Condes",
  "esExpress": true,
  "esEmergencia": false,
  "propinaSugerida": true
}
```

## 🛠️ Configuración

La documentación está configurada en:
- `SwaggerConfig.java` - Configuración principal
- `application.yml` - Configuración SpringDoc
- Controladores con anotaciones `@Operation`, `@ApiResponses`

## 📝 Notas

- **Autenticación**: Todos los endpoints protegidos requieren JWT token
- **Formato**: Todas las fechas en formato ISO 8601
- **Monedas**: Todos los montos en pesos chilenos (CLP)
- **Comisión**: 20% automática en todos los pagos
- **Propinas**: 10% sugerida automáticamente