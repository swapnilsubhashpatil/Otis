import { Link, NavLink, Outlet } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

const links = [
  { to: "/", label: "Dashboard" },
  { to: "/books", label: "Books" },
  { to: "/resources", label: "Resources" },
  { to: "/transactions", label: "Transactions" },
  { to: "/membership", label: "Membership" },
];

export default function AppLayout() {
  const { user, logout } = useAuth();

  return (
    <div className="min-h-screen bg-slate-100 text-slate-900">
      <header className="border-b border-slate-200 bg-white">
        <div className="mx-auto flex max-w-6xl items-center justify-between px-4 py-3">
          <Link to="/" className="text-xl font-semibold">
            Library Hub
          </Link>
          <div className="text-sm text-slate-600">{user?.fullName}</div>
        </div>
      </header>

      <div className="mx-auto grid max-w-6xl gap-6 px-4 py-6 md:grid-cols-[220px_1fr]">
        <nav className="rounded-xl border border-slate-200 bg-white p-3">
          <ul className="space-y-1">
            {links.map((link) => (
              <li key={link.to}>
                <NavLink
                  to={link.to}
                  className={({ isActive }) =>
                    `block rounded-lg px-3 py-2 text-sm ${isActive ? "bg-teal-600 text-white" : "hover:bg-slate-100"}`
                  }
                >
                  {link.label}
                </NavLink>
              </li>
            ))}
          </ul>
          <button
            onClick={logout}
            className="mt-4 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm hover:bg-slate-50"
          >
            Logout
          </button>
        </nav>

        <main>
          <Outlet />
        </main>
      </div>
    </div>
  );
}
