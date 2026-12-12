export function required(value, label) {
  if (value === undefined || value === null || String(value).trim() === '') {
    return `${label} is required.`
  }
  return ''
}

export function isEmail(value) {
  if (!value) return 'Email is required.'
  const ok = /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value)
  return ok ? '' : 'Enter a valid email address.'
}

export function isPhone(value) {
  if (!value) return 'Phone number is required.'
  const ok = /^[6-9]\d{9}$/.test(String(value).replace(/\s/g, ''))
  return ok ? '' : 'Enter a valid 10-digit mobile number.'
}

export function minLength(value, length, label) {
  if (!value || String(value).length < length) {
    return `${label} must be at least ${length} characters.`
  }
  return ''
}

export function validateStudent(form) {
  return {
    studentNumber: required(form.studentNumber, 'Student number'),
    name: required(form.name, 'Name'),
    email: isEmail(form.email),
    phone: form.phone ? isPhone(form.phone) : '',
    department: required(form.department, 'Department'),
    yearOfStudy: required(form.yearOfStudy, 'Year of study'),
    gender: required(form.gender, 'Gender'),
  }
}

export function validateRoom(form) {
  return {
    roomNumber: required(form.roomNumber, 'Room number'),
    hostelBlockId: required(form.hostelBlockId, 'Hostel block'),
    floor: required(form.floor, 'Floor'),
    roomType: required(form.roomType, 'Room type'),
    capacity: required(form.capacity, 'Capacity'),
  }
}

export function validateComplaint(form) {
  return {
    category: required(form.category, 'Category'),
    description: minLength(form.description, 12, 'Description'),
    priority: required(form.priority, 'Priority'),
  }
}

export function hasErrors(errors) {
  return Object.values(errors).some(Boolean)
}
