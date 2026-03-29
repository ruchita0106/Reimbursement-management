import React, { useState, useEffect } from 'react';
import Table from '../components/Table';
import { Filter, Database } from 'lucide-react';
import { expenseAPI } from '../api';

export default function Expenses() {
  const [expenses, setExpenses] = useState([]);
  const [loading, setLoading] = useState(true);
  const [activeTab, setActiveTab] = useState('all'); 

  useEffect(() => {
    const fetchExpenses = async () => {
      setLoading(true);
      try {
        const response = await expenseAPI.getAllExpenses(activeTab === 'all' ? null : activeTab.toUpperCase());
        setExpenses(response.data);
      } catch (error) {
        console.error('Failed to fetch expenses', error);
      } finally {
        setLoading(false);
      }
    };
    fetchExpenses();
  }, [activeTab]);

  const columns = [
    { title: 'Date' },
    { title: 'Employee' },
    { title: 'Amount' },
    { title: 'Category' },
    { title: 'Status' }
  ];

  const renderRow = (exp) => {
    let statusColor = "bg-yellow-100 text-yellow-800";
    if (exp.status === 'APPROVED') statusColor = "bg-emerald-100 text-emerald-800";
    if (exp.status === 'REJECTED') statusColor = "bg-red-100 text-red-800";

    return (
      <React.Fragment>
        <td className="px-6 py-4 whitespace-nowrap text-sm text-slate-500">{new Date(exp.date).toLocaleDateString()}</td>
        <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-slate-900">{exp.user?.name || 'Unknown'}</td>
        <td className="px-6 py-4 whitespace-nowrap text-sm font-bold text-slate-800">${parseFloat(exp.amount).toFixed(2)}</td>
        <td className="px-6 py-4 whitespace-nowrap text-sm text-slate-500">{exp.category}</td>
        <td className="px-6 py-4 whitespace-nowrap">
          <span className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full capitalize ${statusColor}`}>
            {exp.status.toLowerCase()}
          </span>
        </td>
      </React.Fragment>
    );
  };

  const tabs = ['all', 'pending', 'approved', 'rejected'];

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
        <div className="flex items-center gap-3">
          <div className="bg-blue-100 p-2 rounded-lg text-blue-700">
            <Database className="w-6 h-6" />
          </div>
          <div>
            <h1 className="text-2xl font-bold text-slate-800">Master Expense Monitoring</h1>
            <p className="mt-1 text-sm text-slate-500">Track universal submissions across the context memory state.</p>
          </div>
        </div>

        <div className="flex items-center bg-white p-1 rounded-lg border border-slate-200 shadow-sm">
          {tabs.map(tab => (
            <button
              key={tab}
              onClick={() => setActiveTab(tab)}
              className={`px-4 py-1.5 text-sm font-medium rounded-md transition-all capitalize ${
                activeTab === tab 
                  ? 'bg-slate-100 text-slate-800 shadow-sm' 
                  : 'text-slate-500 hover:text-slate-700'
              }`}
            >
              {tab}
            </button>
          ))}
        </div>
      </div>

      <div className="bg-white rounded-xl shadow-sm border border-slate-200">
        <div className="p-4 border-b border-slate-200 flex items-center gap-2 text-slate-700 font-medium">
          <Filter className="w-5 h-5 text-slate-400" /> Filtered View: <span className="capitalize">{activeTab}</span>
        </div>
        
        {loading ? (
          <div className="py-12 text-center text-slate-500">Loading expenses...</div>
        ) : expenses.length === 0 ? (
          <div className="py-12 text-center text-slate-500">No expenses found matching "{activeTab}".</div>
        ) : (
          <Table columns={columns} data={expenses} keyExtractor={e => e.id} renderRow={renderRow} />
        )}
      </div>

    </div>
  );
}
