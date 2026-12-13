# TodoList

[![Java](https://img.shields.io/badge/Java-21-blue?logo=java&logoColor=white)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.6-brightgreen?logo=spring&logoColor=white)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue?logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Bootstrap](https://img.shields.io/badge/Bootstrap-5.3-purple?logo=bootstrap&logoColor=white)](https://getbootstrap.com/)
[![Build](https://img.shields.io/badge/build-passing-brightgreen?logo=githubactions&logoColor=white)](https://github.com/roskonenov/Todo-List-With-Spring-and-Thymeleaf/actions)
[![Tests](https://img.shields.io/badge/tests-passing-brightgreen?logo=github&logoColor=white)](https://github.com/roskonenov/Todo-List-With-Spring-and-Thymeleaf/actions)

---

Welcome to **TodoList**, a modern, responsive **Todo List web application** built with **Spring Boot**, **Thymeleaf**, **PostgreSQL**, and **Bootstrap**. This project demonstrates full-stack development, clean code architecture, and professional testing practices.

**Features:**
- ✅ Create, view, toggle, and delete tasks
- ✅ Persist tasks in **PostgreSQL**
- ✅ Fully tested with **unit & integration tests**
- ✅ Responsive UI powered by **Bootstrap**

**Tech Stack:**
- **Backend:** Java 21, Spring Boot, Spring Data JPA, Hibernate
- **Frontend:** Thymeleaf, HTML, CSS, Bootstrap 5
- **Database:** PostgreSQL
- **Testing:** JUnit 5, Mockito
- **Build Tool:** Maven

**Run Locally:**
1. Clone the repository:
```
git clone https://github.com/roskonenov/Todo-List-With-Spring-and-Thymeleaf.git
cd Todo-List-With-Spring-and-Thymeleaf
```

2. Create a PostgreSQL database (e.g., `todo_app_db`) and configure connection environment variables (or `application.properties`):
```
   spring.datasource.url=jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5432}/${DB_NAME:defaultdb}?sslmode=${DB_SSL_MODE:prefer}
   spring.datasource.username=${DB_USERNAME}
   spring.datasource.password=${DB_PASSWORD}
   spring.jpa.hibernate.ddl-auto=update
```
3. Build and run the application:
```
mvn clean install
mvn spring-boot:run
```
4. Open your browser at: http://localhost:8080

Author: 
Rosen Nenov |
roskonenov@gmail.com