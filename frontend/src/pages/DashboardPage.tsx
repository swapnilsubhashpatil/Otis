import { useEffect, useState } from "react";
import { dashboardApi } from "../api/services";
import type { DashboardResponse } from "../types/api";

export default function DashboardPage() {
  const [data, setData] = useState<DashboardResponse | null>(null);

  useEffect(() => {
    const load = async () => {
      const res = await dashboardApi.get();
      setData(res.data.data);
    };
    void load();
  }, []);

  if (!data) return <div>Loading dashboard...</div>;

  return (
    <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
      <div className="rounded-xl border border-slate-200 bg-white p-4">
        <p className="text-sm text-slate-500">Membership</p>
        <h3 className="text-lg font-semibold">{data.membershipPlan}</h3>
        <p className="text-sm text-slate-600">
          Expiry: {data.membershipExpiry}
        </p>
      </div>
      <div className="rounded-xl border border-slate-200 bg-white p-4">
        <p className="text-sm text-slate-500">Active Borrows</p>
        <h3 className="text-2xl font-semibold">{data.activeBorrowCount}</h3>
      </div>
      <div className="rounded-xl border border-slate-200 bg-white p-4">
        <p className="text-sm text-slate-500">Active Reservations</p>
        <h3 className="text-2xl font-semibold">
          {data.activeReservationCount}
        </h3>
      </div>
      <div className="rounded-xl border border-slate-200 bg-white p-4 sm:col-span-2 lg:col-span-3">
        <p className="text-sm text-slate-500">Pending Fine Amount</p>
        <h3 className="text-2xl font-semibold">INR {data.pendingFineAmount}</h3>
      </div>
    </div>
  );
}
