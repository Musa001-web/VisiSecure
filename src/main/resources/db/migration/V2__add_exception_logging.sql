-- Add exception_logs table
CREATE TABLE IF NOT EXISTS exception_logs (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID REFERENCES tenants(id) ON DELETE SET NULL,
    user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    exception_type VARCHAR(200) NOT NULL,
    exception_message TEXT,
    stack_trace TEXT,
    request_method VARCHAR(10),
    request_url TEXT,
    request_headers TEXT,
    request_body TEXT,
    response_status INTEGER,
    ip_address VARCHAR(45),
    user_agent TEXT,
    handled BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for exception_logs
CREATE INDEX IF NOT EXISTS idx_exception_logs_tenant_id ON exception_logs(tenant_id);
CREATE INDEX IF NOT EXISTS idx_exception_logs_user_id ON exception_logs(user_id);
CREATE INDEX IF NOT EXISTS idx_exception_logs_exception_type ON exception_logs(exception_type);
CREATE INDEX IF NOT EXISTS idx_exception_logs_created_at ON exception_logs(created_at);
CREATE INDEX IF NOT EXISTS idx_exception_logs_handled ON exception_logs(handled);

-- Update audit_logs table to include success/failure status
ALTER TABLE audit_logs 
ADD COLUMN IF NOT EXISTS success BOOLEAN DEFAULT TRUE,
ADD COLUMN IF NOT EXISTS error_message TEXT,
ADD COLUMN IF NOT EXISTS execution_time_ms BIGINT;

-- Create indexes for the new columns
CREATE INDEX IF NOT EXISTS idx_audit_logs_success ON audit_logs(success);
CREATE INDEX IF NOT EXISTS idx_audit_logs_execution_time ON audit_logs(execution_time_ms);
