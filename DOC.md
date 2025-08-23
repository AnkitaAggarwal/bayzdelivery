# BayzDelivery API Documentation

This document provides instructions for running the BayzDelivery application and describes the implemented features and bug fixes.

## Prerequisites

- Java 17
- Docker and Docker Compose
- Git

## Running the Application

### 1. Database Setup

Start the PostgreSQL database using Docker Compose:

```bash
docker compose up -d
```

This will start a PostgreSQL database on port 5432 with the following credentials:
- Database: `bayzdelivery`
- Username: `db_user`
- Password: `123qwe`

### 2. Build and Run the Application

You can run the application using Gradle:

```bash
# For Unix/Mac
./gradlew bootRun

# For Windows
gradlew.bat bootRun
```

Alternatively, you can build the JAR and run it:

```bash
# For Unix/Mac
./gradlew build
java -jar build/libs/*.jar

# For Windows
gradlew.bat build
java -jar build/libs/*.jar
```

The application will start on port 8081 with context path `/api`.

Base URL: `http://localhost:8081/api`

## API Endpoints

### Person Management

#### Register a Person
- **POST** `/api/person`
- **Body**: 
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "registrationNumber": "REG123",
  "personType": "DELIVERY_MAN"
}
```
- **PersonType**: `CUSTOMER` or `DELIVERY_MAN`

#### Get All Persons
- **GET** `/api/person`

#### Get Person by ID
- **GET** `/api/person/{person-id}`

### Delivery Management

#### Create a Delivery
- **POST** `/api/delivery`
- **Body**:
```json
{
  "startTime": "2023-12-01T10:00:00Z",
  "endTime": "2023-12-01T11:30:00Z",
  "distance": 15,
  "orderId": "ORDER123",
  "price": 1000,
  "deliveryMan": {
    "id": 1
  },
  "customer": {
    "id": 2
  }
}
```

#### Get Delivery by ID
- **GET** `/api/delivery/{delivery-id}`

#### Get Top Delivery Men by Commission
- **GET** `/api/delivery/top-delivery-men`
- **Parameters**:
  - `startTime`: ISO instant string (e.g., "2023-12-01T00:00:00Z")
  - `endTime`: ISO instant string (e.g., "2023-12-31T23:59:59Z")
- **Response**:
```json
{
  "topDeliveryMen": [
    {
      "name": "John Doe",
      "totalCommission": 157.5
    },
    {
      "name": "Jane Smith", 
      "totalCommission": 125.0
    }
  ],
  "averageCommission": 141.25
}
```

## Changes Made

### Bug Fixes

1. **Fixed PersonController Path Variable Mismatch**
   - Changed path from `{pers-id}` to `{person-id}` to match the `@PathVariable` annotation

2. **Fixed Delivery Model Issues**
   - Corrected spelling: `comission` → `commission`
   - Changed commission type from `Long` to `Double` for accurate calculations
   - Added `orderId` field as mentioned in requirements

3. **Added Person Type Validation**
   - Added `PersonType` enum with `CUSTOMER` and `DELIVERY_MAN` values
   - Added validation to ensure users cannot be both customer and delivery man

4. **API Consistency**
   - Added `/api` prefix to delivery endpoints to match person endpoints

5. **Commission Calculation**
   - Implemented automatic commission calculation: `Commission = OrderPrice * 0.05 + Distance * 0.5`

6. **Multiple Delivery Prevention**
   - Added validation to prevent delivery men from having multiple active deliveries

### New Features

1. **Top Delivery Men API**
   - New endpoint to get top 3 delivery men by commission in a given time interval
   - Includes average commission calculation
   - Supports flexible time range queries

2. **Delayed Delivery Notification**
   - Scheduled task runs every 30 seconds to check for delayed deliveries
   - Notifies customer support team (via console log) when deliveries exceed 45 minutes
   - Async processing for better performance
   - Detailed notification messages with delivery information

### Database Schema Updates

1. **Added Missing Columns**
   - `person.person_type` - VARCHAR(20) for storing person type
   - `delivery.order_id` - VARCHAR(255) for order identification
   - `delivery.commission` - DECIMAL(10,2) for storing calculated commission

## Business Rules Implemented

1. **Commission Calculation**: Automatically calculated as `OrderPrice * 0.05 + Distance * 0.5`
2. **Role Separation**: Users cannot be both customer and delivery man
3. **Single Active Delivery**: Delivery men cannot have multiple active deliveries
4. **Delayed Delivery Monitoring**: Automatic notification for deliveries taking more than 45 minutes

## Testing the Application

### Sample API Calls

1. **Create a Delivery Man**:
```bash
curl -X POST http://localhost:8081/api/person \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com", 
    "registrationNumber": "DM001",
    "personType": "DELIVERY_MAN"
  }'
```

2. **Create a Customer**:
```bash
curl -X POST http://localhost:8081/api/person \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Jane Smith",
    "email": "jane@example.com",
    "registrationNumber": "CU001", 
    "personType": "CUSTOMER"
  }'
```

3. **Create a Delivery**:
```bash
curl -X POST http://localhost:8081/api/delivery \
  -H "Content-Type: application/json" \
  -d '{
    "startTime": "2023-12-01T10:00:00Z",
    "endTime": "2023-12-01T11:30:00Z",
    "distance": 15,
    "orderId": "ORDER123",
    "price": 1000,
    "deliveryMan": {"id": 1},
    "customer": {"id": 2}
  }'
```

4. **Get Top Delivery Men**:
```bash
curl "http://localhost:8081/api/delivery/top-delivery-men?startTime=2023-12-01T00:00:00Z&endTime=2023-12-31T23:59:59Z"
```

## Monitoring

- Application logs include detailed information about delayed delivery notifications
- Scheduled task runs every 30 seconds to check for delays
- Console output will show alerts when deliveries are delayed

## Notes

- The application uses Liquibase for database migration management
- H2 console is not enabled; use PostgreSQL directly
- All timestamps are in UTC (ISO-8601 format)
- Commission is automatically calculated and cannot be manually set
