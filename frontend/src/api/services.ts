import apiClient from "./client";
import type {
  ApiResponse,
  AuthResponse,
  Book,
  BorrowRecord,
  DashboardResponse,
  DigitalAccessLog,
  DigitalResource,
  Membership,
  MembershipPlan,
  Reservation,
  Transaction,
  UserProfile,
} from "../types/api";

export const authApi = {
  register: (payload: {
    fullName: string;
    email: string;
    password: string;
    phone?: string;
    memberType: "STUDENT" | "PROFESSIONAL";
    interestIds?: number[];
  }) =>
    apiClient.post<ApiResponse<AuthResponse>>("/api/auth/register", payload),

  login: (payload: { email: string; password: string }) =>
    apiClient.post<ApiResponse<AuthResponse>>("/api/auth/login", payload),

  me: () => apiClient.get<ApiResponse<UserProfile>>("/api/auth/me"),
};

export const dashboardApi = {
  get: () => apiClient.get<ApiResponse<DashboardResponse>>("/api/dashboard"),
};

export const membershipApi = {
  plans: () =>
    apiClient.get<ApiResponse<MembershipPlan[]>>("/api/memberships/plans"),
  subscribe: (planId: number) =>
    apiClient.post<ApiResponse<Membership>>("/api/memberships/subscribe", {
      planId,
    }),
  renew: (planId: number) =>
    apiClient.post<ApiResponse<Membership>>("/api/memberships/renew", {
      planId,
    }),
  me: () => apiClient.get<ApiResponse<Membership>>("/api/memberships/me"),
};

export const bookApi = {
  list: () => apiClient.get<ApiResponse<Book[]>>("/api/books"),
  borrow: (bookId: number) =>
    apiClient.post<ApiResponse<BorrowRecord>>(`/api/books/borrow/${bookId}`),
  returnBook: (borrowRecordId: number) =>
    apiClient.post<ApiResponse<BorrowRecord>>(
      `/api/books/return/${borrowRecordId}`,
    ),
  reserve: (bookId: number) =>
    apiClient.post<ApiResponse<Reservation>>(`/api/books/reserve/${bookId}`),
  myBorrowed: () =>
    apiClient.get<ApiResponse<BorrowRecord[]>>("/api/books/my/borrowed"),
  myReservations: () =>
    apiClient.get<ApiResponse<Reservation[]>>("/api/books/my/reservations"),
};

export const resourceApi = {
  list: () => apiClient.get<ApiResponse<DigitalResource[]>>("/api/resources"),
  logAccess: (id: number, sessionDurationSec: number, deviceType: string) =>
    apiClient.post<ApiResponse<DigitalAccessLog>>(
      `/api/resources/${id}/access-log`,
      {
        sessionDurationSec,
        deviceType,
      },
    ),
  myHistory: () =>
    apiClient.get<ApiResponse<DigitalAccessLog[]>>(
      "/api/resources/my/access-history",
    ),
};

export const transactionApi = {
  pay: (payload: {
    transactionType:
      | "SUBSCRIPTION_FEE"
      | "LATE_FINE"
      | "PRINTING_CHARGE"
      | "RENEWAL";
    amount: number;
    description?: string;
  }) =>
    apiClient.post<ApiResponse<Transaction>>("/api/transactions/pay", payload),
  my: () => apiClient.get<ApiResponse<Transaction[]>>("/api/transactions/my"),
};
