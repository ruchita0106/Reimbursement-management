import React, { useState, useEffect } from 'react';
import { Users, Receipt, CircleDollarSign } from 'lucide-react';
import { expenseAPI, userAPI } from '../api';

export default function DashboardHome() {
  const [metrics, setMetrics] = useState({
    totalEmployees: 0,
    totalExpenses: 0,
    pendingRequests: 0
  });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchMetrics = async () => {
      try {
        const [expenseSummary, users] = await Promise.all([
          expenseAPI.getDashboardSummary(),
          userAPI.getAllUsers()
        ]);
        setMetrics({
          totalEmployees: users.data.length,
          totalExpenses: expenseSummary.data.totalAmount || 0,
          pendingRequests: expenseSummary.data.pendingCount || 0
        });
      } catch (error) {
        console.error('Failed to fetch metrics', error);
      } finally {
        setLoading(false);
      }
    };
    fetchMetrics();
  }, []);

  const cards = [
    { title: 'Total Employees', value: loading ? '...' : metrics.totalEmployees, bg: 'bg-blue-500', icon: Users },
    { title: 'Total Expenses', value: loading ? '...' : `$${metrics.totalExpenses}`, bg: 'bg-indigo-500', icon: CircleDollarSign },
    { title: 'Pending Requests', value: loading ? '...' : metrics.pendingRequests, bg: 'bg-orange-500', icon: Receipt },
  ];

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-slate-800">Admin Dashboard Overview</h1>
      
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        {cards.map((card, idx) => (
          <div key={idx} className={`${card.bg} text-white p-6 rounded-2xl shadow-lg relative overflow-hidden group hover:scale-[1.02] transition-transform`}>
            <div className="relative z-10">
              <p className="text-white/80 font-medium pb-2 text-sm uppercase tracking-wide">{card.title}</p>
              <p className="text-4xl font-bold">{card.value}</p>
            </div>
            <card.icon className="absolute -bottom-4 -right-4 w-32 h-32 opacity-20 group-hover:scale-110 transition-transform" />
          </div>
        ))}
      </div>

      <div className="bg-white p-6 rounded-2xl shadow-sm border border-slate-200 mt-8">
        <h3 className="text-lg font-bold text-slate-800 mb-4">System Alerts</h3>
        <p className="text-slate-500 text-sm">Connected to backend API. Real-time data displayed.</p>
      </div>
    </div>
  );
}
