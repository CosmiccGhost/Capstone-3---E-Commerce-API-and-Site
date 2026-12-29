# NOKROWN'S UNDERGROUND

An experimental underground music network built as a full-stack Capstone 3 e-commerce project. NOKROWN combines hacker interfaces, Japanese street culture, Y2K graphics, chrome/glitch typography, and a complete persistent shopping experience.

## Features

- Immersive homepage with an interactive network canvas, chrome/glitch typography, album collage, and hidden interactions
- Explore route, featured transmissions, new arrivals, categories, and reduced-motion fallbacks
- Live product catalog with cover art, stock, prices, and product details
- Artist, album, description, and genre search
- Category and genre filters plus price, name, featured, and newest sorting
- Registration, login, logout, JWT authentication, and protected account routes
- Persistent user-specific shopping cart
- Add, increase, decrease, remove one item, or clear the entire cart
- Customer shipping profile viewing and editing
- Checkout review with saved shipping information
- Transactional order creation, order line items, confirmation, and automatic cart clearing
- Responsive desktop, tablet, and mobile layouts
- Loading, empty, error, expired-session, and missing-image states
- Reduced-motion accessibility support and semantic, keyboard-accessible controls

## Technology

**Backend:** Java 17, Spring Boot, Spring Security, Spring Data JPA, JWT, Maven, MySQL  
**Frontend:** Semantic HTML, modern CSS, vanilla JavaScript, Fetch API  
**Frontend runtime:** Node.js only; no packages or build step required  
**Testing:** JUnit, Mockito, H2, live browser/API integration tests

## Project layout

```text
capstone-api-starter/                         Spring Boot API (this directory)
capstone-web-applications/
  capstone-client-recordshop/                 NOKROWN frontend
```

The frontend is a hash-routed single-page application. API calls are centralized in `js/api.js`; catalog, account, cart, profile, and checkout rendering lives in `js/application.js`. Experimental canvas and pointer interactions are isolated in `js/underground.js`. The backend remains the source of truth for products, carts, profiles, and orders.

## Database setup

Requirements: MySQL running locally and a MySQL account permitted to create the `recordshop` database.

For **first-time setup only**, run:

```powershell
mysql -u root -p < database/create_database_recordshop.sql
```

The script creates the schema and sample catalog. **It drops and recreates `recordshop`; do not run it again against data you want to keep.**

## Backend startup

Set the required environment variables, replacing the placeholder values with your local credentials:

```powershell
$env:DB_NAME = "recordshop"
$env:DB_USERNAME = "your_mysql_username"
$env:DB_PASSWORD = "your_mysql_password"
$env:JWT_SECRET = "a_long_random_base64_secret"
.\mvnw.cmd spring-boot:run
```

API: <http://localhost:8080>  
Swagger: <http://localhost:8080/swagger-ui.html>

The IntelliJ run configuration may store these values instead. Never commit real credentials or JWT secrets.

## Frontend startup

From this backend directory:

```powershell
cd ..\capstone-web-applications\capstone-client-recordshop
npm start
```

Storefront: <http://localhost:3000>

There is no `npm install` step. `npm start` uses Node's built-in HTTP server. To use another port, set `$env:PORT = "3001"` first. The API base URL is centralized in `js/config.js` and defaults to `http://localhost:8080`.

## Authentication

- `POST /register` creates a customer account.
- `POST /login` returns a JWT and public user details.
- Protected requests use `Authorization: Bearer <token>`.
- The browser stores only the token and public session identity, never the password.
- Expired or invalid sessions are cleared and returned to login.

## API documentation

The OpenAPI contract is in [`openapi.yaml`](openapi.yaml). Main endpoints:

```http
GET    /products
GET    /products/{id}
GET    /categories
GET    /categories/{categoryId}/products
POST   /register
POST   /login
GET    /cart
POST   /cart/products/{productId}
PUT    /cart/products/{productId}
DELETE /cart/products/{productId}
DELETE /cart
GET    /profile
PUT    /profile
POST   /orders
```

Product search and sorting are performed on the live catalog retrieved from `GET /products`; the backend's category, price, and subcategory filters remain unchanged. Checkout sends no request body. The backend reads the authenticated customer's saved shipping profile.

## Tests and checks

Backend unit/repository tests:

```powershell
.\mvnw.cmd test
```

Frontend JavaScript syntax checks:

```powershell
cd ..\capstone-web-applications\capstone-client-recordshop
npm run check
```

Final demonstration path:

1. Open the homepage, interact with the network, and browse featured releases/new arrivals.
2. Search for an artist and filter by format or genre.
3. Open a product and add it to the cart.
4. Register or sign in when prompted.
5. Change quantities, remove an item, and verify totals.
6. Open the account page and save shipping information.
7. Review the cart and shipping address at checkout.
8. Place the order and verify confirmation plus an empty cart.

## Screenshots

![NOKROWN'S UNDERGROUND homepage](docs/screenshots/homepage.png)

![Product details](docs/screenshots/product-details.png)

![Mobile homepage](docs/screenshots/mobile-homepage.png)
