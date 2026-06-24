import request from '../utils/request'

export function login(data) {
  return request.post('/auth/login', data)
}

export function register(data) {
  return request.post('/auth/register', data)
}

export function getMentors() {
  return request.get('/auth/mentors')
}

export function getAllInterns() {
  return request.get('/auth/interns')
}

export function getInternsByMentor(mentorId) {
  return request.get(`/auth/interns/mentor/${mentorId}`)
}

export function getCurrentUser() {
  return request.get('/users/me')
}
