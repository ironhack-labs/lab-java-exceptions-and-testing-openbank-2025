 Spring Boot Store API (OpenBank Lab)
Hi! This is my 10th lab project for the Ironhack bootcamp. It is a simple REST API built with Java and Spring Boot that manages a list of Products and Customers.

 What this project does
This application acts like a mini-server for a store. It allows you to:

Manage Products: You can add new products, see a list of everything in stock, search by name or category, and even filter by price.

Manage Customers: You can create new customer profiles, update their info, or delete them using their email address.

Security: All product routes are protected by a simple "API-Key" security check to make sure only authorized people can see the data.

How it works
The project is split into three main parts:

Models: These are the "blueprints" for our data (what a Product or Customer looks like).

Services: This is where the logic happens (adding to the list, filtering prices).

Controllers: These are the "doors" to our app. They listen for requests from the internet (like from Postman) and send back answers.

How to run it
Make sure you have Java 17 and IntelliJ IDEA installed.

Open the project and let Maven download the dependencies.

Find the file SpringbootApplication.java and click the green Play button.

The server will start on http://localhost:8080.

 Testing with Postman
To use the product routes, you must add a Header in Postman:

Key: API-Key

Value: 123456

If you forget this, the server will tell you "Invalid API Key" and block your request!

 Automated Tests
I have also written MockMVC tests to make sure the code doesn't break.

To run them, right-click the src/test/java folder and select Run 'All Tests'.

These tests check if the server correctly returns 404 Not Found when you look for a product that doesn't exist.