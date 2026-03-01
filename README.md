🌿 Organic Business Web Application : <br>

Project Desc : Organic Business Web Application

=> The Organic Business Web Application is a role-based e-commerce platform designed to sell organic products online.
It provides a secure and user-friendly interface where customers can browse products, purchase items, and view their order history.

The system includes separate dashboards for Users and Admins, ensuring structured access control and secure authentication using Spring Security.

Features :

User Registration & Login: Secure authentication system using Spring Security.

Role-Based Access Control: Separate roles for ADMIN and USER.

User Dashboard: Users can view products and check order history.

Admin Dashboard: Admin can manage products and orders.

Product Management: Add, update, delete organic products.

Order History: Users can view previously purchased products.

Secure Password Encryption

Email Configuration Support

Thymeleaf Templates: Dynamic HTML rendering.

Database Integration: Integrated with MySQL.

Technologies Used :

Spring Boot: Backend framework for building Java-based web applications.

Spring Security: Authentication and authorization.

Thymeleaf: Server-side template engine.

Hibernate / JPA: ORM framework.

MySQL: Relational database management system.

Maven: Build tool.

IDE/Tool: Spring Tool Suite 4 (Eclipse) / IntelliJ IDEA.

Installation :

Clone the repository :

git clone https://github.com/your-username/organic-business-web-application.git


Import the project inside STS/Eclipse :

Open STS/Eclipse

File → Import

Maven → Existing Maven Project

Browse → Select Project Folder → Finish

Make sure you are inside the project directory.

Configure the database connection in application.properties (check the Database section below).

Run the project (by running the main method in OrganicBusinessApplication.java)
OR
Right click on project → Run As → Spring Boot App.

Open the following URL in your browser:

http://localhost:2330


Tables will be created automatically in the database.

Database :

MySQL is used as the database for this project.

Create a database in MySQL:

CREATE DATABASE organic_db;


Configure the following properties in application.properties:

spring.datasource.url=jdbc:mysql://localhost:3306/organic_db
spring.datasource.username=[Your MySQL Username]
spring.datasource.password=[Your MySQL Password]
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.hibernate.ddl-auto=update
server.port=8080

Email Configuration (If Used)

If your project uses email functionality, update:

spring.mail.username=[Your Email ID]
spring.mail.password=[Your Email App Password]


⚠ Important:
Only change:

MySQL username

MySQL password

Email ID

Email App Password

WorkFlow :

User Flow :

Register → Login → Browse Products → Add to Cart → Place Order → View Order History


Admin Flow :

Login → Manage Products → Manage Orders → Manage Users

Preview :
Home Page

Login Page

Admin Dashboard

User Dashboard

Order History

Author :

Sandip Singh
Full Stack Java Developer