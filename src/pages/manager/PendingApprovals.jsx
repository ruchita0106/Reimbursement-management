import React from 'react';
import { Check, X, Clock, FileText } from 'lucide-react';
import { useGlobalContext } from '../../context/GlobalContext';

// NOTE: Adjusted component layout rendering exact filter matching requirements dynamically
export default function PendingApprovals() {
  const { expenses, setExpenses } = useGlobalContext();

  const pendingList = expenses.filter(exp => exp.currentStage === "manager" && exp.status === "pending");

  const handleApprove = (id) => {
    setExpenses(prev =>
      prev.map(exp => {
        if (exp.id === id) {
          return {
            ...exp,
            approvals: { ...exp.approvals, manager: "approved" },
            currentStage: "finance"
          };
        }
        return exp;
      })
    );
    alert("Expense submission approved and forwarded to Finance");
  };

  const handleReject = (id) => {
    setExpenses(prev =>
      prev.map(exp => {
        if (exp.id === id) {
          return {
            ...exp,
            status: "rejected",
            approvals: { ...exp.approvals, manager: "rejected" }
          };
        }
        return exp;
      })
    );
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

      <div className="bg-white rounded-xl shadow-sm border border-slate-200 overflow-hidden min-h-[400px]">
        {pendingList.length === 0 ? (
          <div className="py-24 text-center text-slate-500 flex flex-col justify-center items-center">
            <Check className="w-16 h-16 text-emerald-400 mb-4 opacity-50" />
            <h3 className="text-lg font-bold text-slate-700 mb-1">You're all caught up!</h3>
            <p className="text-sm max-w-xs">There are no pending submissions awaiting your approval at this time.</p>
          </div>
        ) : (
          <div className="p-6 space-y-4">
            {pendingList.map(exp => (
              <div key={exp.id} className="border border-slate-200 rounded-xl p-5 hover:border-blue-300 hover:shadow-md transition-all flex flex-col md:flex-row gap-6 justify-between items-center bg-slate-50/50">
                <div className="flex-1 w-full flex items-start gap-4">
                  <div className="bg-blue-100 p-3 rounded-lg text-blue-600 shrink-0">
                     <FileText className="w-6 h-6" />
                  </div>
                  <div>
                    <h3 className="font-bold text-slate-800 text-lg flex items-center gap-2">
                       {exp.title} <span className="text-xs font-semibold bg-white border border-slate-200 px-2 rounded-full text-slate-500">{exp.category}</span>
                    </h3>
                    <div className="text-sm text-slate-500 mt-1">
                      Submitted by <span className="font-semibold text-slate-700">{exp.employeeName}</span> on {exp.date}
                    </div>
                    {exp.fileName && (
                      <div className="mt-3 text-xs font-medium text-blue-600 bg-blue-50 px-3 py-1.5 rounded-md inline-block">
                         Attached: {exp.fileName}
                      </div>
                    )}
                  </div>
                </div>

                <div className="flex items-center gap-6 shrink-0 w-full md:w-auto">
                  <div className="text-right flex-1 md:flex-none">
                    <p className="text-sm font-medium text-slate-500 uppercase tracking-widest mb-1">Amount</p>
                    <p className="text-2xl font-black text-slate-800">${exp.amount.toFixed(2)}</p>
                  </div>
                  <div className="flex flex-col gap-2">
                    <button onClick={() => handleApprove(exp.id)} className="px-5 py-2 bg-emerald-600 hover:bg-emerald-700 text-white text-sm font-bold rounded-lg transition-colors flex items-center justify-center gap-2 shadow-sm">
                      <Check className="w-4 h-4" /> Approve
                    </button>
                    <button onClick={() => handleReject(exp.id)} className="px-5 py-2 bg-white border border-red-200 hover:bg-red-50 text-red-600 text-sm font-bold rounded-lg transition-colors flex items-center justify-center gap-2">
                      <X className="w-4 h-4" /> Reject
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
