# 📚 Selvi API Documentation

## 🔗 Base URL
```
http://localhost:8080
```

## 🔐 Authentication
All protected endpoints require JWT token in header:
```
Authorization: Bearer <your-jwt-token>
```

---

## 🔐 Authentication Endpoints

### Register User
```http
POST /api/auth/usuario/registro
```

**Request Body:**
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

**Response:**
```json
{
  "success": true,
  "message": "Usuario registrado exitosamente",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "userType": "USUARIO",
    "usuario": {
      "id": "1",
      "nombre": "Juan Pérez",
      "email": "juan@email.com"
    },
    "referralCode": "JUAN123"
  }
}
```

### Register Provider
```http
POST /api/auth/proveedor/registro
```

**Request Body:**
```json
{
  "nombre": "María González",
  "email": "maria@email.com",
  "password": "123456",
  "telefono": "+56987654321",
  "direccion": "Av. Las Condes 456",
  "comuna": "Las Condes",
  "serviciosOfrecidos": "Limpieza General, Limpieza Profunda",
  "experiencia": 3,
  "precioHora": 8000
}
```

### Login
```http
POST /api/auth/login
```

**Request Body:**
```json
{
  "email": "juan@email.com",
  "password": "123456"
}
```

---

## 🛍️ Services Endpoints

### Get All Services
```http
GET /api/servicios
```

**Response:**
```json
{
  "success": true,
  "message": "Servicios obtenidos",
  "data": [
    {
      "id": "1",
      "nombre": "Limpieza General",
      "categoria": "LIMPIEZA",
      "precioBase": 8000,
      "duracionEstimada": 2,
      "descripcion": "Limpieza básica de hogar"
    }
  ]
}
```

### Get Services by Category
```http
GET /api/servicios/categoria/{categoria}
```

**Categories:** `LIMPIEZA`, `BABYSITTING`, `JARDINERIA`

### Search Providers
```http
GET /api/servicios/buscar?servicio=Limpieza&zona=Providencia
```

---

## 📅 Reservations Endpoints

### Create Reservation with Payment
```http
POST /api/reservas
```

**Request Body:**
```json
{
  "usuarioId": 1,
  "proveedorId": 2,
  "servicioId": 1,
  "fechaHoraServicio": "2024-01-15T14:00:00",
  "duracionHoras": 3,
  "direccionServicio": "Av. Las Condes 456",
  "comuna": "Las Condes",
  "montoTotal": 24000,
  "esExpress": false,
  "esEmergencia": false,
  "propinaSugerida": true,
  "notasCliente": "Casa de 3 habitaciones"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Reserva creada exitosamente",
  "data": {
    "reserva": {
      "id": "res-123",
      "estado": "PENDIENTE_PAGO",
      "montoFinal": 26400
    },
    "paymentLink": "https://mercadopago.com/pay/...",
    "expiresIn": "24 horas"
  }
}
```

### Confirm Reservation (Provider)
```http
PUT /api/reservas/{id}/confirmar
```
🔒 **Requires Authentication**

### Complete Reservation
```http
PUT /api/reservas/{id}/completar
```
🔒 **Requires Authentication**

### Get User Reservations
```http
GET /api/reservas/usuario/{usuarioId}
```
🔒 **Requires Authentication**

### Get Provider Reservations
```http
GET /api/reservas/proveedor/{proveedorId}
```
🔒 **Requires Authentication**

---

## ⚡ Selvi Express Endpoints

### Create Express Service
```http
POST /api/express/crear
```
🔒 **Requires Authentication**

**Request Body:**
```json
{
  "reservaId": "res-123",
  "motivoUrgencia": "Visita inesperada de familia"
}
```

**Features:**
- ⏰ Service in 2 hours
- 💰 100% surcharge
- 🔍 Automatic provider search

### Get Pending Express Services
```http
GET /api/express/pendientes
```
🔒 **Requires Authentication**

### Search Provider for Express
```http
POST /api/express/{id}/buscar-proveedor
```
🔒 **Requires Authentication**

---

## 💳 Subscription Endpoints

### Create Subscription
```http
POST /api/suscripciones/crear
```
🔒 **Requires Authentication**

**Request Body:**
```json
{
  "usuarioId": 1,
  "tipo": "MENSUAL"
}
```

**Subscription Types:**
- `SEMANAL`: 15% discount, 4 services/month
- `QUINCENAL`: 20% discount, 8 services/month  
- `MENSUAL`: 25% discount, 12 services/month
- `AIRBNB_BASICO`: 10% discount, Airbnb cleaning
- `AIRBNB_PREMIUM`: 15% discount, cleaning + maintenance
- `AIRBNB_ENTERPRISE`: 20% discount, full service

### Get User Subscription
```http
GET /api/suscripciones/usuario/{usuarioId}
```
🔒 **Requires Authentication**

### Cancel Subscription
```http
PUT /api/suscripciones/{id}/cancelar
```
🔒 **Requires Authentication**

---

## ⭐ Rating Endpoints

### Create Rating
```http
POST /api/calificaciones
```
🔒 **Requires Authentication**

**Request Body:**
```json
{
  "reservaId": "res-123",
  "calificadorId": "user-456",
  "calificadoId": "prov-789",
  "puntuacion": 5,
  "comentario": "Excelente servicio",
  "tipoCalificador": "USUARIO"
}
```

### Get Ratings
```http
GET /api/calificaciones/{calificadoId}
```

---

## 🏠 Airbnb Automation Endpoints

### Register Airbnb Property
```http
POST /api/airbnb/registrar-listing
```
🔒 **Requires Authentication**

**Request Body:**
```json
{
  "usuarioId": "1",
  "nombreHost": "Carlos Mendez",
  "emailHost": "carlos@email.com",
  "telefonoHost": "+56912345678",
  "airbnbListingId": "12345",
  "nombre": "Depto Centro Santiago",
  "direccion": "Av. Libertador 789",
  "comuna": "Santiago",
  "icalUrl": "https://airbnb.com/calendar/ical/...",
  "tipo": "DEPARTAMENTO",
  "habitaciones": 2,
  "banos": 1,
  "codigoAcceso": "1234#",
  "instruccionesAcceso": "Portería 24hrs, ascensor",
  "instruccionesLimpieza": "Cambiar sábanas, limpiar baños"
}
```

### Get Host Properties
```http
GET /api/airbnb/propiedades/{usuarioId}
```
🔒 **Requires Authentication**

### Schedule Automatic Cleaning
```http
POST /api/airbnb/programar-limpieza
```
🔒 **Requires Authentication**

---

## 💰 Payment Endpoints

### Create Payment Link
```http
POST /api/pagos/crear
```
🔒 **Requires Authentication**

**Request Body:**
```json
{
  "reservaId": "res-123"
}
```

### Check Payment Status
```http
GET /api/pagos/estado/{reservaId}
```
🔒 **Requires Authentication**

### Payment Success Page
```http
GET /api/pagos/exitoso?reservaId=123
```

### Payment Failed Page
```http
GET /api/pagos/fallido?reservaId=123
```

### Verify Bank Transfers
```http
POST /api/pagos/verificar-transferencias
```
🔒 **Requires Authentication**

---

## 💡 Business Logic

### Automatic Price Calculation
- **Express Service**: +100% surcharge
- **Emergency Service**: +50% surcharge  
- **Night Service** (22:00-06:00): +30% surcharge
- **Weekend Service**: +20% surcharge
- **Suggested Tips**: +10% of base price
- **Inter-commune Travel**: Automatic cost calculation

### Commission Structure
- **Selvi Commission**: 20% on all payments
- **Provider Receives**: 80% after commission
- **Payment Methods**: Credit/Debit cards, Bank transfers

### Subscription Discounts
- Automatic application on checkout
- Cumulative with other promotions
- Service counter decreases with each use

### Referral System
- **New User Bonus**: $5,000 CLP credit
- **Referrer Bonus**: $3,000 CLP credit
- **Unique Referral Codes**: Auto-generated

---

## 🚨 Error Responses

```json
{
  "success": false,
  "message": "Error description",
  "error": "Detailed error message"
}
```

**Common HTTP Status Codes:**
- `200`: Success
- `400`: Bad Request
- `401`: Unauthorized
- `404`: Not Found
- `500`: Internal Server Error

---

## 📝 Notes

- All dates in ISO 8601 format: `2024-01-15T14:00:00`
- All amounts in Chilean Pesos (CLP)
- JWT tokens expire in 24 hours
- Payment links expire in 24 hours
- Express services must be completed within 2 hours