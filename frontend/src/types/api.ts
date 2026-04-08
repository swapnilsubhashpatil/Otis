export type ApiResponse<T> = {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
};

export type AuthResponse = {
  token: string;
  email: string;
  fullName: string;
};

export type DashboardResponse = {
  membershipPlan: string;
  membershipExpiry: string;
  activeBorrowCount: number;
  activeReservationCount: number;
  pendingFineAmount: number;
};

export type Book = {
  id: number;
  isbn: string;
  title: string;
  author: string;
  publisher: string;
  category: string;
  totalCopies: number;
  availableCopies: number;
};

export type BorrowRecord = {
  id: number;
  bookId: number;
  bookTitle: string;
  borrowedAt: string;
  dueDate: string;
  returnedAt: string | null;
  status: "BORROWED" | "RETURNED" | "OVERDUE";
};

export type Reservation = {
  id: number;
  bookId: number;
  bookTitle: string;
  reservedAt: string;
  expiresAt: string;
  status: "ACTIVE" | "FULFILLED" | "CANCELLED" | "EXPIRED";
};

export type DigitalResource = {
  id: number;
  title: string;
  resourceType: "EBOOK" | "PDF" | "JOURNAL" | "VIDEO";
  category: string;
  urlOrPath: string;
  premium: boolean;
};

export type DigitalAccessLog = {
  id: number;
  resourceId: number;
  resourceTitle: string;
  accessedAt: string;
  sessionDurationSec: number | null;
  deviceType: string | null;
};

export type Transaction = {
  id: number;
  transactionType:
    | "SUBSCRIPTION_FEE"
    | "LATE_FINE"
    | "PRINTING_CHARGE"
    | "RENEWAL";
  amount: number;
  currency: string;
  status: "PENDING" | "SUCCESS" | "FAILED";
  referenceCode: string;
  description: string;
  createdAt: string;
};

export type MembershipPlan = {
  id: number;
  name: string;
  durationDays: number;
  price: number;
  description: string;
};

export type Membership = {
  id: number;
  planName: string;
  planPrice: number;
  startDate: string;
  endDate: string;
  active: boolean;
};

export type UserProfile = {
  id: number;
  fullName: string;
  email: string;
  phone: string;
  memberType: "STUDENT" | "PROFESSIONAL";
  status: "ACTIVE" | "SUSPENDED" | "EXPIRED";
  roles: string[];
  interests: string[];
};
