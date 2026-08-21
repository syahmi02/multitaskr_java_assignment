# Multitaskr(School Programming Assignment)

A small Java web app for managing a personal to-do list and weekly planner
behind a login, with an admin panel for moderating contact-form comments.
Built with plain JSP + Servlets + MySQL — no frameworks beyond the JSTL
tag library and the MySQL JDBC driver.

## Features

- **Sign up / log in** with PBKDF2-hashed passwords (no plain text ever
  stored).
- **To-do list** (`todo.jsp`) and **weekly planner** (`planner.jsp`), both
  scoped per account and persisted server-side — a signed-in user sees the
  same list on any device, and two accounts never see each other's data.
- **Contact form** (`contact.jsp`) that anyone can submit, with a length
  cap on the message.
- **Admin panel** (`admin.jsp`) for reviewing submitted comments, gated by
  a separate admin role rather than a "special" username.
- CSRF protection on every state-changing request (synchronizer token
  pattern), output escaping on anything rendered back from user input, and
  a session cookie that's HttpOnly and marked Secure.

## Project layout

```
java_project/           deployable web root
  ├─ *.jsp                 pages (main, todo, planner, contact, admin, ...)
  ├─ css/, js/, images/     static assets
  └─ WEB-INF/
       ├─ web.xml           servlet container config (session, error pages)
       └─ lib/               MySQL connector + JSTL jars

src/formHandling/       servlets and support classes
  ├─ ValidateLogin.java, ValidateSignUp.java, ValidateAdmin.java
  │    handle the three login flows
  ├─ Tasks.java / Task.java     to-do list CRUD, backing todo.jsp
  ├─ Plans.java / Plan.java / PlannerDays.java
  │    weekly planner CRUD, backing planner.jsp
  ├─ AddComment.java, ShowComments.java, Comments.java
  │    contact form + admin comment moderation
  ├─ Auth.java              session helpers (isLoggedIn, isAdmin, ...)
  ├─ Csrf.java               CSRF token generation/validation
  ├─ Html.java                output escaping
  ├─ Passwords.java          PBKDF2 hashing
  ├─ Config.java              loads secrets from outside the web root
  ├─ Database.java            JDBC connection, using Config
  └─ Validation.java          shared input-validation helpers

schema.sql               database DDL (users, comments, tasks, plans)
db.properties.example    template for the external config file (see below)
```

## How data flows

Each servlet under `src/formHandling` follows the same pattern:
`PreparedStatement` via `Database.getConnection()`, a `Csrf.isValid()`
check on every POST, an `Auth.isLoggedIn()` (or `Auth.isAdmin()`) check
before touching a user's data, and `Html.escape()` / `<c:out>` on anything
user-supplied before it's rendered back. Tasks and plans are scoped to
`Auth.userId(session)`, so the browser-side JS in `js/todolist.js` and
`js/planner.js` just calls these servlets over fetch instead of using
`localStorage`.

## Database

Run `schema.sql` against a MySQL/MariaDB server:

```
mysql -u root -p < schema.sql
```

This creates the `login_info` database with four tables: `users`,
`comments`, `tasks`, and `plans` (the last two foreign-keyed to
`users.id`).

## Configuration (no secrets in source)

Credentials are never hardcoded. `Database.java` and `ValidateAdmin.java`
both read from a properties file kept **outside** the web root, by default
at:

```
~/.multitaskr/db.properties
```

(or wherever `-Dmultitaskr.dbConfig` points, if you'd rather put it
somewhere else). Copy the template and fill in real values:

```
cp db.properties.example ~/.multitaskr/db.properties
```

Required keys:

```properties
db.url=jdbc:mysql://localhost:3306/login_info?useUnicode=true&characterEncoding=UTF-8
db.user=multitaskr
db.password=your-real-password

# PBKDF2 hash produced by formHandling.Passwords.hash(plain) — not the
# plain text password. See db.properties.example for how to generate one.
admin.passwordHash=your-generated-hash
```

If this file is missing or a key is empty, the app fails at class load
time rather than silently falling back to a default.

## Servlets

| Path              | Purpose                                   |
|-------------------|--------------------------------------------|
| `/ValidateSignUp` | Creates a new account                     |
| `/ValidateLogin`  | Logs a user in                            |
| `/ValidateAdmin`  | Logs the administrator in                 |
| `/Tasks`          | List/add/toggle/delete to-do items        |
| `/Plans`          | List/add/toggle/delete weekly planner items |
| `/AddComment`     | Submits a contact-form message            |
| `/ShowComments`   | Admin-only: lists submitted comments      |

## Deploying

This is a standard Tomcat webapp — deploy `java_project/` as the web root
(e.g. package it as a WAR, or point Tomcat's `webapps/` at it directly).
The session cookie's `secure` flag assumes it's served over HTTPS in
production.

## Security notes

- Passwords are hashed with PBKDF2 (120,000 iterations); plain text is
  never stored.
- All state-changing requests are POST-only and CSRF-protected.
- The database account this app uses should be granted only
  SELECT/INSERT/UPDATE/DELETE on `login_info.users` and
  `login_info.comments` (and now `tasks`/`plans`) — not broader database
  privileges.
- `db.properties` (the real one, not the `.example`) should never be
  committed; it's already covered by `.gitignore`.
