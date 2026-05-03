# Coursework Report

## Module
Java FX

## Coursework Title
JavaFX Standalone Application Development

## Selected Project
Book Rental Management System

## Project Overview
The Book Rental Management System is a standalone desktop application designed for libraries and bookstores to manage book rental operations. The system supports book registration, customer management, rental transactions, return processing, overdue fine calculation, search/filtering, and basic reporting.

## Technologies Used
- JavaFX for the desktop user interface
- MySQL for database storage
- JDBC for database connectivity
- Maven for dependency management

## Main Functionalities
1. User login and authentication.
2. Book registration with title, author, category, and quantity.
3. Customer registration with contact details.
4. Rental process with issue date and due date.
5. Return process with overdue fine calculation.
6. Search and filter books, customers, and rentals.
7. Dashboard summary.
8. Rental report export as CSV.

## Database Tables
- users
- books
- customers
- rentals

## Fine Calculation
The system calculates overdue fine based on the due date and actual return date. The fine rate is Rs. 50 per overdue day.

## Conclusion
This project demonstrates a practical JavaFX standalone application connected to a MySQL database. It follows real-world business requirements and includes validation, CRUD operations, transaction handling, and reporting.
