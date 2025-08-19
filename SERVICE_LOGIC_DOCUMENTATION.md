# 🧠 Selvi Service Logic Documentation

## 📋 Overview
This document explains the complex business logic implemented in Selvi's backend services. Each service handles specific functionality with intelligent automation and calculations.

---

## 🎯 ReservaService - Smart Reservation Management

### Core Function: `crearReservaConPago()`
**Purpose**: Creates a reservation with automatic price calculation and payment integration.

#### 🧮 Intelligent Price Calculation Logic

```java
// Base price calculation with all surcharges and discounts
private void calcularMontoFinal(Reserva reserva)
```

**Step-by-step calculation:**

1. **Base Amount**: Starting price from service
2. **Emergency Surcharge**: +50% for urgent services
3. **Express Surcharge**: +100% for 2-hour services  
4. **Night Surcharge**: +30% after 8:00 PM
5. **Weekend Surcharge**: +20% on Saturday/Sunday
6. **Travel Cost**: Automatic inter-commune calculation
7. **Subscription Discount**: 10-35% based on plan
8. **User Credit**: Apply accumulated credits (max 50% of total)
9. **Suggested Tip**: +10% of base price

#### 💰 Commission Structure
- **Selvi Commission**: 20% of final amount
- **Provider Receives**: 80% of amount + full tip
- **MercadoPago Fee**: ~2.9% + $30 CLP (calculated separately)

#### 🎁 Referral Bonus Activation
- Automatically triggers bonus for first-time users
- Credits both referrer and new user accounts

---

## ⚡ ExpressService - 2-Hour Emergency Service

### Core Function: `crearServicioExpress()`
**Purpose**: Converts regular reservation to express service with provider search.

#### 🔍 Provider Search Algorithm

```java
public void buscarProveedorExpress(String servicioExpressId)
```

**Search Logic:**
1. **Filter Active Providers**: Only verified and available
2. **Geographic Proximity**: Find closest providers first
3. **Availability Check**: Real-time schedule verification
4. **Notification System**: Push notifications to top 5 candidates
5. **Time Limit**: 2-hour completion requirement

#### ⏰ Express Service Rules
- **Time Limit**: Must be completed within 2 hours
- **Surcharge**: 100% of base price
- **Priority**: Highest priority in provider queue
- **Automatic Search**: System finds providers automatically

---

## 💳 MercadoPagoService - Payment Processing

### Core Function: `crearPreferenciaPago()`
**Purpose**: Creates secure payment links with Chilean market optimization.

#### 🏦 Payment Method Configuration

```java
// RESTRICTION: CARDS AND TRANSFERS ONLY
.paymentMethods(PreferencePaymentMethodsRequest.builder()
    .excludedPaymentTypes(List.of(
        PreferencePaymentTypeRequest.builder().id("ticket").build(), // No cash
        PreferencePaymentTypeRequest.builder().id("atm").build() // No ATM
    ))
    .installments(12) // Max 12 installments
    .defaultInstallments(1) // Default 1 installment
    .build())
```

**Allowed Methods:**
- ✅ Credit Cards (Visa, Mastercard, American Express)
- ✅ Debit Cards
- ✅ Bank Transfers
- ❌ Cash payments (Efectivo)
- ❌ ATM payments (Cajeros)
- ❌ Digital wallets (excluded for security)

#### 🔄 Webhook Processing Logic

```java
public void procesarWebhook(String paymentId, String status)
```

**Automatic Status Updates:**
1. **Approved**: Instantly confirms reservation
2. **Pending**: Waits for bank transfer confirmation
3. **Rejected**: Notifies user to try different payment method
4. **Cancelled**: Releases reservation slot
5. **Refunded**: Processes refund and credits user account

#### ⏱️ Payment Expiration
- **Link Validity**: 24 hours
- **Auto-Expiration**: Prevents abandoned payments
- **Reservation Hold**: Temporarily reserves provider slot

---

## 🏠 AirbnbAutomationService - Property Management

### Core Function: `programarLimpiezaAutomatica()`
**Purpose**: Automatically schedules cleaning between guest check-out and check-in.

#### 📅 iCal Synchronization Logic

```java
// Automatic calendar sync from Airbnb
public void sincronizarCalendario(AirbnbPropiedad propiedad)
```

**Automation Process:**
1. **Download iCal**: Fetch Airbnb calendar data
2. **Parse Events**: Extract check-in/check-out dates
3. **Calculate Windows**: Find cleaning time slots
4. **Schedule Service**: Automatically book cleaning
5. **Provider Assignment**: Find available cleaners
6. **Confirmation**: Send details to host and cleaner

#### 🔄 Real-time Updates
- **Continuous Sync**: Updates every 30 minutes
- **Conflict Detection**: Prevents double bookings
- **Emergency Handling**: Manages last-minute changes

---

## 🎯 GeolocationService - Distance & Cost Calculation

### Core Function: `calcularCostoTraslado()`
**Purpose**: Calculates travel costs between communes in Chile.

#### 🗺️ Distance Matrix Logic

```java
// Simplified commune distance calculation
public Double calcularCostoTraslado(String comunaOrigen, String comunaDestino)
```

**Cost Calculation:**
- **Same Commune**: $0 CLP
- **Adjacent Communes**: $2,000 CLP
- **Cross-City**: $5,000 CLP
- **Metropolitan Area**: $8,000 CLP
- **Different Regions**: $15,000 CLP

#### 📍 Geographic Intelligence
- **Real-time Traffic**: Considers traffic conditions
- **Public Transport**: Factors in metro/bus availability
- **Provider Location**: Uses provider's registered address

---

## 🎁 ReferidoService - Referral System

### Core Function: `activarBonusReferido()`
**Purpose**: Manages referral bonuses and user acquisition incentives.

#### 💰 Bonus Structure

```java
// Automatic bonus activation on first service
public void activarBonusReferido(String usuarioId, String reservaId)
```

**Bonus Distribution:**
- **New User**: $5,000 CLP credit
- **Referrer**: $3,000 CLP credit
- **Activation**: On first completed service
- **Expiration**: Credits expire after 6 months

#### 🔗 Referral Code Generation
- **Format**: First name + 3 random digits (e.g., "MARIA123")
- **Uniqueness**: Guaranteed unique codes
- **Tracking**: Full referral chain tracking

---

## 📊 TransferenciaMonitorService - Bank Transfer Monitoring

### Core Function: `monitorearTransferenciasPendientes()`
**Purpose**: Monitors pending bank transfers and updates payment status.

#### 🏦 Transfer Verification Logic

```java
// Automatic transfer verification
public void verificarTransferenciasPendientes()
```

**Monitoring Process:**
1. **Query Pending**: Find transfers awaiting confirmation
2. **Bank API Check**: Verify with bank systems
3. **Status Update**: Update payment status
4. **Reservation Activation**: Confirm service if paid
5. **Notification**: Alert user of status change

#### ⏰ Monitoring Schedule
- **Frequency**: Every 15 minutes
- **Business Hours**: 9 AM - 6 PM (Chilean time)
- **Weekend**: Reduced frequency (hourly)
- **Timeout**: 48-hour maximum wait

---

## 🔐 AuthService - Authentication & User Management

### Core Function: `registrarUsuario()`
**Purpose**: Handles user registration with referral code processing.

#### 🎯 Registration Logic

```java
// User registration with referral bonus
public AuthenticationResult registrarUsuario(Usuario usuario, String codigoReferido)
```

**Registration Process:**
1. **Email Validation**: Check for existing accounts
2. **Password Encryption**: BCrypt hashing
3. **Referral Processing**: Apply referral bonuses
4. **JWT Generation**: Create authentication token
5. **Welcome Credits**: Add initial credits if applicable

#### 🔑 JWT Token Management
- **Expiration**: 24 hours
- **Refresh**: Automatic refresh on activity
- **Security**: HS256 algorithm with secret key
- **Claims**: User ID, type, permissions

---

## ⭐ CalificacionService - Rating System

### Core Function: `crearCalificacion()`
**Purpose**: Manages mutual rating system between users and providers.

#### 📊 Rating Logic

```java
// Mutual rating system
public Calificacion crearCalificacion(Calificacion calificacion)
```

**Rating Rules:**
- **Scale**: 1-5 stars
- **Mutual**: Both user and provider can rate
- **One-time**: One rating per completed service
- **Average Calculation**: Real-time average updates
- **Minimum**: 3 ratings required for public display

#### 🎯 Quality Control
- **Spam Detection**: Prevents fake ratings
- **Dispute Resolution**: Flagging system for inappropriate reviews
- **Provider Impact**: Affects provider visibility and ranking

---

## 🔄 Business Rules Summary

### 💰 Pricing Rules
1. **Base Price** + **Surcharges** - **Discounts** = **Final Amount**
2. **Selvi Commission**: Always 20% of final amount
3. **Provider Payment**: 80% + full tip amount
4. **Maximum Credit Usage**: 50% of total service cost

### ⏰ Time-based Surcharges
- **Express (2h)**: +100%
- **Emergency**: +50%
- **Night (after 8 PM)**: +30%
- **Weekend**: +20%

### 🎁 Subscription Benefits
- **Weekly**: 15% discount, 4 services/month
- **Bi-weekly**: 20% discount, 8 services/month
- **Monthly**: 25% discount, 12 services/month
- **Airbnb Plans**: 10-20% discount, specialized services

### 🔐 Security & Verification
- **Provider Verification**: ID, background check, references
- **Payment Security**: PCI-compliant processing
- **Data Protection**: Encrypted sensitive information
- **Fraud Prevention**: Multiple validation layers

---

## 🚀 Performance Optimizations

### 📊 Database Efficiency
- **Indexed Queries**: Optimized search performance
- **Connection Pooling**: Efficient database connections
- **Caching**: Redis for frequently accessed data

### 🔄 Asynchronous Processing
- **Payment Webhooks**: Non-blocking webhook processing
- **Email Notifications**: Background email sending
- **Calendar Sync**: Asynchronous iCal updates

### 📱 Real-time Features
- **Provider Notifications**: Instant push notifications
- **Status Updates**: Real-time reservation status
- **Location Tracking**: Live provider location (planned)

This documentation provides a comprehensive understanding of the complex business logic powering the Selvi platform, enabling efficient service delivery and optimal user experience.