// Switch to the product-service database
db = db.getSiblingDB('product-service');

// Create a user for the application
db.createUser({
  user: 'admin',
  pwd: 'password123',
  roles: [
    {
      role: 'readWrite',
      db: 'product-service'
    }
  ]
});

// Create the product collection
db.createCollection('product');

// Insert sample data for testing
db.product.insertMany([
  {
    name: "Sample iPhone 15",
    description: "Pre-loaded sample product for testing Docker",
    price: NumberDecimal("999.99")
  },
  {
    name: "Sample Samsung Galaxy",
    description: "Another pre-loaded sample product",
    price: NumberDecimal("899.99")
  }
]);

print("✅ Database initialized successfully with sample data!");
