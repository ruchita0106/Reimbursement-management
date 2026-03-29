import React, { useState } from 'react';
import { Search, Bell, Settings as SettingsIcon, Menu } from 'lucide-react';
import { useGlobalContext } from '../context/GlobalContext';

export default function TopNav() {
  const [query, setQuery] = useState('');
  const { currentUser, expenses } = useGlobalContext();
  
  // Dynamic universal dataset fetching bypassing dummy bounds locally
  const filteredExpenses = query.trim() ? expenses.filter(e => 
    e.employeeName.toLowerCase().includes(query.toLowerCase()) || 
    e.title.toLowerCase().includes(query.toLowerCase()) ||
    e.category.toLowerCase().includes(query.toLowerCase())
  ) : [];

  return (
    <header className="h-16 bg-white border-b border-slate-200 flex items-center justify-between px-6 z-20 relative">
      <div className="flex items-center gap-4 flex-1">
        <button className="md:hidden text-slate-500 hover:text-slate-700">
          <Menu className="w-6 h-6" />
        </button>
        <div className="relative max-w-lg w-full">
          <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
            <Search className="h-5 w-5 text-slate-400" />
          </div>
          <input
            type="text"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            className="block w-full pl-10 pr-4 py-2 bg-slate-100 hover:bg-slate-50 border border-transparent focus:border-blue-200 rounded-lg text-sm text-slate-900 placeholder-slate-500 focus:outline-none focus:ring-4 focus:ring-blue-500/10 transition-all"
            placeholder="Search universal expenses locally..."
          />
          
          {/* SYNCHRONOUS SEARCH DROPDOWN */}
          {query.trim() && (
            <div className="absolute top-12 left-0 w-full bg-white rounded-xl shadow-2xl border border-slate-200 overflow-y-auto max-h-96 z-50 animate-in fade-in slide-in-from-top-2">
              <div className="p-2">
                <div className="px-2 py-1 mt-1 text-xs font-bold text-slate-400 uppercase tracking-wider">
                  Global Expense Pool ({filteredExpenses.length})
                </div>
                {filteredExpenses.map(e => (
                  <div key={e.id} className="p-3 hover:bg-blue-50 rounded-lg cursor-pointer text-sm flex flex-col sm:flex-row justify-between sm:items-center gap-1 transition-colors group">
                    <div>
                      <span className="font-bold text-slate-800 block sm:inline">{e.title}</span>
                      <span className="text-slate-500 sm:ml-2 text-xs">By {e.employeeName}</span>
                    </div>
                    <div className="flex items-center gap-2">
                       <span className="text-xs bg-white border border-slate-200 px-2 py-0.5 rounded-full">{e.category}</span>
                       <span className="text-blue-600 font-black">${parseFloat(e.amount).toFixed(2)}</span>
                    </div>
                  </div>
                ))}
                
                {filteredExpenses.length === 0 && (
                  <div className="text-sm text-slate-500 p-8 text-center bg-slate-50 rounded-lg">
                    No records matched "{query}" inside the Context array.
                  </div>
                )}
              </div>
            </div>
          )}
        </div>
      </div>

      <div className="flex items-center gap-4">
        <button className="relative p-2 text-slate-400 hover:text-slate-500 rounded-full hover:bg-slate-100 transition-colors hidden sm:block">
          <Bell className="h-5 w-5" />
          <span className="absolute top-1.5 right-1.5 block h-2 w-2 rounded-full bg-red-400 ring-2 ring-white" />
        </button>

        <div className="flex items-center gap-3 pl-4 border-l border-slate-200">
          <div className="text-right hidden sm:block">
            <h4 className="text-sm font-bold text-slate-800">{currentUser?.name || 'Administrator'}</h4>
            <p className="text-xs font-medium text-slate-500">{currentUser?.email || 'System Default'}</p>
          </div>
          
          <div className="w-10 h-10 rounded-full bg-gradient-to-tr from-purple-500 to-pink-500 flex items-center justify-center text-white font-black shadow-sm ring-2 ring-white text-lg">
            {currentUser?.name ? currentUser.name.charAt(0).toUpperCase() : 'A'}
          </div>
        </div>
      </div>
    </header>
  );
}
