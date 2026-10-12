# Seat Hold Service

# Rules
- Hold lasts 5 minutes
- Max 8 seats per hold
- All-or-nothing: if any seat is taken, the hold fails
- Two requests for the same seat: exactly one succeeds

# Entities
- Event, Seat (status, holdId, expiresAt), Hold

# Endpoints
- GET /events/{eventId}/seats → available seats
- POST /events/{eventId}/holds → 201 with holdId, seats, expiresAt; 409 if taken
- DELETE /holds/{holdId} → 204

# Concurrency
- Atomic conditional update; roll back if fewer rows updated than requested

# Out of scope
- Payment, auth, extending holds