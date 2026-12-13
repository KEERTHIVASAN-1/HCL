# HostelHub – Hostel Management System (Frontend)

React frontend for a college hostel administration product. Student, room, hostel-block, authentication, fee, application, complaint, notification and current occupancy data are loaded from the Spring Boot + Spring Data JPA backend.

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

The frontend does not contain a mock-data mode. Requests use the configured API base URL; API errors are shown rather than replaced with local data. The default API URL is `http://localhost:8080/api`.

The backend permits the Vite development origin `http://localhost:5173`. Configure `VITE_API_BASE_URL` when using a different backend URL.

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

- Students, rooms, hostel blocks, student-to-room assignment and room occupancy use the Spring Boot APIs.
- Authentication uses backend-managed accounts and bearer sessions. Administrators create Warden and student accounts; there are no demo credentials.
- Fee records and manually verified offline payments, accommodation applications, complaints, notifications, dashboards and current-state reports use backend APIs.
- Payment gateways, room-allocation history and historical dashboard trends are not implemented.

## Initial administrator

Before starting the backend for the first time, configure `HOSTELHUB_BOOTSTRAP_ADMIN_EMAIL` and `HOSTELHUB_BOOTSTRAP_ADMIN_PASSWORD` in the backend process environment. The password must be 12–72 characters. There are no default credentials; if both variables are omitted, startup does not create an administrator. The bootstrap account is created only when no administrator account exists. Once signed in, administrators can create managed accounts and reset passwords in Settings.

Never commit actual credentials or put them in frontend configuration.

## Scripts

- `npm run dev` – start Vite
- `npm run build` – production bundle
- `npm run preview` – preview the build
