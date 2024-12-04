# Product Service for the Distributed E-Commerce Project

This service provides product data for the frontend and is called by the checkout service to reduce the stock of the 
products.

# Building the service (from root folder)

    mvnw -f ./product-service/pom.xml clean verify

# Starting the service (from root folder)

    mvnw -f ./product-service/pom.xml quarkus:dev


# Persisting data

As the product service should store new products arriving created via the frontend from an admin user and serve all available products (including the stock / availability) to the frontend, it makes sense to persist the products in a database. This service therefore contains an in-memory database called "H2" (http://h2database.com/html/main.html) which can be used for this purpose and is started automatically when the service starts, examples on how to store, delete and query data from this database can be found in the following code locations:

    edu.hm.dako.ecommerce.DBService (service that interacts with the database)

    edu.hm.dako.ecommerce.TestEntity (data that is being stored in the database)

    edu.hm.dako.ecommerce.ProductService.handlePersistenceIfRequired (example on how to use the TestEntity and DBService)

    edu.hm.dako.ecommerce.ReservationEntity: Stores reservation details for product reservations.

    edu.hm.dako.ecommerce.ProductEntity: Represents the product data being stored in the database.

    edu.hm.dako.ecommerce.Stock: Represents the stock information associated with each product.

# Example Code Snippets
To interact with the database, here are some example code snippets for common tasks:

Creating a New Product

To create a new product and persist it in the database:

    ProductEntity newProduct = new ProductEntity();
    newProduct.setName("New Product");
    newProduct.setPrice(99.99);
    newProduct.setShortDescription("Short description");
    newProduct.setDescription("Detailed product description");
    newProduct.setStock(100);
    
    dbService.createEntity(newProduct);

Querying All Products

To get a list of all products from the database:

    List<ProductEntity> allProducts = dbService.getAllProductsFromDB();

Reserving Products

To reserve products for a specific reservation:

    dbService.reserveProductsInDB("reservation123", "productID123", 10);

# How It Works

The product service manages product data by performing the following operations:

Creating and Storing Products: Admin users can create new products, which are stored in the database.

Stock Management: The service tracks product stock and reduces it when products are reserved by users.

Reservations: Users can reserve products, and the system ensures that the stock is updated accordingly.

The service interacts with the database using the DBService, which handles creating, retrieving, and deleting entities like ProductEntity, Stock, and ReservationEntity.

