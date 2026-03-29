import React from 'react';
import { PieChart, Pie, Cell, Tooltip, Legend, ResponsiveContainer } from 'recharts';
import { BarChart3, TrendingUp, AlertTriangle } from 'lucide-react';
import { useGlobalContext } from '../context/GlobalContext';

const COLORS = ['#3b82f6', '#10b981', '#f59e0b', '#8b5cf6', '#ec4899'];

export default function Reports() {
  const { expenses } = useGlobalContext();

  // Dynamic Aggregators explicitly running live mapping arrays
  const approvedExpenses = expenses.filter(e => e.status === 'approved');
  const rejectedCount = expenses.filter(e => e.status === 'rejected').length;

  const totalExpense = approvedExpenses.reduce((sum, e) => sum + parseFloat(e.amount), 0);

  // Group by Category
  const categoryMap = {};
  approvedExpenses.forEach(e => {
    if (!categoryMap[e.category]) categoryMap[e.category] = 0;
    categoryMap[e.category] += parseFloat(e.amount);
  });

  const pieData = Object.keys(categoryMap).map(key => ({
    name: key,
    value: categoryMap[key]
  }));

  return (
    <div className="space-y-6">
      <div className="flex items-center gap-3 border-b border-slate-200 pb-4">
        <div className="bg-blue-100 p-2 rounded-lg text-blue-700">
          <BarChart3 className="w-6 h-6" />
        </div>
        <div>
          <h1 className="text-2xl font-bold text-slate-800">Global Financial Analytics</h1>
          <p className="text-sm text-slate-500">Live reporting parsing isolated universally strictly from `status: "approved"` loops.</p>
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        
        {/* Metric Cards */}
        <div className="md:col-span-1 space-y-6">
          <div className="bg-white p-6 rounded-2xl shadow-sm border border-emerald-100 flex flex-col justify-center items-center text-center relative overflow-hidden">
            <div className="absolute -right-4 -top-4 opacity-5">
               <TrendingUp className="w-32 h-32 text-emerald-500" />
            </div>
            <h3 className="text-sm font-bold tracking-widest uppercase text-emerald-600 mb-2 relative z-10">Total Cleared Expense</h3>
            <p className="text-4xl font-black text-slate-800 my-2 relative z-10">${totalExpense.toFixed(2)}</p>
            <p className="text-xs text-slate-500 relative z-10">Absolute sum traversing active pipeline states exclusively locked to fully director-approved expenditures.</p>
          </div>

          <div className="bg-white p-6 rounded-2xl shadow-sm border border-red-100 flex flex-col justify-center items-center text-center relative overflow-hidden">
            <div className="absolute -right-4 -top-4 opacity-5">
               <AlertTriangle className="w-32 h-32 text-red-500" />
            </div>
            <h3 className="text-sm font-bold tracking-widest uppercase text-red-600 mb-2 relative z-10">Rejected Submissions</h3>
            <p className="text-4xl font-black text-slate-800 my-2 relative z-10">{rejectedCount}</p>
            <p className="text-xs text-slate-500 relative z-10">Aggregate total of pipelines aggressively halted by management hierarchies natively blocked universally.</p>
          </div>
        </div>

        {/* Recharts Container */}
        <div className="md:col-span-2 bg-white p-6 rounded-2xl shadow-sm border border-slate-200">
          <h3 className="text-lg font-bold text-slate-800 mb-6 text-center">Approved Spending by Category</h3>
          <div className="h-[350px]">
            {pieData.length > 0 ? (
              <ResponsiveContainer width="100%" height="100%">
                <PieChart>
                  <Pie
                    data={pieData}
                    cx="50%"
                    cy="50%"
                    innerRadius={80}
                    outerRadius={110}
                    paddingAngle={5}
                    dataKey="value"
                  >
                    {pieData.map((entry, index) => (
                      <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
                    ))}
                  </Pie>
                  <Tooltip formatter={(value) => `$${value.toFixed(2)}`} />
                  <Legend />
                </PieChart>
              </ResponsiveContainer>
            ) : (
              <div className="w-full h-full flex flex-col items-center justify-center text-slate-400">
                <BarChart3 className="w-12 h-12 mb-3 opacity-20" />
                <p className="text-sm font-medium">No approved expenditures natively parsed across memory index.</p>
              </div>
            )}
          </div>
        </div>

      </div>
    </div>
  );
}
