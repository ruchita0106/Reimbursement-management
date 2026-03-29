import React from 'react';
import { Bell, Search, Menu } from 'lucide-react';
import { useGlobalContext } from '../context/GlobalContext';

export default function Navbar() {
  const { currentUser } = useGlobalContext();

  return (
    <header className="h-16 bg-white border-b border-slate-200 flex items-center justify-between px-6 shadow-sm z-10 transition-all">
      <div className="flex items-center gap-4">
        {/* Mobile menu toggle placeholder */}
        <button className="md:hidden text-slate-500 hover:text-slate-700">
          <Menu className="w-6 h-6" />
        </button>
        
        {/* Search Bar */}
        <div className="hidden sm:flex items-center bg-slate-100 rounded-lg px-3 py-1.5 focus-within:ring-2 focus-within:ring-blue-500 transition-all border border-transparent focus-within:bg-white focus-within:border-blue-200">
          <Search className="w-4 h-4 text-slate-400 mr-2" />
          <input 
            type="text" 
            placeholder="Search tasks..." 
            className="bg-transparent border-none outline-none text-sm text-slate-700 w-64 placeholder-slate-400"
          />
        </div>
      </div>

      <div className="flex items-center gap-4">
        <button className="relative p-2 text-slate-400 hover:text-blue-600 hover:bg-blue-50 rounded-full transition-colors">
          <Bell className="w-5 h-5" />
          <span className="absolute top-1.5 right-1.5 w-2 h-2 bg-red-500 rounded-full border border-white"></span>
        </button>
        
        <div className="flex items-center gap-3 pl-4 border-l border-slate-200">
          <div className="text-right hidden sm:block">
            <h4 className="text-sm font-bold text-slate-800">{currentUser?.name || 'Guest User'}</h4>
            <p className="text-xs text-slate-500 capitalize">{currentUser?.role || 'Unregistered'}</p>
          </div>
          
          <div className="w-10 h-10 rounded-full bg-gradient-to-tr from-blue-500 to-indigo-600 flex items-center justify-center text-white font-black shadow-sm ring-2 ring-white">
            {currentUser?.name ? currentUser.name.charAt(0).toUpperCase() : '?'}
          </div>
        </div>
      </div>
    </header>
  );
}
