# HostelHub – Hostel Management System (Frontend)

React frontend for a college hostel administration product. Student, room and hostel-block records are loaded from the Spring Boot + Spring Data JPA backend.

Authentication and the fees, complaints, applications, notifications and reporting modules are not yet implemented by the backend. Those pages report that they are unavailable and do not display sample data.

## Stack

- React + JavaScript (JSX)
- Vite
- Tailwind CSS
- React Router DOM
- Axios
- Lucide React
- Recharts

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
```

The frontend does not contain a mock-data mode. Requests to supported endpoints use the configured API base URL; API errors are shown rather than replaced with local data.

## Project structure

```
src/
  components/     layout, common UI, tables, charts, forms
  pages/          auth, admin, warden, student screens
  services/       Axios services for implemented backend endpoints
  context/        Authentication state and API-loaded records
  data/           Empty in-memory application state
  routes/         role-based routing
```

## Backend coverage

- Students, rooms and hostel blocks use the implemented Spring Boot APIs.
- Student-to-room assignment uses the current room-assignment endpoint; no allocation history is maintained.
- Fees, complaints, applications, allocation history, notifications and dashboard trends require backend APIs.
- Authentication is not implemented. The login form remains visible but does not create a session or call an assumed authentication route.

## Scripts

- `npm run dev` – start Vite
- `npm run build` – production bundle
- `npm run preview` – preview the build
