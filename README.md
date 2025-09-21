# E-Commerce Order Processing System

This project is an **E-commerce Order Processing System** built with **Spring Boot 3.x** that demonstrates key enterprise-level concepts such as **clean architecture**, **transactional behavior**, **asynchronous event handling**, and containerized deployment with **Docker**.

---

## Prerequisites

Before you begin, ensure you have the following installed on your system:

* **Java Development Kit (JDK) 17** or higher
* **Docker** and **Docker Compose**
* **Maven** (optional, as the project includes the Maven Wrapper)

---

## Getting Started

Follow these steps to set up and run the application using Docker Compose.

### Start the Application and Database

Use the provided script to build the Docker image and start both the Spring Boot application and the PostgreSQL database in the background.

```
./scripts/start.sh
````

The application will be accessible at `http://localhost:8080`.

### Stop the Application

To stop and remove the containers, use the stop script.

```
./scripts/stop.sh
```

-----

## Usage

The project includes a few scripts to streamline development.

* **Start the Application:**

  ```
  ./scripts/start.sh
  ```

  This command builds the project and starts the application and database containers.

* **Run All Tests:**

  ```
  ./scripts/start.sh -t
  ```

  This command builds the project, runs all unit and integration tests, and then shuts down the containers.

-----

## API Endpoints

The application exposes the following REST API endpoints:

| Endpoint | Method | Description |
| :--- | :--- | :--- |
| `/api/orders` | `POST` | Creates a new order. Requires a JSON body. |
| `/api/orders` | `GET` | Fetches a paginated list of all orders. Supports query parameters for pagination. |
| `/api/orders/high-value` | `GET` | Fetches a list of orders with a total amount greater than $1000. |

### Example POST request to create an order:

```http
POST http://localhost:8080/api/orders
Content-Type: application/json
X-API-Key: YOUR_API_KEY_HERE

{
  "customerId": "customer-123",
  "items": [
    {
      "productId": 1,
      "quantity": 2
    },
    {
      "productId": 2,
      "quantity": 1
    }
  ]
}
```

