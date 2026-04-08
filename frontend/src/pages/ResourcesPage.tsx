import { useEffect, useState } from "react";
import { resourceApi } from "../api/services";
import type { DigitalAccessLog, DigitalResource } from "../types/api";

export default function ResourcesPage() {
  const [resources, setResources] = useState<DigitalResource[]>([]);
  const [history, setHistory] = useState<DigitalAccessLog[]>([]);

  const load = async () => {
    const [resourceRes, historyRes] = await Promise.all([
      resourceApi.list(),
      resourceApi.myHistory(),
    ]);
    setResources(resourceRes.data.data);
    setHistory(historyRes.data.data);
  };

  useEffect(() => {
    void load();
  }, []);

  const onAccess = async (id: number) => {
    await resourceApi.logAccess(id, 300, "WEB");
    await load();
  };

  return (
    <div className="space-y-6">
      <section className="rounded-xl border border-slate-200 bg-white p-4">
        <h2 className="mb-3 text-lg font-semibold">Digital Resources</h2>
        <div className="space-y-2">
          {resources.map((r) => (
            <div
              key={r.id}
              className="flex items-center justify-between rounded-lg border border-slate-200 p-3"
            >
              <div>
                <p className="font-medium">{r.title}</p>
                <p className="text-sm text-slate-600">
                  {r.resourceType} • {r.category}
                </p>
              </div>
              <button
                className="rounded-md bg-teal-600 px-3 py-1 text-sm text-white"
                onClick={() => void onAccess(r.id)}
              >
                Log Access
              </button>
            </div>
          ))}
        </div>
      </section>

      <section className="rounded-xl border border-slate-200 bg-white p-4">
        <h2 className="mb-3 text-lg font-semibold">My Access History</h2>
        <ul className="space-y-1 text-sm text-slate-700">
          {history.map((item) => (
            <li key={item.id}>
              {item.resourceTitle} • {item.accessedAt} •{" "}
              {item.sessionDurationSec ?? 0}s
            </li>
          ))}
          {!history.length && <li>No access logs yet.</li>}
        </ul>
      </section>
    </div>
  );
}
