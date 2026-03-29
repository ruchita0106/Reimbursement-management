import React, { useState, useEffect } from 'react';
import { Check, X, Clock, FileText } from 'lucide-react';
import { expenseAPI } from '../../api';

export default function PendingApprovals() {
  const [pendingExpenses, setPendingExpenses] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchPending = async () => {
      try {
        const response = await expenseAPI.getPendingApprovals();
        setPendingExpenses(response.data);
      } catch (error) {
        console.error('Failed to fetch pending approvals', error);
      } finally {
        setLoading(false);
      }
    };
    fetchPending();
  }, []);

  const handleApprove = async (id) => {
    try {
      await expenseAPI.approveExpense(id, { comments: 'Approved' });
      setPendingExpenses(prev => prev.filter(exp => exp.id !== id));
      alert("Expense approved");
    } catch (error) {
      console.error('Failed to approve', error);
    }
  };

  const handleReject = async (id) => {
    try {
      await expenseAPI.rejectExpense(id, { comments: 'Rejected' });
      setPendingExpenses(prev => prev.filter(exp => exp.id !== id));
      alert("Expense rejected");
    } catch (error) {
      console.error('Failed to reject', error);
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex items-center gap-3 border-b border-slate-200 pb-4">
        <div className="bg-orange-100 p-2 rounded-lg text-orange-700">
          <Clock className="w-6 h-6" />
        </div>
        <div>
          <h1 className="text-2xl font-bold text-slate-800">Pending Approvals</h1>
          <p className="text-sm text-slate-500">Review expenses awaiting direct Manager-level clearance.</p>
        </div>
      </div>

      <div className="bg-white rounded-xl shadow-sm border border-slate-200 overflow-hidden">
        {loading ? (
          <div className="py-12 text-center text-slate-500">Loading pending approvals...</div>
        ) : pendingExpenses.length === 0 ? (
          <div className="py-12 text-center text-slate-500">No pending approvals.</div>
        ) : (
          <div className="divide-y divide-slate-200">
            {pendingExpenses.map((exp) => (
              <div key={exp.id} className="p-6 hover:bg-slate-50 transition-colors">
                <div className="flex items-start justify-between">
                  <div className="flex-1">
                    <div className="flex items-center gap-3 mb-2">
                      <FileText className="w-5 h-5 text-blue-500" />
                      <h3 className="text-lg font-bold text-slate-800">{exp.title}</h3>
                      <span className="px-2 py-1 bg-yellow-100 text-yellow-800 text-xs font-semibold rounded-full">Pending</span>
                    </div>
                    <p className="text-sm text-slate-600 mb-3">{exp.user?.name || 'Unknown'} • {new Date(exp.date).toLocaleDateString()} • {exp.category}</p>
                    <p className="text-2xl font-bold text-emerald-600">${parseFloat(exp.amount).toFixed(2)}</p>
                  </div>
                  <div className="flex gap-2 ml-4">
                    <button
                      onClick={() => handleApprove(exp.id)}
                      className="inline-flex items-center px-3 py-2 border border-transparent text-sm font-medium rounded-lg text-white bg-emerald-600 hover:bg-emerald-700 transition-colors"
                    >
                      <Check className="w-4 h-4 mr-2" />
                      Approve
                    </button>
                    <button
                      onClick={() => handleReject(exp.id)}
                      className="inline-flex items-center px-3 py-2 border border-slate-300 text-sm font-medium rounded-lg text-slate-700 bg-white hover:bg-slate-50 transition-colors"
                    >
                      <X className="w-4 h-4 mr-2" />
                      Reject
                    </button>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
