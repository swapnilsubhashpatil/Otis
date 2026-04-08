import { useEffect, useState } from "react";
import { membershipApi } from "../api/services";
import type { Membership, MembershipPlan } from "../types/api";

export default function MembershipPage() {
  const [plans, setPlans] = useState<MembershipPlan[]>([]);
  const [current, setCurrent] = useState<Membership | null>(null);

  const load = async () => {
    const [plansRes, currentRes] = await Promise.allSettled([
      membershipApi.plans(),
      membershipApi.me(),
    ]);
    if (plansRes.status === "fulfilled") setPlans(plansRes.value.data.data);
    if (currentRes.status === "fulfilled")
      setCurrent(currentRes.value.data.data);
  };

  useEffect(() => {
    void load();
  }, []);

  const onSubscribe = async (planId: number) => {
    await membershipApi.subscribe(planId);
    await load();
  };

  return (
    <div className="space-y-6">
      <section className="rounded-xl border border-slate-200 bg-white p-4">
        <h2 className="mb-3 text-lg font-semibold">Current Membership</h2>
        {current ? (
          <p className="text-sm">
            {current.planName} • Active: {String(current.active)} • Ends:{" "}
            {current.endDate}
          </p>
        ) : (
          <p className="text-sm text-slate-600">No active membership</p>
        )}
      </section>

      <section className="rounded-xl border border-slate-200 bg-white p-4">
        <h2 className="mb-3 text-lg font-semibold">Available Plans</h2>
        <div className="space-y-2">
          {plans.map((plan) => (
            <div
              key={plan.id}
              className="flex items-center justify-between rounded-lg border border-slate-200 p-3"
            >
              <div>
                <p className="font-medium">{plan.name}</p>
                <p className="text-sm text-slate-600">
                  {plan.durationDays} days • INR {plan.price}
                </p>
              </div>
              <button
                className="rounded-md bg-teal-600 px-3 py-1 text-sm text-white"
                onClick={() => void onSubscribe(plan.id)}
              >
                Subscribe
              </button>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
