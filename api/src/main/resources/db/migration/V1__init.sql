CREATE TABLE receipts (
    id UUID PRIMARY KEY,
    filename TEXT NOT NULL,
    stored_path TEXT NOT NULL,
    ocr_txt_path TEXT,
    subtotal NUMERIC(12,2),
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE receipt_items (
    id BIGSERIAL PRIMARY KEY,
    receipt_id UUID REFERENCES receipts(id) ON DELETE CASCADE,
    name TEXT NOT NULL,
    qty INT NOT NULL DEFAULT 1,
    price NUMERIC(12, 2) NOT NULL,
    category TEXT
);

CREATE INDEX idx_receipt_items_receipt on receipt_items(receipt_id);