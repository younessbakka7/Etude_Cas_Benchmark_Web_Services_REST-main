-- Jeu reproductible de 2 000 catégories et 100 000 items pour PostgreSQL.
INSERT INTO category (code, name, updated_at)
SELECT 'CAT-' || lpad(n::text, 4, '0'), 'Category ' || n, now()
FROM generate_series(1, 2000) AS n
ON CONFLICT (code) DO NOTHING;

INSERT INTO item (sku, name, price, stock, category_id, updated_at)
SELECT 'SKU-' || lpad(n::text, 6, '0'), 'Item ' || n,
       round((1 + random() * 999)::numeric, 2), (random() * 500)::int,
       ((n - 1) % 2000) + 1, now()
FROM generate_series(1, 100000) AS n
ON CONFLICT (sku) DO NOTHING;
