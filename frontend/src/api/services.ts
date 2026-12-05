import { api } from './client'
import type {
  AuthResponse, Category, Item, ItemFilters, ItemPayload, RegisterPayload,
  Rental, RentalPreview, Review, User
} from '../types'

export const authApi = {
  login: (email: string, password: string) =>
    api.post<AuthResponse>('/auth/login', { email, password }).then((r) => r.data),
  register: (payload: RegisterPayload) =>
    api.post<AuthResponse>('/auth/register', payload).then((r) => r.data)
}

export const userApi = {
  me: () => api.get<User>('/users/me').then((r) => r.data),
  updateMe: (payload: { fullName: string; phone?: string; address?: string }) =>
    api.put<User>('/users/me', payload).then((r) => r.data),
  byId: (id: number) => api.get<User>(`/users/${id}`).then((r) => r.data)
}

export const categoryApi = {
  list: () => api.get<Category[]>('/categories').then((r) => r.data)
}

export const itemApi = {
  search: (filters: ItemFilters = {}) =>
    api
      .get<Item[]>('/items', {
        params: {
          query: filters.query || undefined,
          location: filters.location || undefined,
          categoryId: filters.categoryId || undefined,
          minPrice: filters.minPrice,
          maxPrice: filters.maxPrice,
          onlyAvailable: filters.onlyAvailable || undefined
        }
      })
      .then((r) => r.data),
  get: (id: number) => api.get<Item>(`/items/${id}`).then((r) => r.data),
  mine: () => api.get<Item[]>('/items/mine').then((r) => r.data),
  create: (payload: ItemPayload) => api.post<Item>('/items', payload).then((r) => r.data),
  update: (id: number, payload: ItemPayload) => api.put<Item>(`/items/${id}`, payload).then((r) => r.data),
  remove: (id: number) => api.delete(`/items/${id}`).then(() => undefined)
}

export const rentalApi = {
  preview: (itemId: number, startDate: string, endDate: string) =>
    api.get<RentalPreview>('/rentals/preview', { params: { itemId, startDate, endDate } }).then((r) => r.data),
  booked: (itemId: number) =>
    api.get<[string, string][]>(`/rentals/item/${itemId}/booked`).then((r) => r.data),
  create: (itemId: number, startDate: string, endDate: string) =>
    api.post<Rental>('/rentals', { itemId, startDate, endDate }).then((r) => r.data),
  mine: () => api.get<Rental[]>('/rentals/mine').then((r) => r.data),
  ownerRequests: () => api.get<Rental[]>('/rentals/owner-requests').then((r) => r.data),
  accept: (id: number) => api.put<Rental>(`/rentals/${id}/accept`).then((r) => r.data),
  reject: (id: number) => api.put<Rental>(`/rentals/${id}/reject`).then((r) => r.data),
  cancel: (id: number) => api.put<Rental>(`/rentals/${id}/cancel`).then((r) => r.data),
  complete: (id: number, actualReturnDate: string) =>
    api.put<Rental>(`/rentals/${id}/return`, { actualReturnDate }).then((r) => r.data)
}

export const reviewApi = {
  byItem: (itemId: number) => api.get<Review[]>(`/reviews/item/${itemId}`).then((r) => r.data),
  byUser: (userId: number) => api.get<Review[]>(`/reviews/user/${userId}`).then((r) => r.data),
  create: (rentalId: number, rating: number, comment: string) =>
    api.post<Review>('/reviews', { rentalId, rating, comment: comment || undefined }).then((r) => r.data)
}
