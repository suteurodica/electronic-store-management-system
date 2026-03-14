# Electronic Store Management System

Java application for managing products and orders in an electronic store.

## Description

This project implements a store management system that allows managing products and orders using different repository implementations and persistence mechanisms.

The application follows a layered architecture that separates the domain logic, data access and user interface.

## Features

- product management
- order management
- CRUD operations
- layered architecture
- multiple repository implementations:
  - InMemory
  - Text file
  - Binary file
  - JSON
  - Database
  - Hibernate
- exception handling
- reports generated using Java Streams
- console and JavaFX user interface

## Technologies

- Java
- Maven
- Hibernate
- SQL
- JavaFX
- JUnit
- Java Streams

## Architecture

The application follows a layered architecture:

- **Domain** – entities
- **Repository** – data storage and persistence
- **Service** – business logic
- **UI** – user interface (console / JavaFX)

## Project Structure
