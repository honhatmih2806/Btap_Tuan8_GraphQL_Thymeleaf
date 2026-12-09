# Bai tap Tuan 8 - Spring Boot 3 GraphQL, Thymeleaf & AJAX

Project thuc hien yeu cau muc 5:
- GraphQL API (`spring-boot-starter-graphql`) voi `schema.graphqls`
- Render len Thymeleaf + AJAX (`/graphql`):
  1. Hien thi tat ca Product co gia tu thap den cao tren trang Home (`productsSortedByPriceAsc`)
  2. Lay tat ca Product cua 01 Category tren trang Home (`productsByCategory`)
  3. CRUD, tim kiem co phan trang tren bang Category (`/admin/categories`) va Product (`/admin/products`)

## Chay ung dung
```bash
mvn spring-boot:run
```

- Trang chu (Home): `http://localhost:8082/`
- Quan ly Category (CRUD + Phan trang): `http://localhost:8082/admin/categories`
- Quan ly Product (CRUD + Phan trang): `http://localhost:8082/admin/products`
- GraphiQL UI: `http://localhost:8082/graphiql`
- H2 Console: `http://localhost:8082/h2-console`
