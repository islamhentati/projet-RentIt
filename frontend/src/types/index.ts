export type Role = 'USER' | 'ADMIN'
export type ItemStatus = 'AVAILABLE' | 'UNAVAILABLE' | 'MAINTENANCE'
export type RentalStatus = 'PENDING' | 'ACCEPTED' | 'REJECTED' | 'ACTIVE' | 'COMPLETED' | 'CANCELLED'
export type DepositStatus = 'PENDING' | 'HELD' | 'RELEASED' | 'RETAINED'

export interface User {
  id: number
  fullName: string
  email: string
  phone?: string | null
  address?: string | null
  role: Role
  averageRating?: number | null
}

export interface AuthResponse {
  token: string
  user: User
}

export interface RegisterPayload {
  fullName: string
  email: string
  password: string
  phone?: string
  address?: string
}

export interface Category {
  id: number
  name: string
  description?: string | null
  icon?: string | null
}

export interface Item {
  id: number
  title: string
  description: string
  dailyPrice: number
  depositAmount: number
  location: string
  imageUrl: string
  status: ItemStatus
  ownerId: number
  ownerName: string
  categoryId: number
  categoryName: string
  averageRating?: number | null
  reviewCount?: number | null
}

export interface ItemPayload {
  title: string
  description: string
  dailyPrice: number
  depositAmount: number
  location: string
  imageUrl: string
  categoryId: number
  status?: ItemStatus
}

export interface ItemFilters {
  query?: string
  location?: string
  categoryId?: number
  minPrice?: number
  maxPrice?: number
  onlyAvailable?: boolean
}

export interface SoapSummary {
  availabilityMessage?: string | null
  validationMessage?: string | null
  pricingBreakdown?: string | null
  depositRule?: string | null
  lateReturnMessage?: string | null
}

export interface Rental {
  id: number
  itemId: number
  itemTitle: string
  itemImageUrl: string
  ownerId: number
  ownerName: string
  renterId: number
  renterName: string
  startDate: string
  endDate: string
  actualReturnDate?: string | null
  totalPrice: number
  depositAmount: number
  depositStatus: DepositStatus
  latePenalty: number
  status: RentalStatus
  reviewed: boolean
  soapSummary?: SoapSummary | null
}

export interface RentalPreview {
  available: boolean
  availabilityMessage: string
  conflictingPeriods: string[]
  valid: boolean
  validationMessage: string
  days: number
  dailyPrice: number
  subtotal: number
  serviceFee: number
  totalPrice: number
  pricingBreakdown: string
  depositAmount: number
  depositStatus: string
  depositRule: string
}

export interface Review {
  id: number
  rentalId: number
  reviewerId: number
  reviewerName: string
  reviewedUserId: number
  itemId: number
  itemTitle: string
  rating: number
  comment?: string | null
  createdAt: string
}
