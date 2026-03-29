import React from 'react';
import { Check, ArrowRight, ShieldCheck, UserCog } from 'lucide-react';
import { useGlobalContext } from '../context/GlobalContext';

export default function ApprovalFlow() {
  const { expenses, setExpenses } = useGlobalContext();

  const handleFinanceApprove = (id) => {
    setExpenses(prev => prev.map(exp => {
      if (exp.id === id) {
        return {
          ...exp,
          currentStage: "director",
          approvals: { ...exp.approvals, finance: "approved" }
        };
      }
      return exp;
    }));
  };

  const handleDirectorApprove = (id) => {
    setExpenses(prev => prev.map(exp => {
      if (exp.id === id) {
        return {
          ...exp,
          status: "approved",
          currentStage: "approved",
          approvals: { ...exp.approvals, director: "approved" }
        };
      }
      return exp;
    }));
  };

  const getStageColor = (status) => {
    if (status === 'approved') return 'bg-emerald-100 text-emerald-800 border-emerald-200';
    if (status === 'rejected') return 'bg-red-100 text-red-800 border-red-200';
    return 'bg-yellow-100 text-yellow-800 border-yellow-200'; // pending
  };

  return (
    <div className="space-y-6">
      <div className="flex items-center gap-3 border-b border-slate-200 pb-4">
        <div className="p-2 bg-blue-100 rounded-lg text-blue-700">
          <ShieldCheck className="w-6 h-6" />
        </div>
        <div>
          <h1 className="text-2xl font-bold text-slate-800">Master Approval Pipeline</h1>
          <p className="text-sm text-slate-500">Global Admin interface simulating Finance and Director role overrides.</p>
        </div>
      </div>

      <div className="space-y-4">
        {(!expenses || expenses.length === 0) ? (
          <div className="py-12 flex flex-col items-center text-center text-slate-500">
            <UserCog className="w-12 h-12 text-slate-300 mb-2" />
            <p>No active expense objects tracked via context.</p>
          </div>
        ) : expenses.map(exp => (
          <div key={exp.id} className="bg-white rounded-xl shadow-sm border border-slate-200 p-6 flex flex-col lg:flex-row gap-6 justify-between items-center transition-all hover:shadow-md">
            
            {/* Identity Block */}
            <div className="flex-1 w-full border-b lg:border-b-0 lg:border-r border-slate-100 pb-4 lg:pb-0 lg:pr-6">
              <div className="flex items-center gap-3 mb-1">
                <h3 className="font-bold text-slate-800 text-lg">{exp.title}</h3>
                <span className="bg-slate-100 text-slate-600 px-2 py-0.5 rounded text-xs font-semibold uppercase">{exp.status}</span>
              </div>
              <div className="text-slate-500 text-sm mb-2">
                <span className="font-semibold text-slate-700">${parseFloat(exp.amount).toFixed(2)}</span> • {exp.category}
              </div>
              <p className="text-xs text-slate-400">By: <span className="text-slate-600 font-medium">{exp.employeeName}</span> | UID: {exp.id}</p>
            </div>

            {/* Pipeline Visualizer (Universal Context Read) */}
            <div className="flex flex-1 items-center justify-between gap-2 max-w-lg w-full text-xs font-medium">
              <div className={`flex flex-col items-center gap-2 p-3 rounded-lg border flex-1 transition-all ${getStageColor(exp.approvals.manager)}`}>
                <span className="uppercase tracking-wider opacity-75 text-[10px]">Manager</span>
                <span className="font-bold capitalize">{exp.approvals.manager}</span>
              </div>
              
              <ArrowRight className="w-4 h-4 text-slate-300 shrink-0" />
              
              <div className={`flex flex-col items-center gap-2 p-3 rounded-lg border flex-1 transition-all ${getStageColor(exp.approvals.finance)}`}>
                 <span className="uppercase tracking-wider opacity-75 text-[10px]">Finance</span>
                 <span className="font-bold capitalize">{exp.approvals.finance}</span>
              </div>
              
              <ArrowRight className="w-4 h-4 text-slate-300 shrink-0" />
              
              <div className={`flex flex-col items-center gap-2 p-3 rounded-lg border flex-1 transition-all ${getStageColor(exp.approvals.director)}`}>
                <span className="uppercase tracking-wider opacity-75 text-[10px]">Director</span>
                <span className="font-bold capitalize">{exp.approvals.director}</span>
              </div>
            </div>

            {/* Local Action Controls (Simulating Admin Privileges) */}
            <div className="flex flex-col gap-2 shrink-0">
              {exp.status === 'rejected' ? (
                <div className="px-5 py-2 text-sm font-bold text-red-500 bg-red-50 rounded-lg whitespace-nowrap">
                  Pipeline Terminated
                </div>
              ) : exp.status === 'approved' ? (
                <div className="px-5 py-2 text-sm font-bold text-emerald-500 bg-emerald-50 rounded-lg whitespace-nowrap flex items-center gap-1">
                  <Check className="w-4 h-4" /> Fully Cleared
                </div>
              ) : (
                <>
                  {exp.currentStage === 'finance' && (
                    <button 
                      onClick={() => handleFinanceApprove(exp.id)}
                      className="flex justify-center items-center px-5 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-lg text-sm font-bold transition shadow-sm"
                    >
                      <Check className="w-4 h-4 mr-1" /> Approve as Finance
                    </button>
                  )}
                  {exp.currentStage === 'director' && (
                    <button 
                      onClick={() => handleDirectorApprove(exp.id)}
                      className="flex justify-center items-center px-5 py-2 bg-purple-600 hover:bg-purple-700 text-white rounded-lg text-sm font-bold transition shadow-sm"
                    >
                      <Check className="w-4 h-4 mr-1" /> Approve as Director
                    </button>
                  )}
                  {exp.currentStage === 'manager' && (
                    <div className="px-5 py-2 text-sm font-medium text-slate-400 bg-slate-50 border border-slate-100 rounded-lg text-center">
                      Awaiting Manager
                    </div>
                  )}
                </>
              )}
            </div>

          </div>
        ))}
      </div>
    </div>
  )
}
