# 🎆 Sivam Crackers — Retail Management System

Full-stack business management app for a cracker retail shop (Sivakasi, TN).
- **Frontend:** HTML + CSS + Vanilla JS → Netlify
- **Backend:** Java Spring Boot → localhost:8080
- **Database:** MySQL

---

## Features

| Page | Features |
|---|---|
| Dashboard | Revenue, invoices, GST collected, low-stock alerts |
| New Invoice | Customer autocomplete, product dropdown, GST calc, preview, WhatsApp send |
| Invoice List | Filter Pending/Paid/Overdue, mark paid, delete |
| Customers | Add/edit/delete, GSTIN, WhatsApp click-to-chat |
| Inventory | Products, stock bars, low-stock detection |
| WhatsApp Blast | Bulk message with {name} template |
| Admin Panel | Brand color, business profile, backend test |

---

## Setup

### 1. MySQL
```sql
CREATE DATABASE sivam_crackers;
```

### 2. Backend
```bash
cd backend
mvn spring-boot:run
# Runs at http://localhost:8080
# Auto-creates tables + seeds demo data
```
Edit `src/main/resources/application.properties` to change DB credentials.

### 3. Run Tests
```bash
cd backend
mvn test    # Uses H2 in-memory DB, 10 unit tests
```

### 4. Frontend (local)
```bash
cd frontend
npx serve .    # or python -m http.server 3000
```

### 5. Deploy to Netlify
```bash
# Push frontend/ folder to GitHub
# Connect on netlify.com → publish directory: frontend
# No build command needed
```

> Update `BASE_URL` in `frontend/js/api.js` to your production backend URL before deploying.

### 6. GitHub
```bash
git init && git add . && git commit -m "Sivam Crackers v1"
git remote add origin https://github.com/YOUR_USERNAME/sivam-crackers.git
git push -u origin main
```

---

## Project Structure
```
sivam-crackers/
├── frontend/
│   ├── index.html              # Dashboard
│   ├── css/style.css           # Design system
│   ├── js/api.js               # API client
│   ├── js/app.js               # Sidebar, helpers
│   ├── pages/                  # All 6 pages
│   └── netlify.toml
└── backend/
    ├── pom.xml
    └── src/main/java/com/sivam/crackers/
        ├── model/              # 5 JPA entities
        ├── repository/         # 4 Spring Data repos
        ├── service/            # Business logic + GST calc
        ├── controller/         # REST API endpoints
        └── config/             # CORS + DataSeeder
```

## GST Logic
| Supply | Tax | Rate |
|---|---|---|
| Intrastate | CGST + SGST | 14% + 14% |
| Interstate | IGST | 28% |
| B2C | None | 0% |

HSN: 3604 | *Sivam Crackers, Sivakasi, TN*
