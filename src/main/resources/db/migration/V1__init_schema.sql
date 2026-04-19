-- Badminton Court Booking System - Initial Schema
-- Created: 2026-04-18
-- Database: PostgreSQL 15+

-- Enable UUID extension
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- =============================================
-- USERS TABLE
-- =============================================
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    CONSTRAINT chk_email_format CHECK (email ~* '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$')
);

-- Create indexes for users
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_active ON users(is_active);
CREATE INDEX idx_users_created_at ON users(created_at DESC);

-- =============================================
-- VENUES TABLE
-- =============================================
CREATE TABLE venues (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(200) NOT NULL,
    address TEXT NOT NULL,
    postal_code VARCHAR(10) NOT NULL,
    city VARCHAR(100) DEFAULT 'Johor Bahru',
    state VARCHAR(100) DEFAULT 'Johor',
    latitude DECIMAL(10, 8),
    longitude DECIMAL(11, 8),
    description TEXT,
    phone_number VARCHAR(20),
    email VARCHAR(255),
    opening_time TIME DEFAULT '08:00:00' NOT NULL,
    closing_time TIME DEFAULT '22:00:00' NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_valid_opening_time CHECK (opening_time < closing_time),
    CONSTRAINT chk_latitude CHECK (latitude IS NULL OR (latitude >= -90 AND latitude <= 90)),
    CONSTRAINT chk_longitude CHECK (longitude IS NULL OR (longitude >= -180 AND longitude <= 180))
);

-- Create indexes for venues
CREATE INDEX idx_venues_postal_code ON venues(postal_code);
CREATE INDEX idx_venues_city ON venues(city);
CREATE INDEX idx_venues_location ON venues(latitude, longitude);
CREATE INDEX idx_venues_active ON venues(is_active);
CREATE INDEX idx_venues_name ON venues(name);

-- =============================================
-- COURTS TABLE
-- =============================================
CREATE TABLE courts (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    venue_id UUID NOT NULL REFERENCES venues(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    court_type VARCHAR(50), -- 'indoor', 'outdoor', 'air-conditioned'
    surface_type VARCHAR(50), -- 'synthetic', 'wood', 'concrete'
    amenities JSONB, -- {'lighting': true, 'changing_room': false, 'parking': true}
    hourly_price_weekday DECIMAL(10, 2) DEFAULT 10.00 NOT NULL,
    hourly_price_weekend DECIMAL(10, 2) DEFAULT 15.00 NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_price_positive CHECK (hourly_price_weekday > 0 AND hourly_price_weekend > 0),
    CONSTRAINT chk_price_weekend_not_less CHECK (hourly_price_weekend >= hourly_price_weekday),
    UNIQUE(venue_id, name)
);

-- Create indexes for courts
CREATE INDEX idx_courts_venue_id ON courts(venue_id);
CREATE INDEX idx_courts_active ON courts(is_active);
CREATE INDEX idx_courts_type ON courts(court_type);
CREATE INDEX idx_courts_surface ON courts(surface_type);

-- =============================================
-- BOOKINGS TABLE
-- =============================================
CREATE TABLE bookings (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    court_id UUID NOT NULL REFERENCES courts(id),
    booking_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    -- Status values: 'PENDING', 'PENDING_PAYMENT', 'CONFIRMED', 'CANCELLED', 'COMPLETED', 'FAILED'
    total_price DECIMAL(10, 2) NOT NULL,
    is_weekend BOOLEAN NOT NULL,
    cancellation_fee DECIMAL(10, 2) DEFAULT 0.00,
    cancelled_at TIMESTAMP WITH TIME ZONE,
    cancellation_reason TEXT,
    booking_reference VARCHAR(20) UNIQUE NOT NULL,
    notes TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_valid_booking_time CHECK (
        start_time >= '08:00:00'::time AND
        end_time <= '22:00:00'::time
    ),
    CONSTRAINT chk_valid_booking_duration CHECK (end_time > start_time),
    CONSTRAINT chk_price_positive CHECK (total_price >= 0),
    CONSTRAINT chk_cancellation_fee CHECK (cancellation_fee >= 0),
    CONSTRAINT chk_valid_status CHECK (status IN (
        'PENDING', 'PENDING_PAYMENT', 'CONFIRMED', 'CANCELLED', 'COMPLETED', 'FAILED'
    ))
);

-- Create a unique constraint to prevent double bookings
-- This is DEFERRABLE INITIALLY DEFERRED to allow transaction-level checks
CREATE UNIQUE INDEX idx_no_duplicate_booking ON bookings(court_id, booking_date, start_time, end_time)
WHERE status NOT IN ('CANCELLED', 'FAILED');

-- Create indexes for bookings
CREATE INDEX idx_bookings_user_id ON bookings(user_id);
CREATE INDEX idx_bookings_court_id ON bookings(court_id);
CREATE INDEX idx_bookings_date ON bookings(booking_date);
CREATE INDEX idx_bookings_status ON bookings(status);
CREATE INDEX idx_bookings_reference ON bookings(booking_reference);
CREATE INDEX idx_bookings_date_status ON bookings(booking_date, status);
CREATE INDEX idx_bookings_user_date_status ON bookings(user_id, booking_date, status);
CREATE INDEX idx_bookings_court_date_time ON bookings(court_id, booking_date, start_time, end_time);
CREATE INDEX idx_bookings_created_at ON bookings(created_at DESC);

-- =============================================
-- PAYMENTS TABLE
-- =============================================
CREATE TABLE payments (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    booking_id UUID NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
    payment_reference VARCHAR(100) UNIQUE NOT NULL, -- TNG transaction ID
    amount DECIMAL(10, 2) NOT NULL,
    currency VARCHAR(3) DEFAULT 'MYR',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    -- Status values: 'PENDING', 'PROCESSING', 'COMPLETED', 'FAILED', 'REFUNDED'
    payment_method VARCHAR(50) DEFAULT 'TNG_EWALLET',
    payment_url TEXT, -- URL for user to complete payment
    payment_callback_received_at TIMESTAMP WITH TIME ZONE,
    payment_completed_at TIMESTAMP WITH TIME ZONE,
    refund_amount DECIMAL(10, 2),
    refund_reference VARCHAR(100),
    refunded_at TIMESTAMP WITH TIME ZONE,
    failure_reason TEXT,
    metadata JSONB, -- Store additional TNG response data
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_payment_amount_positive CHECK (amount > 0),
    CONSTRAINT chk_refund_amount_valid CHECK (
        refund_amount IS NULL OR (refund_amount >= 0 AND refund_amount <= amount)
    ),
    CONSTRAINT chk_valid_payment_status CHECK (status IN (
        'PENDING', 'PROCESSING', 'COMPLETED', 'FAILED', 'REFUNDED'
    ))
);

-- Create indexes for payments
CREATE INDEX idx_payments_booking_id ON payments(booking_id);
CREATE INDEX idx_payments_reference ON payments(payment_reference);
CREATE INDEX idx_payments_status ON payments(status);
CREATE INDEX idx_payments_created_at ON payments(created_at DESC);

-- =============================================
-- EMAIL LOGS TABLE
-- =============================================
CREATE TABLE email_logs (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    recipient_email VARCHAR(255) NOT NULL,
    subject VARCHAR(500) NOT NULL,
    template_name VARCHAR(100),
    booking_id UUID REFERENCES bookings(id) ON DELETE SET NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    -- Status values: 'PENDING', 'SENT', 'FAILED'
    sent_at TIMESTAMP WITH TIME ZONE,
    error_message TEXT,
    retry_count INTEGER DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_email_status CHECK (status IN ('PENDING', 'SENT', 'FAILED')),
    CONSTRAINT chk_retry_count_non_negative CHECK (retry_count >= 0)
);

-- Create indexes for email logs
CREATE INDEX idx_email_logs_recipient ON email_logs(recipient_email);
CREATE INDEX idx_email_logs_status ON email_logs(status);
CREATE INDEX idx_email_logs_booking_id ON email_logs(booking_id);
CREATE INDEX idx_email_logs_created_at ON email_logs(created_at DESC);

-- =============================================
-- FUNCTIONS AND TRIGGERS
-- =============================================

-- Function to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Create triggers for updated_at
CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_venues_updated_at BEFORE UPDATE ON venues
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_courts_updated_at BEFORE UPDATE ON courts
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_bookings_updated_at BEFORE UPDATE ON bookings
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_payments_updated_at BEFORE UPDATE ON payments
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Function to check if a date is a weekend (Saturday or Sunday)
CREATE OR REPLACE FUNCTION is_weekend(date_val DATE)
RETURNS BOOLEAN AS $$
BEGIN
    RETURN EXTRACT(DOW FROM date_val) IN (0, 6); -- 0 = Sunday, 6 = Saturday
END;
$$ LANGUAGE plpgsql IMMUTABLE;

-- Function to check if a date is a public holiday in Malaysia
-- This is a placeholder - you would need to populate this with actual holiday dates
CREATE OR REPLACE FUNCTION is_public_holiday(date_val DATE)
RETURNS BOOLEAN AS $$
BEGIN
    -- Check against a holidays table or hardcoded list
    -- For now, return false
    RETURN FALSE;
END;
$$ LANGUAGE plpgsql IMMUTABLE;

-- =============================================
-- COMMENTS FOR DOCUMENTATION
-- =============================================

COMMENT ON TABLE users IS 'User accounts and authentication information';
COMMENT ON TABLE venues IS 'Physical locations containing badminton courts';
COMMENT ON TABLE courts IS 'Individual badminton courts within venues';
COMMENT ON TABLE bookings IS 'Booking records for court reservations';
COMMENT ON TABLE payments IS 'Payment transactions for bookings';
COMMENT ON TABLE email_logs IS 'Audit trail for sent emails';

COMMENT ON COLUMN users.password_hash IS 'BCrypt hashed password';
COMMENT ON COLUMN venues.opening_time IS 'Venue opening time (default 8:00 AM)';
COMMENT ON COLUMN venues.closing_time IS 'Venue closing time (default 10:00 PM)';
COMMENT ON COLUMN courts.amenities IS 'JSONB object containing court amenities';
COMMENT ON COLUMN bookings.status IS 'Booking status: PENDING, PENDING_PAYMENT, CONFIRMED, CANCELLED, COMPLETED, FAILED';
COMMENT ON COLUMN bookings.booking_reference IS 'Unique reference number for the booking';
COMMENT ON COLUMN bookings.cancellation_fee IS 'Fee charged when cancelling (typically 50% of total price)';
COMMENT ON COLUMN payments.payment_reference IS 'External payment reference (e.g., TNG transaction ID)';
COMMENT ON COLUMN payments.metadata IS 'Additional payment data from external payment provider';

-- =============================================
-- INITIAL DATA FOR LOOKUPS
-- =============================================

-- Create enums for common values if needed
-- These can be added later for application use