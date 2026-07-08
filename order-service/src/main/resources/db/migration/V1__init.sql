CREATE TABLE orders (
    id                  BIGSERIAL PRIMARY KEY,
    order_number        VARCHAR(32)  NOT NULL UNIQUE,
    customer_document   VARCHAR(20)  NOT NULL,
    status              VARCHAR(24)  NOT NULL,
    total_amount        NUMERIC(10,2) NOT NULL,
    description         VARCHAR(255),
    created_at          TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at          TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_orders_customer ON orders (customer_document);

-- massa de dados de demonstração
INSERT INTO orders (order_number, customer_document, status, total_amount, description, created_at, updated_at) VALUES
('CEA-000123', '12345678900', 'ENTREGUE', 259.90, 'Vestido midi floral + jaqueta jeans', now() - interval '5 days', now() - interval '2 days'),
('CEA-000124', '12345678900', 'EM_TRANSITO', 89.90, 'Camiseta básica algodão', now() - interval '1 days', now()),
('CEA-000125', '98765432100', 'ENTREGUE', 410.00, 'Conjunto blazer + calça alfaiataria', now() - interval '45 days', now() - interval '40 days'),
('CEA-000126', '98765432100', 'CANCELADO', 129.90, 'Tênis casual', now() - interval '10 days', now() - interval '9 days');
