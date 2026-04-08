import { useEffect, useState } from "react";
import type { FormEvent } from "react";
import { transactionApi } from "../api/services";
import type { Transaction } from "../types/api";

export default function TransactionsPage() {
  const [list, setList] = useState<Transaction[]>([]);
  const [type, setType] = useState<
    "SUBSCRIPTION_FEE" | "LATE_FINE" | "PRINTING_CHARGE" | "RENEWAL"
  >("SUBSCRIPTION_FEE");
  const [amount, setAmount] = useState("");
  const [description, setDescription] = useState("");

  const load = async () => {
    const res = await transactionApi.my();
    setList(res.data.data);
  };

  useEffect(() => {
    void load();
  }, []);

  const onSubmit = async (e: FormEvent) => {
    e.preventDefault();
    await transactionApi.pay({
      transactionType: type,
      amount: Number(amount),
      description,
    });
    setAmount("");
    setDescription("");
    await load();
  };

  return (
    <div className="space-y-6">
      <section className="rounded-xl border border-slate-200 bg-white p-4">
        <h2 className="mb-3 text-lg font-semibold">Create Transaction</h2>
        <form onSubmit={onSubmit} className="grid gap-3 md:grid-cols-4">
          <select
            className="rounded-lg border border-slate-300 px-3 py-2"
            value={type}
            onChange={(e) => setType(e.target.value as typeof type)}
          >
            <option value="SUBSCRIPTION_FEE">Subscription Fee</option>
            <option value="LATE_FINE">Late Fine</option>
            <option value="PRINTING_CHARGE">Printing Charge</option>
            <option value="RENEWAL">Renewal</option>
          </select>
          <input
            className="rounded-lg border border-slate-300 px-3 py-2"
            placeholder="Amount"
            value={amount}
            onChange={(e) => setAmount(e.target.value)}
          />
          <input
            className="rounded-lg border border-slate-300 px-3 py-2"
            placeholder="Description"
            value={description}
            onChange={(e) => setDescription(e.target.value)}
          />
          <button className="rounded-lg bg-teal-600 px-3 py-2 text-white">
            Pay
          </button>
        </form>
      </section>

      <section className="rounded-xl border border-slate-200 bg-white p-4">
        <h2 className="mb-3 text-lg font-semibold">Transaction History</h2>
        <ul className="space-y-2 text-sm text-slate-700">
          {list.map((txn) => (
            <li key={txn.id}>
              {txn.transactionType} • INR {txn.amount} • {txn.status} •{" "}
              {txn.referenceCode}
            </li>
          ))}
          {!list.length && <li>No transactions yet.</li>}
        </ul>
      </section>
    </div>
  );
}
