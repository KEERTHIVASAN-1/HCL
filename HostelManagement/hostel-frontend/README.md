# HostelHub – Hostel Management System (Frontend)

React frontend for a college hostel administration product. Built for demonstration and later integration with a Java Spring Boot + Spring Security + JWT + Spring Data JPA + MySQL backend.

This project is **frontend only**. Login is a clearly labelled demo preview. It is not real authentication.

## Stack

- React + JavaScript (JSX)
- Vite
- Tailwind CSS
- React Router DOM
- Axios
- Lucide React
- Recharts

## Demo accounts

| Role | Email | Password |
| --- | --- | --- |
| Admin | `admin@hostelhub.edu` | `demo123` |
| Warden | `warden@hostelhub.edu` | `demo123` |
| Student | `student@hostelhub.edu` | `demo123` |

Student demo user maps to resident **Ananya Sharma (STU001)**.

## Setup

```bash
cd HostelManagement/hostel-frontend
npm install
npm run dev
```

Open [http://localhost:5173](http://localhost:5173).

Production build:

```bash
npm run build
npm run preview
```

## Environment

`.env`

```
VITE_API_BASE_URL=http://localhost:8080/api
VITE_USE_MOCK=true
```

- Keep `VITE_USE_MOCK=true` for this demo.
- After Spring Boot endpoints exist, set `VITE_USE_MOCK=false`. Service files already contain the intended REST paths.

## Project structure

```
src/
  components/     layout, common UI, tables, charts, forms
  pages/          auth, admin, warden, student screens
  services/       Axios + mock-aware API layer
  context/        Auth and live mock store
  data/           sample hostel records
  routes/         role-based routing
```

## What is mock vs future backend

- Search, filters, pagination, forms, status changes and allocations update an in-memory store.
- `src/services/*.js` switch to Axios when mock mode is off.
- Room capacity checks shown in the UI will be enforced transactionally in Spring Boot.

## Scripts

- `npm run dev` – start Vite
- `npm run build` – production bundle
- `npm run preview` – preview the build
