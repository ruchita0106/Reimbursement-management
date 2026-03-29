 import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { Loader2, Mail, Lock, Shield, User } from 'lucide-react';
import { useGlobalContext } from '../context/GlobalContext';
repositoryimport { authAPI } from '../api';

export default function Login() {
  const navigate = useNavigate();
  const { setCurrentUser, setToken } = useGlobalContext();
  
  const [formData, setFormData] = useState({ username: '', email: '', password: '', role: 'employee', country: '', currency: '' });
  const [errors, setErrors] = useState({});
  const [isLoading, setIsLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    const newErrors = {};
    if (!formData.email) newErrors.email = 'Email is required';
    if (!formData.password) newErrors.password = 'Password is required';
    
    if (Object.keys(newErrors).length > 0) {
      setErrors(newErrors);
      return;
    }

    setErrors({});
    setIsLoading(true);

    try {
      const response = await authAPI.login({ username: formData.email, password: formData.password });
      const token = response.data; // Assuming it returns the token as string
      localStorage.setItem('token', token);
      setToken(token);
      
      // For now, set user from form, but ideally fetch from /auth/me or decode token
      const userPayload = {
        name: formData.username,
        email: formData.email,
        role: formData.role,
        country: formData.country,
        currency: formData.currency
      };
      localStorage.setItem('user', JSON.stringify(userPayload));
      setCurrentUser(userPayload);
      
      if (formData.role === 'admin') {
        navigate('/admin/dashboard');
      } else if (formData.role === 'manager') {
        navigate('/manager/dashboard');
      } else {
        navigate('/employee/dashboard');
      }
    } catch (error) {
      setErrors({ general: 'Invalid credentials' });
    } finally {
      setIsLoading(false);
    }
  };

  const handleCountryChange = (e) => {
    const country = e.target.value;
    let newCurrency = formData.currency;
    
    // Autofill mapping simulating native geography heuristics
    const mapping = {
      'usa': 'USD', 'united states': 'USD', 'us': 'USD', 'america': 'USD',
      'uk': 'GBP', 'united kingdom': 'GBP', 'england': 'GBP',
      'india': 'INR', 'bharat': 'INR',
      'canada': 'CAD',
      'australia': 'AUD',
      'europe': 'EUR', 'germany': 'EUR', 'france': 'EUR', 'italy': 'EUR', 'spain': 'EUR'
    };
    
    const key = country.toLowerCase().trim();
    if (mapping[key]) {
      newCurrency = mapping[key];
    }
    
    setFormData(prev => ({ ...prev, country, currency: newCurrency }));
    if (errors.country) setErrors(prev => ({ ...prev, country: undefined }));
  };

  const handleChange = (e) => {
    setFormData((prev) => ({ ...prev, [e.target.name]: e.target.value }));
    if (errors[e.target.name]) {
      setErrors((prev) => ({ ...prev, [e.target.name]: undefined }));
    }
  };

  return (
    <div className="space-y-6">
      <div className="text-center">
        <h2 className="text-3xl font-extrabold text-slate-900 tracking-tight">ERMS Verification</h2>
        <p className="mt-2 text-sm text-slate-600">
          Sign into your local isolated session
        </p>
      </div>

      <form className="mt-8 space-y-5" onSubmit={handleSubmit}>
        <div>
          <label className="block text-sm font-medium text-slate-700 mb-1" htmlFor="role">
            Login As (Role)
          </label>
          <div className="relative">
            <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
              <Shield className="h-5 w-5 text-slate-400" />
            </div>
            <select
              id="role"
              name="role"
              value={formData.role}
              onChange={handleChange}
              className="block w-full pl-10 pr-3 py-2.5 bg-slate-50 border border-slate-300 rounded-lg text-slate-900 focus:outline-none focus:ring-2 focus:ring-blue-500 transition-all appearance-none"
            >
              <option value="employee">Employee</option>
              <option value="manager">Manager</option>
              <option value="admin">Administrator</option>
            </select>
          </div>
        </div>

        <div>
          <label className="block text-sm font-medium text-slate-700 mb-1" htmlFor="username">
            Full Name
          </label>
          <div className="relative">
            <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
              <User className="h-5 w-5 text-slate-400" />
            </div>
            <input
              id="username"
              name="username"
              type="text"
              value={formData.username}
              onChange={handleChange}
              className={`block w-full pl-10 pr-3 py-2.5 bg-slate-50 border ${
                errors.username ? 'border-red-300 ring-1 ring-red-300' : 'border-slate-300'
              } rounded-lg text-slate-900 placeholder-slate-400 focus:outline-none focus:ring-2 focus:ring-blue-500`}
              placeholder="e.g Rahul Sharma"
            />
          </div>
          {errors.username && <p className="mt-1.5 text-sm text-red-600 font-medium">{errors.username}</p>}
        </div>

        <div>
          <label className="block text-sm font-medium text-slate-700 mb-1" htmlFor="email">
            Email Address
          </label>
          <div className="relative">
            <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
              <Mail className="h-5 w-5 text-slate-400" />
            </div>
            <input
              id="email"
              name="email"
              type="email"
              value={formData.email}
              onChange={handleChange}
              className={`block w-full pl-10 pr-3 py-2.5 bg-slate-50 border ${
                errors.email ? 'border-red-300 ring-1 ring-red-300' : 'border-slate-300'
              } rounded-lg text-slate-900 placeholder-slate-400 focus:outline-none focus:ring-2 focus:ring-blue-500`}
              placeholder="you@company.com"
            />
          </div>
          {errors.email && <p className="mt-1.5 text-sm text-red-600 font-medium">{errors.email}</p>}
        </div>

        <div className="grid grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1" htmlFor="country">
              Location (Country)
            </label>
            <input
              id="country"
              name="country"
              type="text"
              value={formData.country}
              onChange={handleCountryChange}
              className="block w-full px-4 py-2.5 bg-slate-50 border border-slate-300 rounded-lg text-slate-900 placeholder-slate-400 focus:outline-none focus:ring-2 focus:ring-blue-500"
              placeholder="e.g. India"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1" htmlFor="currency">
              Currency
            </label>
            <input
              id="currency"
              name="currency"
              type="text"
              value={formData.currency}
              onChange={handleChange}
              className="block w-full px-4 py-2.5 bg-slate-50 border border-slate-300 rounded-lg text-slate-900 placeholder-slate-400 focus:outline-none focus:ring-2 focus:ring-blue-500"
              placeholder="Auto-filled"
            />
          </div>
        </div>

        <div>
          <label className="block text-sm font-medium text-slate-700 mb-1" htmlFor="password">
            Password (Any logic)
          </label>
          <div className="relative">
            <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
              <Lock className="h-5 w-5 text-slate-400" />
            </div>
            <input
              id="password"
              name="password"
              type="password"
              value={formData.password}
              onChange={handleChange}
              className={`block w-full pl-10 pr-3 py-2.5 bg-slate-50 border ${
                errors.password ? 'border-red-300 ring-1 ring-red-300' : 'border-slate-300'
              } rounded-lg text-slate-900 placeholder-slate-400 focus:outline-none focus:ring-2 focus:ring-blue-500`}
              placeholder="••••••••"
            />
          </div>
          {errors.password && <p className="mt-1.5 text-sm text-red-600 font-medium">{errors.password}</p>}
        </div>

        <button
          type="submit"
          disabled={isLoading}
          className="w-full flex justify-center items-center py-2.5 px-4 border border-transparent rounded-lg shadow-sm text-sm font-bold text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 disabled:opacity-70 disabled:cursor-not-allowed transition-all"
        >
          {isLoading ? (
            <>
              <Loader2 className="animate-spin -ml-1 mr-2 h-4 w-4" />
              Initializing Local Context...
            </>
          ) : (
            'Access Application'
          )}
        </button>
      </form>
    </div>
  );
}
