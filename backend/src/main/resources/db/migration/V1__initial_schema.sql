CREATE TABLE IF NOT EXISTS product (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255),
    description VARCHAR(255),
    category VARCHAR(255),
    price DOUBLE PRECISION NOT NULL,
    discount_price DOUBLE PRECISION NOT NULL,
    image_url VARCHAR(255),
    quantity INTEGER NOT NULL,
    material VARCHAR(255),
    color VARCHAR(255),
    rating DOUBLE PRECISION NOT NULL,
    featured BOOLEAN NOT NULL,
    reviews INTEGER NOT NULL,
    collection VARCHAR(255),
    badge VARCHAR(255),
    secondary_image_url VARCHAR(255),
    third_image_url VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS customer_user (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(32) NOT NULL,
    enabled BOOLEAN NOT NULL,
    verification_token VARCHAR(255) UNIQUE,
    verification_expiry TIMESTAMP WITH TIME ZONE,
    password_reset_token VARCHAR(255) UNIQUE,
    password_reset_expiry TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE,
    updated_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE IF NOT EXISTS revoked_token (
    id BIGSERIAL PRIMARY KEY,
    jti VARCHAR(255) NOT NULL UNIQUE,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE IF NOT EXISTS customer_address (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL REFERENCES customer_user(id),
    full_name VARCHAR(255) NOT NULL,
    phone VARCHAR(32) NOT NULL,
    address_line_one VARCHAR(255) NOT NULL,
    address_line_two VARCHAR(255),
    city VARCHAR(255) NOT NULL,
    state VARCHAR(255) NOT NULL,
    pincode VARCHAR(32) NOT NULL,
    is_default BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE,
    updated_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE IF NOT EXISTS customer_order (
    id BIGSERIAL PRIMARY KEY,
    order_number VARCHAR(255) NOT NULL UNIQUE,
    payment_method VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL,
    amount_paise BIGINT NOT NULL,
    subtotal_paise BIGINT NOT NULL,
    delivery_paise BIGINT NOT NULL,
    currency VARCHAR(16),
    razorpay_order_id VARCHAR(255),
    razorpay_payment_id VARCHAR(255),
    razorpay_signature VARCHAR(255),
    customer_name VARCHAR(255),
    customer_email VARCHAR(255),
    customer_phone VARCHAR(255),
    address VARCHAR(255),
    city VARCHAR(255),
    state VARCHAR(255),
    pincode VARCHAR(255),
    customer_id BIGINT REFERENCES customer_user(id),
    shipping_address_id BIGINT REFERENCES customer_address(id),
    created_at TIMESTAMP WITH TIME ZONE,
    updated_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE IF NOT EXISTS order_item (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES customer_order(id),
    product_id BIGINT,
    product_name VARCHAR(255),
    quantity INTEGER NOT NULL,
    unit_price_paise BIGINT NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_customer_order_customer ON customer_order(customer_id);
CREATE INDEX IF NOT EXISTS idx_customer_order_created ON customer_order(created_at);
CREATE INDEX IF NOT EXISTS idx_customer_address_customer ON customer_address(customer_id);
CREATE INDEX IF NOT EXISTS idx_order_item_order ON order_item(order_id);

INSERT INTO product (id, name, description, category, price, discount_price, image_url, quantity, material, color, rating, featured, reviews, collection, badge, secondary_image_url, third_image_url) VALUES
(1, 'Rosy Pearl Drop Earrings', 'Hand-finished pearl drops with a delicate rose-gold setting, designed for elegant everyday sparkle.', 'Earrings', 1299, 899, 'assets/products/pearl-hearts.jpeg', 42, 'Pearl & Alloy', 'Rose Gold', 4.8, TRUE, 328, 'Pearl Earrings', 'Bestseller', 'assets/products/pearl-hearts.jpeg', 'assets/products/pearl-hearts.jpeg'),
(2, 'Royal Kundan Jhumkas', 'Statement jhumkas inspired by heritage craftsmanship and finished with luminous kundan details.', 'Earrings', 1899, 1299, 'assets/products/jhumka-kundan.jpeg', 28, 'Kundan & Alloy', 'Gold', 4.9, TRUE, 416, 'Jhumkas', 'Trending', 'assets/products/jhumka-kundan.jpeg', 'assets/products/jhumka-kundan.jpeg'),
(3, 'Moonlit Chandbalis', 'Graceful crescent chandbalis with a soft pearl fringe for festive evenings and celebrations.', 'Earrings', 1599, 1099, 'assets/products/chandbali-pearl.jpeg', 35, 'Pearl & Alloy', 'Champagne Gold', 4.7, TRUE, 274, 'Chandbalis', 'New', 'assets/products/chandbali-pearl.jpeg', 'assets/products/chandbali-pearl.jpeg'),
(4, 'Blush Floral Studs', 'Petal-shaped floral studs with a subtle blush enamel finish and crystal sparkle.', 'Earrings', 799, 549, 'assets/products/floral-bloom.jpeg', 75, 'Enamel & Alloy', 'Blush Pink', 4.6, TRUE, 198, 'Floral Earrings', 'Daily Favourite', 'assets/products/floral-bloom.jpeg', 'assets/products/floral-bloom.jpeg'),
(5, 'Golden Halo Hoops', 'Lightweight polished hoops with a slim golden halo for effortless everyday styling.', 'Earrings', 999, 699, 'assets/products/hoop-gold.jpeg', 64, 'Gold Plated Alloy', 'Gold', 4.8, TRUE, 352, 'Hoop Earrings', 'Best Value', 'assets/products/hoop-gold.jpeg', 'assets/products/hoop-gold.jpeg'),
(6, 'Ivory Pearl Studs', 'Minimal pearl studs with an ivory glow, perfect for workdays and understated occasions.', 'Earrings', 699, 479, 'assets/products/stud-fashion.jpg', 90, 'Pearl & Brass', 'Ivory', 4.7, FALSE, 221, 'Stud Earrings', 'Daily Wear', 'assets/products/stud-fashion.jpg', 'assets/products/stud-fashion.jpg'),
(7, 'Lavender Dream Drops', 'Modern crystal drops in a soft lavender tone for a contemporary western look.', 'Earrings', 1199, 799, 'assets/products/western-modern.jpeg', 54, 'Crystal & Alloy', 'Lavender', 4.5, FALSE, 147, 'Western Earrings', 'New', 'assets/products/western-modern.jpeg', 'assets/products/western-modern.jpeg'),
(8, 'Bridal Heirloom Jhumkas', 'An ornate bridal pair with layered pearls, kundan work and a rich antique-gold finish.', 'Earrings', 2499, 1799, 'assets/products/bridal-heritage.jpeg', 18, 'Kundan, Pearl & Alloy', 'Antique Gold', 4.9, TRUE, 503, 'Bridal Earrings', 'Limited Edition', 'assets/products/bridal-heritage.jpeg', 'assets/products/bridal-heritage.jpeg'),
(9, 'Peach Party Chandeliers', 'Dazzling chandelier earrings with peach stones and a playful cascade of crystals.', 'Earrings', 1399, 949, 'assets/products/party-1.svg', 47, 'Crystal & Alloy', 'Peach', 4.6, FALSE, 189, 'Party Wear Earrings', 'Party Pick', 'assets/products/party-1.svg', 'assets/products/party-1.svg'),
(10, 'Classic Gold Daily Hoops', 'Comfortable medium hoops with a polished gold finish made for all-day wear.', 'Earrings', 849, 599, 'assets/products/daily-1.svg', 83, 'Gold Plated Alloy', 'Soft Gold', 4.7, FALSE, 267, 'Daily Wear Earrings', 'Daily Wear', 'assets/products/daily-1.svg', 'assets/products/daily-1.svg'),
(11, 'Traditional Temple Drops', 'Temple-inspired drop earrings with carved detailing and a warm antique finish.', 'Earrings', 1699, 1199, 'assets/products/traditional-1.svg', 31, 'Alloy & Stone', 'Antique Gold', 4.8, TRUE, 305, 'Traditional Earrings', 'Heritage Edit', 'assets/products/traditional-1.svg', 'assets/products/traditional-1.svg'),
(12, 'Rose Petal Pearl Earrings', 'Romantic pearl earrings framed by rose-toned petals and delicate crystal accents.', 'Earrings', 1499, 999, 'assets/products/rose-pearl-1.svg', 39, 'Pearl, Crystal & Alloy', 'Rose Pink', 4.8, TRUE, 244, 'Pearl Earrings', 'Love This', 'assets/products/rose-pearl-1.svg', 'assets/products/rose-pearl-1.svg');

SELECT setval(pg_get_serial_sequence('product', 'id'), 12, true);
