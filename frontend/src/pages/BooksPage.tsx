import { useEffect, useState } from "react";
import { bookApi } from "../api/services";
import type { Book, BorrowRecord, Reservation } from "../types/api";

export default function BooksPage() {
  const [books, setBooks] = useState<Book[]>([]);
  const [borrowed, setBorrowed] = useState<BorrowRecord[]>([]);
  const [reservations, setReservations] = useState<Reservation[]>([]);
  const [loading, setLoading] = useState(true);

  const load = async () => {
    setLoading(true);
    const [booksRes, borrowedRes, reservedRes] = await Promise.all([
      bookApi.list(),
      bookApi.myBorrowed(),
      bookApi.myReservations(),
    ]);
    setBooks(booksRes.data.data);
    setBorrowed(borrowedRes.data.data);
    setReservations(reservedRes.data.data);
    setLoading(false);
  };

  useEffect(() => {
    void load();
  }, []);

  const onBorrow = async (bookId: number) => {
    await bookApi.borrow(bookId);
    await load();
  };

  const onReserve = async (bookId: number) => {
    await bookApi.reserve(bookId);
    await load();
  };

  if (loading) return <div>Loading books...</div>;

  return (
    <div className="space-y-6">
      <section className="rounded-xl border border-slate-200 bg-white p-4">
        <h2 className="mb-3 text-lg font-semibold">Book Catalog</h2>
        <div className="space-y-2">
          {books.map((book) => (
            <div
              key={book.id}
              className="flex flex-wrap items-center justify-between gap-2 rounded-lg border border-slate-200 p-3"
            >
              <div>
                <p className="font-medium">{book.title}</p>
                <p className="text-sm text-slate-600">
                  {book.author} • {book.category}
                </p>
                <p className="text-xs text-slate-500">
                  Available: {book.availableCopies}
                </p>
              </div>
              <div className="flex gap-2">
                <button
                  className="rounded-md bg-teal-600 px-3 py-1 text-sm text-white disabled:opacity-60"
                  disabled={book.availableCopies <= 0}
                  onClick={() => void onBorrow(book.id)}
                >
                  Borrow
                </button>
                <button
                  className="rounded-md border border-slate-300 px-3 py-1 text-sm disabled:opacity-60"
                  disabled={book.availableCopies > 0}
                  onClick={() => void onReserve(book.id)}
                >
                  Reserve
                </button>
              </div>
            </div>
          ))}
        </div>
      </section>

      <section className="rounded-xl border border-slate-200 bg-white p-4">
        <h2 className="mb-3 text-lg font-semibold">My Borrowed Records</h2>
        <ul className="space-y-1 text-sm text-slate-700">
          {borrowed.map((item) => (
            <li key={item.id}>
              {item.bookTitle} • {item.status} • Due {item.dueDate}
            </li>
          ))}
          {!borrowed.length && <li>No borrowed records yet.</li>}
        </ul>
      </section>

      <section className="rounded-xl border border-slate-200 bg-white p-4">
        <h2 className="mb-3 text-lg font-semibold">My Reservations</h2>
        <ul className="space-y-1 text-sm text-slate-700">
          {reservations.map((item) => (
            <li key={item.id}>
              {item.bookTitle} • {item.status} • Expires {item.expiresAt}
            </li>
          ))}
          {!reservations.length && <li>No reservations yet.</li>}
        </ul>
      </section>
    </div>
  );
}
