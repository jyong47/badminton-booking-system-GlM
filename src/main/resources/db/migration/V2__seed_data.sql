-- Badminton Court Booking System - Seed Data
-- This script populates the database with sample data for development and testing
-- Created: 2026-04-18

-- =============================================
-- INSERT VENUES (Johor Bahru Locations)
-- =============================================

-- Mount Austin Sports Complex
INSERT INTO venues (id, name, address, postal_code, city, state, latitude, longitude,
                description, phone_number, email, opening_time, closing_time, is_active)
VALUES (
    '550e8400-e29b-41d4-a716-446655440000',
    'Mount Austin Sports Complex',
    'Jalan Austin Perdana 2, Taman Mount Austin',
    '81100',
    'Johor Bahru',
    'Johor',
    1.5305,
    103.8050,
    'Premier sports facility with 8 badminton courts, fully air-conditioned with professional lighting.',
    '+60 7-234 5678',
    'mountaustin@badmintonbooking.com',
    '08:00:00',
    '22:00:00',
    true
);

-- Aeon Mall Tebrau City
INSERT INTO venues (id, name, address, postal_code, city, state, latitude, longitude,
                description, phone_number, email, opening_time, closing_time, is_active)
VALUES (
    '550e8400-e29b-41d4-a716-446655440001',
    'Aeon Mall Tebrau City',
    'Lot G058, Level G, Aeon Mall Tebrau City, Jalan Tebrau',
    '81100',
    'Johor Bahru',
    'Johor',
    1.5320,
    103.7950,
    'Modern shopping mall with 6 badminton courts, air-conditioned with ample parking.',
    '+60 7-289 0123',
    'aeontebrau@badmintonbooking.com',
    '10:00:00',
    '22:00:00',
    true
);

-- Paradigm Mall Johor Bahru
INSERT INTO venues (id, name, address, postal_code, city, state, latitude, longitude,
                description, phone_number, email, opening_time, closing_time, is_active)
VALUES (
    '550e8400-e29b-41d4-a716-446655440002',
    'Paradigm Mall Johor Bahru',
    'Jalan Skudai, Paradigm Mall JB',
    '81300',
    'Johor Bahru',
    'Johor',
    1.5400,
    103.7300,
    'Premium shopping destination with 10 badminton courts, air-conditioned with professional facilities.',
    '+60 7-555 6789',
    'paradigmjb@badmintonbooking.com',
    '10:00:00',
    '22:00:00',
    true
);

-- Sunway College Indoor Court
INSERT INTO venues (id, name, address, postal_code, city, state, latitude, longitude,
                description, phone_number, email, opening_time, closing_time, is_active)
VALUES (
    '550e8400-e29b-41d4-a716-446655440003',
    'Sunway College Indoor Court',
    'No. 1, Jalan Larkin Selatan',
    '80350',
    'Johor Bahru',
    'Johor',
    1.4850,
    103.8000,
    'Educational institution with 4 indoor badminton courts, available for public booking on weekends.',
    '+60 7-222 3333',
    'sunwaycollege@badmintonbooking.com',
    '08:00:00',
    '22:00:00',
    true
);

-- =============================================
-- INSERT COURTS
-- =============================================

-- Mount Austin Sports Complex Courts
INSERT INTO courts (id, venue_id, name, court_type, surface_type, amenities,
                   hourly_price_weekday, hourly_price_weekend, is_active)
VALUES
('660e8400-e29b-41d4-a716-446655440000', '550e8400-e29b-41d4-a716-446655440000', 'Court 1A', 'indoor', 'air-conditioned',
 '{"lighting": true, "air_conditioning": true, "changing_room": true, "parking": true, "water_cooler": true, "shower": false}',
 12.00, 18.00, true),
('660e8400-e29b-41d4-a716-446655440001', '550e8400-e29b-41d4-a716-446655440000', 'Court 1B', 'indoor', 'air-conditioned',
 '{"lighting": true, "air_conditioning": true, "changing_room": true, "parking": true, "water_cooler": true, "shower": false}',
 12.00, 18.00, true),
('660e8400-e29b-41d4-a716-446655440002', '550e8400-e29b-41d4-a716-446655440000', 'Court 2A', 'indoor', 'air-conditioned',
 '{"lighting": true, "air_conditioning": true, "changing_room": true, "parking": true, "water_cooler": true, "shower": true}',
 15.00, 20.00, true),
('660e8400-e29b-41d4-a716-446655440003', '550e8400-e29b-41d4-a716-446655440000', 'Court 2B', 'indoor', 'air-conditioned',
 '{"lighting": true, "air_conditioning": true, "changing_room": true, "parking": true, "water_cooler": true, "shower": true}',
 15.00, 20.00, true);

-- Aeon Mall Tebrau City Courts
INSERT INTO courts (id, venue_id, name, court_type, surface_type, amenities,
                   hourly_price_weekday, hourly_price_weekend, is_active)
VALUES
('660e8400-e29b-41d4-a716-446655440004', '550e8400-e29b-41d4-a716-446655440001', 'Court A1', 'indoor', 'synthetic',
 '{"lighting": true, "air_conditioning": true, "changing_room": true, "parking": true, "water_cooler": true, "shower": true}',
 10.00, 15.00, true),
('660e8400-e29b-41d4-a716-446655440005', '550e8400-e29b-41d4-a716-446655440001', 'Court A2', 'indoor', 'synthetic',
 '{"lighting": true, "air_conditioning": true, "changing_room": true, "parking": true, "water_cooler": true, "shower": true}',
 10.00, 15.00, true),
('660e8400-e29b-41d4-a716-446655440006', '550e8400-e29b-41d4-a716-446655440001', 'Court B1', 'indoor', 'synthetic',
 '{"lighting": true, "air_conditioning": true, "changing_room": true, "parking": true, "water_cooler": true, "shower": true}',
 12.00, 18.00, true);

-- Paradigm Mall Johor Bahru Courts
INSERT INTO courts (id, venue_id, name, court_type, surface_type, amenities,
                   hourly_price_weekday, hourly_price_weekend, is_active)
VALUES
('660e8400-e29b-41d4-a716-446655440007', '550e8400-e29b-41d4-a716-446655440002', 'Court P1', 'indoor', 'wood',
 '{"lighting": true, "air_conditioning": true, "changing_room": true, "parking": true, "water_cooler": true, "shower": true, "pro_shop": true}',
 15.00, 20.00, true),
('660e8400-e29b-41d4-a716-446655440008', '550e8400-e29b-41d4-a716-446655440002', 'Court P2', 'indoor', 'wood',
 '{"lighting": true, "air_conditioning": true, "changing_room": true, "parking": true, "water_cooler": true, "shower": true, "pro_shop": true}',
 15.00, 20.00, true),
('660e8400-e29b-41d4-a716-446655440009', '550e8400-e29b-41d4-a716-446655440002', 'Court P3', 'indoor', 'wood',
 '{"lighting": true, "air_conditioning": true, "changing_room": true, "parking": true, "water_cooler": true, "shower": true, "pro_shop": true}',
 18.00, 25.00, true);

-- Sunway College Indoor Court
INSERT INTO courts (id, venue_id, name, court_type, surface_type, amenities,
                   hourly_price_weekday, hourly_price_weekend, is_active)
VALUES
('660e8400-e29b-41d4-a716-446655440010', '550e8400-e29b-41d4-a716-446655440003', 'Court S1', 'indoor', 'concrete',
 '{"lighting": true, "air_conditioning": true, "changing_room": true, "parking": true, "water_cooler": false, "shower": false}',
 8.00, 12.00, true),
('660e8400-e29b-41d4-a716-446655440011', '550e8400-e29b-41d4-a716-446655440003', 'Court S2', 'indoor', 'concrete',
 '{"lighting": true, "air_conditioning": true, "changing_room": true, "parking": true, "water_cooler": false, "shower": false}',
 8.00, 12.00, true);

-- =============================================
-- INSERT USERS (Test Accounts)
-- =============================================

-- Admin User
INSERT INTO users (id, email, password_hash, full_name, phone_number, is_active)
VALUES (
    '770e8400-e29b-41d4-a716-446655440000',
    'admin@badmintonbooking.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',  # password: Admin@123
    'System Administrator',
    '+60 12-345-6789',
    true
);

-- Regular Test Users
INSERT INTO users (id, email, password_hash, full_name, phone_number, is_active)
VALUES
('770e8400-e29b-41d4-a716-446655440001', 'john.doe@example.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',  # password: Password@123
    'John Doe',
    '+60 12-111-2222',
    true
),
('770e8400-e29b-41d4-a716-446655440002', 'jane.smith@example.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',  # password: Password@123
    'Jane Smith',
    '+60 12-333-4444',
    true
),
('770e8400-e29b-41d4-a716-446655440003', 'ahmad.razak@example.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',  # password: Password@123
    'Ahmad Razak',
    '+60 12-555-6666',
    true
),
('770e8400-e29b-41d4-a716-446655440004', 'siti.amin@example.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',  # password: Password@123
    'Siti Amin',
    '+60 12-777-8888',
    true
);

-- Inactive User for Testing
INSERT INTO users (id, email, password_hash, full_name, phone_number, is_active)
VALUES (
    '770e8400-e29b-41d4-a716-446655440005', 'inactive.user@example.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',  # password: Password@123
    'Inactive User',
    '+60 12-999-0000',
    false
);

-- =============================================
-- SAMPLE BOOKINGS (for testing)
-- =============================================

-- Future booking
INSERT INTO bookings (id, user_id, court_id, booking_date, start_time, end_time,
                    status, total_price, is_weekend, booking_reference, notes)
VALUES (
    '880e8400-e29b-41d4-a716-446655440000',
    '770e8400-e29b-41d4-a716-446655440001',
    '660e8400-e29b-41d4-a716-446655440000',
    CURRENT_DATE + INTERVAL '7 days',
    '10:00:00',
    '12:00:00',
    'CONFIRMED',
    24.00,
    false,
    'BB' || EXTRACT(EPOCH FROM NOW())::BIGINT || 'TEST001',
    'Test booking - future date'
);

-- Completed booking (past date)
INSERT INTO bookings (id, user_id, court_id, booking_date, start_time, end_time,
                    status, total_price, is_weekend, booking_reference, notes)
VALUES (
    '880e8400-e29b-41d4-a716-446655440001',
    '770e8400-e29b-41d4-a716-446655440002',
    '660e8400-e29b-41d4-a716-446655440001',
    CURRENT_DATE - INTERVAL '3 days',
    '14:00:00',
    '16:00:00',
    'COMPLETED',
    30.00,
    false,
    'BB' || EXTRACT(EPOCH FROM NOW())::BIGINT || 'TEST002',
    'Past booking - already completed'
);

-- Cancelled booking
INSERT INTO bookings (id, user_id, court_id, booking_date, start_time, end_time,
                    status, total_price, is_weekend, cancellation_fee, cancelled_at,
                    cancellation_reason, booking_reference, notes)
VALUES (
    '880e8400-e29b-41d4-a716-446655440002',
    '770e8400-e29b-41d4-a716-446655440003',
    '660e8400-e29b-41d4-a716-446655440002',
    CURRENT_DATE - INTERVAL '5 days',
    '09:00:00',
    '11:00:00',
    'CANCELLED',
    15.00,
    false,
    7.50,
    CURRENT_DATE - INTERVAL '2 days',
    'Emergency - work conflict',
    'BB' || EXTRACT(EPOCH FROM NOW())::BIGINT || 'TEST003',
    'Test cancelled booking'
);

-- =============================================
-- SAMPLE PAYMENTS (for testing)
-- =============================================

-- Completed payment
INSERT INTO payments (id, booking_id, payment_reference, amount, currency,
                      status, payment_method, payment_completed_at, metadata)
VALUES (
    '990e8400-e29b-41d4-a716-446655440000',
    '880e8400-e29b-41d4-a716-446655440001',
    'PAY' || EXTRACT(EPOCH FROM NOW())::BIGINT || 'TEST001',
    24.00,
    'MYR',
    'COMPLETED',
    'TNG_EWALLET',
    CURRENT_DATE - INTERVAL '3 days',
    '{"tngTransactionId": "TNG123456789", "tngStatus": "SUCCESS"}'::jsonb
);

-- Failed payment
INSERT INTO payments (id, booking_id, payment_reference, amount, currency,
                      status, payment_method, failure_reason, metadata)
VALUES (
    '990e8400-e29b-41d4-a716-446655440001',
    '880e8400-e29b-41d4-a716-446655440000',
    'PAY' || EXTRACT(EPOCH FROM NOW())::BIGINT || 'TEST002',
    24.00,
    'MYR',
    'FAILED',
    'TNG_EWALLET',
    'Insufficient balance',
    '{"tngTransactionId": "TNG987654321", "tngStatus": "FAILED", "errorCode": "INSUFFICIENT_FUNDS"}'::jsonb
);

-- Refunded payment
INSERT INTO payments (id, booking_id, payment_reference, amount, currency,
                      status, payment_method, refund_amount, refund_reference, refunded_at, metadata)
VALUES (
    '990e8400-e29b-41d4-a716-446655440002',
    '880e8400-e29b-41d4-a716-446655440002',
    'PAY' || EXTRACT(EPOCH FROM NOW())::BIGINT || 'TEST003',
    15.00,
    'MYR',
    'REFUNDED',
    'TNG_EWALLET',
    7.50,
    'REF' || EXTRACT(EPOCH FROM NOW())::BIGINT || 'TEST001',
    CURRENT_DATE - INTERVAL '2 days',
    '{"tngTransactionId": "TNG555555555", "refundReference": "REF123456789", "tngStatus": "REFUNDED"}'::jsonb
);

-- =============================================
-- SAMPLE EMAIL LOGS (for testing)
-- =============================================

INSERT INTO email_logs (id, recipient_email, subject, template_name, booking_id, status, sent_at)
VALUES
('aa0e8400-e29b-41d4-a716-446655440000', 'john.doe@example.com', 'Booking Confirmation - BBTEST001', 'booking-confirmation',
 '880e8400-e29b-41d4-a716-446655440000', 'SENT', CURRENT_DATE - INTERVAL '3 days'),
('aa0e8400-e29b-41d4-a716-446655440001', 'jane.smith@example.com', 'Booking Cancelled - BBTEST003', 'booking-cancellation',
 '880e8400-e29b-41d4-a716-446655440002', 'SENT', CURRENT_DATE - INTERVAL '2 days');

-- =============================================
-- CREATE INDEXES FOR BETTER PERFORMANCE
-- =============================================

-- Create GIN index for JSONB columns (amenities, metadata)
CREATE INDEX IF NOT EXISTS idx_courts_amenities_gin ON courts USING GIN (amenities);
CREATE INDEX IF NOT EXISTS idx_payments_metadata_gin ON payments USING GIN (metadata);

-- Create composite index for common queries
CREATE INDEX IF NOT EXISTS idx_bookings_user_date_status ON bookings(user_id, booking_date, status);
CREATE INDEX IF NOT EXISTS idx_bookings_court_date_status ON bookings(court_id, booking_date, status);
CREATE INDEX IF NOT EXISTS idx_payments_booking_status ON payments(booking_id, status);

-- =============================================
-- ANALYZE TABLES FOR QUERY PLANNER STATISTICS
-- =============================================

ANALYZE users;
ANALYZE venues;
ANALYZE courts;
ANALYZE bookings;
ANALYZE payments;
ANALYZE email_logs;

-- =============================================
-- SEED DATA COMPLETION
-- =============================================

-- Note: All seed data has been inserted successfully
-- Default passwords for test users: Password@123
-- Admin user: admin@badmintonbooking.com
-- Regular users: john.doe@example.com, jane.smith@example.com, ahmad.razak@example.com, siti.amin@example.com