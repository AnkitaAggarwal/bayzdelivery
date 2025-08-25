# BayzDelivery Backend Assignment

This covers the implementation of the BayzDelivery API backend assignment. I've fixed several bugs in the existing codebase, implemented the requested features, and set up a proper Docker environment for easy testing.

## What You Need

Make sure you have Java 17, Docker, and Docker Compose installed. That's pretty much it - the Docker setup handles everything else.

## Running Everything

The easiest way is with Docker Compose - just run:

```bash
docker compose up --build
```

This spins up both PostgreSQL and the Spring Boot app. The app will be available at `http://localhost:8081/api`. 

If you want to run it in the background, add `-d`. To completely reset everything (useful if you run into weird issues), use `docker compose down -v` to wipe the database clean.

### Alternative: Local Development

If you prefer running the app locally while keeping the database in Docker:

```bash
docker compose up postgres -d
./gradlew bootRun
```

Or if you want everything local, just make sure you have PostgreSQL running on the default port and run `./gradlew bootRun`.

Base URL: `http://localhost:8081/api`

## API Overview

The API has two main resource types: persons and deliveries. Here's what you can do:

**Person endpoints:**
- `POST /api/person` - Register someone as either a customer or delivery person
- `GET /api/person` - List everyone
- `GET /api/person/{id}` - Get specific person details

**Delivery endpoints:**
- `POST /api/delivery` - Create a new delivery (automatically calculates commission)
- `GET /api/delivery/{id}` - Get delivery details
- `GET /api/delivery/top-delivery-men` - Get top performers by commission in a time range

### Quick Test

Want to see it working? Here's a quick test sequence:

```bash
# Create a delivery person
curl -X POST http://localhost:8081/api/person \
  -H "Content-Type: application/json" \
  -d '{"name": "John Doe", "email": "john@example.com", "registrationNumber": "DM001", "personType": "DELIVERY_MAN"}'

# Create a customer  
curl -X POST http://localhost:8081/api/person \
  -H "Content-Type: application/json" \
  -d '{"name": "Jane Smith", "email": "jane@example.com", "registrationNumber": "CU001", "personType": "CUSTOMER"}'

# Create a delivery (commission gets calculated automatically)
curl -X POST http://localhost:8081/api/delivery \
  -H "Content-Type: application/json" \
  -d '{"startTime": "2023-12-01T10:00:00Z", "endTime": "2023-12-01T11:30:00Z", "distance": 15, "orderId": "ORDER123", "price": 1000, "deliveryMan": {"id": 1}, "customer": {"id": 2}}'

# Check top performers
curl "http://localhost:8081/api/delivery/top-delivery-men?startTime=2023-12-01T00:00:00Z&endTime=2023-12-31T23:59:59Z"
```

## What I Fixed and Added

### Bug Fixes

Found a few issues in the original code:

The PersonController had a path variable mismatch - the URL path was `{pers-id}` but the annotation expected `{person-id}`. Simple typo but would break the endpoint.

The Delivery model had `comission` misspelled, and it was using `Long` for money calculations which can cause precision issues. Changed it to `Double` and fixed the spelling. Also added the missing `orderId` field that was mentioned in the requirements.

There was no way to distinguish between customers and delivery people, so I added a `PersonType` enum. The business logic also needed validation to prevent someone from being both a customer and delivery person at the same time.

API paths were inconsistent - some had `/api` prefix, others didn't. Fixed that.

### New Features

**Commission Calculation**: Now automatically calculates commission when creating deliveries using the formula `OrderPrice * 0.05 + Distance * 0.5`. No manual input needed.

**Top Delivery Men API**: Added the requested endpoint to get the top 3 delivery people by commission in a given time range, plus average commission stats.

**Delayed Delivery Monitoring**: Set up a background job that runs every 30 seconds to check for deliveries taking longer than 45 minutes. It logs alerts for the customer support team (in a real system this would probably send emails or Slack messages).

**Business Rules**: Added validation so delivery people can't have multiple active deliveries at once, and proper role separation between customers and delivery people.

### Docker Setup

The original setup only had PostgreSQL. I added the application to docker-compose.yml with proper networking, health checks, and environment variables. Also fixed a bug in the Dockerfile where there was a double slash in the JAR path that was causing builds to fail.

Had to remove duplicate `/api` prefixes from the controllers since the application already sets the context path to `/api` in the config.

### Database Changes

Added a few missing columns via Liquibase migrations:
- `person_type` to track if someone is a customer or delivery person
- `order_id` for delivery tracking  
- `commission` to store the calculated commission values

## Useful Commands

If you want to poke around:

```bash
# Check what's running
docker compose ps

# Watch the logs
docker compose logs app -f

# Connect to the database directly
docker exec -it bayzdelivery_db psql -U db_user -d bayzdelivery

# Restart just the app (useful during development)
docker compose restart app

# Start completely fresh (removes all data)
docker compose down -v && docker compose up --build
```

## Technical Notes

The app uses Liquibase for database migrations, so schema changes are handled automatically on startup. All timestamps are in UTC.

The delayed delivery monitoring runs as a scheduled task every 30 seconds - you'll see it in the logs. In production you'd probably want to tune this interval and add proper alerting.

Commission calculation is automatic and can't be overridden manually (seemed like the safer approach for money calculations).

The Docker setup uses multi-stage builds to keep the final image size reasonable, and there are health checks to make sure PostgreSQL is ready before the app tries to connect.
