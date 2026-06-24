import request from '../utils/request'

export function getTopNews() {
  return request.get('/news/top')
}

export function searchNews(keyword) {
  return request.get('/news/search', { params: { keyword } })
}
