
# 🍲 Full-Stack Recipe & Cookbook Web Application

## 🎬 Watch the Demo

[👉 Click here to watch the full walkthrough on YouTube](https://www.youtube.com/watch?v=31pUpX9-RZA&ab_channel=zohaarhal)
---

## 📌 Project Overview

This is a **complete web platform** that combines a recipe-sharing site and an e-commerce system for cookbooks. The system supports role-based access for **admins** and **regular users**, dynamic validations, and modern UI behavior using Single Page Application (SPA) principles with plain JavaScript.

The system was built using:
- Spring Boot 3.5
- Spring Security
- Thymeleaf
- Bootstrap 5
- MySQL (XAMPP + phpMyAdmin)
- Vanilla JavaScript (DOM manipulation)

---

## 🔑 Login Credentials

### 🛠 Admin Users
- `זוהרמנהל`
- `מנהלים`

**Password:** `010101`

> On first application run, if no admin exists, the system will prompt to create one manually.

### 👤 Regular Users

| Username (in Hebrew) | Password |
|----------------------|----------|
| שמעון               | 010101   |
| איציק               | 010101   |
| נהוראי              | 010101   |
| דיאנה               | 010101   |

---

## 🧠 Feature Set

### 👩‍🍳 Admin Capabilities

- Full recipe management (create, edit, delete)
- Ingredient & category management
- Comment moderation:
  - Approve / reject
  - Soft delete / hard delete
  - Admin reply
  - Mark as favorite
- Bookstore management:
  - Add, edit, delete books
  - Manage stock quantity
- Order management:
  - View all purchases
  - Change status (Processing, Completed, Canceled)

### 🧑‍💻 User Capabilities

- Browse all public recipes
- View detailed recipe pages
- Submit ratings (1–5 stars)
- Write comments (awaiting admin approval)
- Favorite recipes
- Purchase cookbooks
- View personal order history

---

## 🗺️ User Flow

### Regular User
1. Login (e.g., איציק / 010101)
2. Browse recipes
3. Rate or comment on a recipe
4. Add favorite recipes
5. View and buy cookbooks
6. Track past orders

### Admin User
1. Login as זוהרמנהל
2. Access admin dashboard
3. Moderate comments, add/edit/delete recipes & books
4. Manage user orders

---

## 🌍 Technologies Used

### Backend
- Spring Boot (REST + MVC)
- Spring Security (role-based login)
- Hibernate + JPA
- MySQL (via XAMPP)

### Frontend
- Thymeleaf templates
- Bootstrap 5 for design and responsive layout
- Vanilla JavaScript (no frameworks)
- DOM rendering via `document.createElement`

---

## 🔐 Security Features

- Password encryption using Spring `PasswordEncoder`
- CSRF protection enabled by Spring
- Role-based restrictions:
  - `/admin/**` – ADMIN only
  - `/user/**` – USER only
- Login form with session management

---

## ✅ Validation Strategy

| Layer        | Implementation                                                                 |
|--------------|----------------------------------------------------------------------------------|
| Client-side  | HTML5 + Bootstrap + JavaScript (real-time error feedback, required fields)     |
| Server-side  | Spring annotations like `@NotNull`, `@Email`, `@Size`, plus manual checks       |

Forms use `novalidate` with custom JavaScript for live validation feedback.

---

## 🔄 SPA-like Behavior

### Admin Recipe Panel
- Add/edit/delete recipes without refreshing the page
- Ingredients added dynamically in-place

### User Recipe Page
- Submit ratings and comments with live updates
- Mark recipes as favorites instantly

---

## 📁 Project Structure

```
src/main/java/hac/project/
├── controllers/       # Spring MVC controllers (user & admin)
├── model/             # Entity classes
├── dto/               # Admin replies & rating payloads
├── service/           # Core business logic
├── repo/              # Spring Data JPA Repositories
├── config/            # Spring Security configuration
└── Application.java   # Main Spring Boot launcher

src/main/resources/
├── templates/         # Thymeleaf HTML pages
├── static/            # JS, CSS, images
└── application.properties
```

---

## 🧾 Data Model Overview

- **UserInfo**: username, password, email, role, favorites
- **Recipe**: name, description, image, category
- **Ingredient**: name, unit, category
- **RecipeIngredient**: many-to-many between recipes and ingredients (with quantity)
- **Comment**: description, status, admin reply, isFavorite
- **RecipeRating**: user, recipe, score (1–5)
- **Book**: title, author, price, quantity
- **Purchase**: user, list of books, total, status
- **PurchasedBook**: book + quantity in order

---

## ⚙️ Getting Started

### 🔧 Requirements
- Java 17+
- Maven
- XAMPP (MySQL + phpMyAdmin)
- IntelliJ IDEA or compatible IDE

### 🚀 Setup

1. Start Apache + MySQL in XAMPP
2. Go to `phpMyAdmin` and create a DB called `ex4`
3. (Optional) Import `ex4.sql` to pre-fill the database
4. Set your `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ex4?serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.jpa.generate-ddl=true
spring.jpa.show-sql=true
logging.level.org.springframework.security=DEBUG
```

> You can adjust host and port as needed

5. Run `ProjectApplication.java`
6. Open browser and go to your local server address

---

## 🧪 Admin Setup (on first run)
If no admin exists, you'll be prompted:
```
Enter admin username: מנהלים
Enter password: 010101
```
This creates an initial admin account.

---

## 📦 Sample Data (SQL)

The file `ex4.sql` includes sample data:
- Admin and users
- Recipes and ingredients
- Books
- Comments & ratings
- Purchases

### 📥 Import Instructions

1. Open phpMyAdmin
2. Select `ex4` database
3. Click **Import**
4. Choose `ex4.sql`
5. Click **Go**

This loads the platform with real demo content.

---

## ✉️ Contact

- **Zohar Heller** — [zoharhl@edu.jmc.ac.il](mailto:zoharhl@edu.jmc.ac.il)
- **Diana Korsunsky** — [dianakor@edu.jmc.ac.il](mailto:dianakor@edu.jmc.ac.il)

---

## 📜 License

This project was developed for academic and demonstration purposes only.
Feel free to use or adapt with proper credit.
