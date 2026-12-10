export const ROLES = {
  ADMIN: 'ADMIN',
  WARDEN: 'WARDEN',
  STUDENT: 'STUDENT',
}

export const DEPARTMENTS = ['CSE', 'ECE', 'EEE', 'MECH', 'CIVIL', 'IT']
export const YEARS = [1, 2, 3, 4]
export const GENDERS = ['Female', 'Male']
export const ROOM_TYPES = ['Single', 'Double', 'Triple', 'Four-sharing']
export const BLOCKS = ['A', 'B', 'C', 'D']
export const ROOM_STATUSES = ['Available', 'Occupied', 'Maintenance']
export const ACCOUNT_STATUSES = ['Active', 'Inactive']

export const APPLICATION_STATUSES = ['Pending', 'Waitlisted', 'Approved', 'Rejected']
export const COMPLAINT_CATEGORIES = [
  'Maintenance',
  'Electrical',
  'Plumbing',
  'Cleaning',
  'Food',
  'Security',
  'Other',
]
export const COMPLAINT_STATUSES = ['Submitted', 'In Progress', 'Resolved', 'Rejected']
export const COMPLAINT_PRIORITIES = ['Low', 'Medium', 'High']
export const FEE_STATUSES = ['Paid', 'Pending', 'Overdue']

export const FEE_BY_ROOM_TYPE = {
  Single: 12000,
  Double: 8500,
  Triple: 6500,
  'Four-sharing': 5000,
}

export const DEMO_NOTICE =
  'Demo preview only. This is not real authentication. JWT login will be connected to Spring Boot later.'
