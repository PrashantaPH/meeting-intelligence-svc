# ☕ Spring Boot Meeting Insights API

This backend service powers the Meeting Dashboard frontend. It provides RESTful APIs to fetch meeting transcripts, summaries, action items, and analytics. It also integrates with AI services to extract insights from meeting data.

---

## 🚀 Features

- RESTful APIs for meeting data
- Integration with **Gemini AI** for extracting summaries and action items
- Uses **PostgreSQL** for structured data storage
- Uses **MongoDB** for storing unstructured meeting documents
- Publishes and consumes events via **Google Cloud Pub/Sub**
- Built with **Spring Boot** and **Spring Data JPA**

---

## 🛠 Tech Stack

- **Java 21+**
- **Spring Boot 3.5.6**
- **Spring Web** – REST APIs
- **Spring Data JPA** – PostgreSQL integration
- **Spring Data MongoDB** – NoSQL document storage
- **Google Cloud Pub/Sub** – Event-driven architecture
- **Gemini AI** – For generating meeting insights
- **Maven** – Build and dependency management

---

## 📦 Getting Started

### Prerequisites

- Java 21+
- Maven 3.8+
- PostgreSQL and MongoDB running locally or in the cloud
- Google Cloud credentials (for Pub/Sub)
- Gemini AI API key

### Running the App


# Build the project
mvn clean install

# Run the application
mvn spring-boot:run