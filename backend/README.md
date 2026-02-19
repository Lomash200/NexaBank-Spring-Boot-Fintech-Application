# 🏦 NexaBank — Spring Boot Fintech Application

A professional, full-featured banking application with Google OAuth2, JWT authentication, and a stunning dark-gold UI.

---

## ✨ Features

- 🔐 **Login & Signup** — Email/password + Google OAuth2
- 🏦 **Bank Accounts** — Savings & Checking, auto-created on signup
- 💸 **Money Transfers** — Instant transfers between accounts
- ⬇ **Deposits** — Add funds with quick-amount shortcuts
- 📋 **Transaction History** — Full history with balances
- 👤 **Profile Page** — Account details & security info
- 🌑 **Dark Gold UI** — Professional banking design with Thymeleaf templates

---

## 🚀 Quick Start

### Step 1 — Get Google OAuth2 Credentials (optional but recommended)

1. Go to **https://console.cloud.google.com**
2. Create project → **APIs & Services → OAuth consent screen** → External
3. **Credentials → OAuth Client ID → Web Application**
4. Add redirect URI: `http://localhost:8080/login/oauth2/code/google`
5. Copy **Client ID** and **Client Secret**

### Step 2 — Configure

Edit `src/main/resources/application.properties`:
```properties
spring.security.oauth2.client.registration.google.client-id=YOUR_CLIENT_ID
spring.security.oauth2.client.registration.google.client-secret=YOUR_CLIENT_SECRET
```

> **Skip Google OAuth?** Comment out those two lines and the app still works with email/password login.

### Step 3 — Run

```bash
./mvnw spring-boot:run
```

Open: **http://localhost:8080**

---

## 👤 Demo Accounts

| Email | Password | Role |
|-------|----------|------|
| demo@fintech.com | password123 | User |
| admin@fintech.com | admin123 | Admin |

---

## 🗂 Project Structure

```
src/main/java/com/fintech/
├── FintechBankApplication.java
├── config/
│   ├── SecurityConfig.java          ← Spring Security + JWT
│   └── DataSeeder.java              ← Demo data on startup
├── controller/
│   ├── AuthController.java          ← Login, signup pages
│   └── DashboardController.java     ← Dashboard, transfer, deposit
├── model/
│   ├── User.java
│   ├── BankAccount.java
│   └── Transaction.java
├── repository/
│   ├── UserRepository.java
│   ├── BankAccountRepository.java
│   └── TransactionRepository.java
├── security/
│   ├── JwtTokenProvider.java
│   ├── JwtAuthenticationFilter.java
│   └── OAuth2SuccessHandler.java
├── service/
│   ├── AuthService.java
│   ├── BankAccountService.java
│   ├── UserService.java
│   └── CustomUserDetailsService.java
└── dto/
    └── Dtos.java

src/main/resources/
├── application.properties
├── static/
│   └── css/
│       ├── main.css                 ← Dashboard styles
│       └── auth.css                 ← Login/signup styles
└── templates/
    ├── auth/login.html
    ├── auth/signup.html
    ├── dashboard/home.html
    ├── dashboard/profile.html
    ├── account/list.html
    ├── transaction/list.html
    ├── transaction/deposit.html
    ├── transfer/form.html
    └── fragments/sidebar.html
```

---

## 🌐 Pages & Routes

| URL | Description |
|-----|-------------|
| `/auth/login` | Login with email or Google |
| `/auth/signup` | Create account |
| `/dashboard` | Main overview |
| `/accounts` | All bank accounts |
| `/accounts/{id}/transactions` | Transaction history |
| `/transfer` | Send money |
| `/deposit` | Add funds |
| `/profile` | User profile |
| `/h2-console` | Database browser |

---

## 🔧 Tech Stack

| Layer | Technology |
|-------|-----------|
| Framework | Spring Boot 3.2 |
| Security | Spring Security 6 + JWT |
| OAuth2 | Google OAuth2 (Spring) |
| Database | H2 in-memory |
| ORM | Spring Data JPA |
| Templates | Thymeleaf |
| Fonts | Google Fonts (Sora + JetBrains Mono) |
| Java | 21 |

---

## 🛢 Switching to MySQL (Production)

```xml
<!-- pom.xml -->
<dependency>
  <groupId>com.mysql</groupId>
  <artifactId>mysql-connector-j</artifactId>
</dependency>
```

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/fintechdb
spring.datasource.username=root
spring.datasource.password=yourpass
spring.jpa.hibernate.ddl-auto=update
```
