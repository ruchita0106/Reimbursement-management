import React, { useState } from 'react';
import { UploadCloud, FileText, CheckCircle, Loader2, ScanLine, AlertCircle } from 'lucide-react';
import { useGlobalContext } from '../../context/GlobalContext';
import Tesseract from 'tesseract.js';

export default function SubmitExpense() {
  const { expenses, setExpenses, currentUser } = useGlobalContext();
  
  const [title, setTitle] = useState('');
  const [amount, setAmount] = useState('');
  const [category, setCategory] = useState('');
  const [currency, setCurrency] = useState('');
  const [date, setDate] = useState('');
  const [file, setFile] = useState(null);
  
  const [successMsg, setSuccessMsg] = useState('');
  
  // OCR Status States
  const [isScanning, setIsScanning] = useState(false);
  const [scanStatus, setScanStatus] = useState('');
  const [scanError, setScanError] = useState(false);

  // Modular text processing function
  const processText = (text) => {
    console.log("Raw OCR Text:", text);
    
    // 1. Vendor Name: Find first line without numbers or tax/total keywords
    const lines = text.split('\n').map(l => l.trim()).filter(l => l.length > 0);
    const vendorLine = lines.find(line => !/\d/.test(line) && !/total|subtotal|tax|date|amount/i.test(line));
    const extractedTitle = vendorLine ? vendorLine.substring(0, 50) : '';

    // 2. Amount Extraction: Look for large numbers / decimals
    const amountRegex = /(?:[$₹£€])?\s*(\d+(?:[.,]\d{2})?)/g;
    let extractedAmount = '';
    let match;
    let maxAmount = 0;
    
    // Iterate all matches and usually the 'Total' is the largest number on a receipt
    while ((match = amountRegex.exec(text)) !== null) {
        const val = parseFloat(match[1].replace(',', '.'));
        if (val > maxAmount) {
            maxAmount = val;
            extractedAmount = match[1];
        }
    }

    // 3. Date Extraction: DD/MM/YYYY or DD-MM-YYYY
    const dateRegex = /(\d{1,2})[\/\-](\d{1,2})[\/\-](\d{2,4})/;
    let extractedDate = '';
    const dateMatch = text.match(dateRegex);
    if (dateMatch) {
      extractedDate = dateMatch[0];
    }
    
    // 4. Auto-fill Category based on keywords
    const lowerText = text.toLowerCase();
    let extractedCategory = "Other";
    if (/restaurant|diner|cafe|food|meal|lunch|dining/.test(lowerText)) extractedCategory = "Food";
    else if (/travel|taxi|cab|uber|flight|bus|train/.test(lowerText)) extractedCategory = "Travel";
    else if (/office|stationery|supplies|printer|paper/.test(lowerText)) extractedCategory = "Office";

    return { 
      extractedTitle, 
      extractedAmount, 
      extractedDate,
      extractedCategory
    };
  };

  const runOCR = async (imageFile) => {
    setIsScanning(true);
    setScanError(false);
    setScanStatus("Scanning receipt...");
    
    try {
      const result = await Tesseract.recognize(
        imageFile,
        'eng',
        { 
          logger: m => {
            if (m.status === 'recognizing text') {
               setScanStatus(`Scanning... ${Math.round(m.progress * 100)}%`);
            }
          }
        }
      );
      
      const { extractedTitle, extractedAmount, extractedDate, extractedCategory } = processText(result.data.text);
      
      // Auto-populate fields dynamically
      if (extractedTitle) setTitle(extractedTitle);
      if (extractedAmount) setAmount(extractedAmount);
      if (extractedDate) setDate(extractedDate);
      if (extractedCategory) setCategory(extractedCategory);
      
      setScanStatus("Scan complete! Please verify extracted fields.");
    } catch (err) {
      console.error("OCR Scanner Error:", err);
      setScanError(true);
      setScanStatus("Could not read receipt. Please enter manually.");
    } finally {
      setIsScanning(false);
    }
  };

  const handleFileChange = (e) => {
    if (e.target.files && e.target.files.length > 0) {
      const selectedFile = e.target.files[0];
      setFile(selectedFile);
      
      // Trigger OCR immediately if it's an image
      if (selectedFile.type.startsWith("image/")) {
        runOCR(selectedFile);
      } else {
        setScanStatus(''); // Reset if it's a PDF since Tesseract natively handles images
        setScanError(false);
      }
    }
  };

  const handleSubmit = (e) => {
    e.preventDefault();

    if (!title || !amount || !category || !file || !currency) {
      alert("All fields, including manual currency, are required.");
      return;
    }

    // FRAUD DETECTION & DUPLICATE PREVENTION
    const isDuplicateDetail = expenses.some(exp => 
      exp.title.toLowerCase().trim() === title.toLowerCase().trim() &&
      exp.amount === parseFloat(amount) &&
      exp.date === date
    );

    const isDuplicateFile = expenses.some(exp => 
      exp.fileName === file.name && 
      exp.employeeName === (currentUser?.name || "System User")
    );

    if (isDuplicateDetail || isDuplicateFile) {
      setScanError(true);
      setScanStatus("Fraud Alert: Duplicate receipt detected! This matches an existing vendor, amount, date, or filename.");
      return; // Hard stop preventing state mutation
    }

    const newExpense = {
      id: Date.now(),
      employeeName: currentUser?.name || "System User",
      title,
      amount: parseFloat(amount),
      currency,
      category,
      fileName: file.name,
      status: "pending",
      currentStage: "manager",
      approvals: {
        manager: "pending",
        finance: "pending",
        director: "pending"
      },
      date: date || new Date().toLocaleDateString()
    };

    setExpenses((prev) => [newExpense, ...prev]);

    setSuccessMsg("Expense submitted");
    alert("Expense submitted");

    // Reset
    setTitle("");
    setAmount("");
    setCategory("");
    setCurrency("");
    setDate('');
    setFile(null);
    setScanStatus('');

    // clear success message after delay
    setTimeout(() => setSuccessMsg(''), 3000);
  };

  return (
    <div className="max-w-2xl mx-auto space-y-6">
      <div className="flex items-center gap-3 border-b border-slate-200 pb-4">
        <div className="bg-blue-100 p-2 rounded-lg text-blue-700">
          <ScanLine className="w-6 h-6" />
        </div>
        <div>
          <h1 className="text-2xl font-bold text-slate-800">Smart Expense Submission</h1>
          <p className="text-sm text-slate-500">Upload a receipt and our AI scanner will extract the details automatically.</p>
        </div>
      </div>

      {successMsg && (
        <div className="bg-emerald-50 text-emerald-700 border border-emerald-200 p-4 rounded-xl flex items-center gap-3 transition-all animate-in fade-in">
          <CheckCircle className="w-5 h-5" />
          <span className="font-semibold">{successMsg}</span>
        </div>
      )}

      {/* OCR Feedback Banner */}
      {scanStatus && (
        <div className={`p-4 rounded-xl flex items-center gap-3 transition-all ${
          isScanning ? 'bg-blue-50 text-blue-700 border border-blue-200' : 
          scanError ? 'bg-red-50 text-red-700 border border-red-200' : 
          'bg-emerald-50 text-emerald-700 border border-emerald-200'
        }`}>
          {isScanning ? (
            <Loader2 className="w-5 h-5 animate-spin" />
          ) : scanError ? (
            <AlertCircle className="w-5 h-5" />
          ) : (
            <CheckCircle className="w-5 h-5" />
          )}
          <span className="font-medium text-sm">{scanStatus}</span>
        </div>
      )}

      <form onSubmit={handleSubmit} className="bg-white p-6 rounded-2xl shadow-sm border border-slate-200 space-y-5 relative">
        
        {/* Disable overlay during scan to prevent premature submissions */}
        {isScanning && (
          <div className="absolute inset-0 z-10 bg-white/50 rounded-2xl cursor-wait" />
        )}

        <div>
           <label className="block text-sm font-medium text-slate-700 mb-2">Upload Receipt (Triggers Scanner)</label>
           <div className={`border-2 border-dashed rounded-xl p-8 flex flex-col items-center justify-center transition-colors relative cursor-pointer ${
             isScanning ? 'border-blue-400 bg-blue-50' : 'border-slate-300 hover:bg-slate-50 bg-slate-50/50'
           }`}>
             <input 
               type="file" 
               accept="image/*,application/pdf"
               onChange={handleFileChange}
               disabled={isScanning}
               className="absolute inset-0 w-full h-full opacity-0 cursor-pointer disabled:cursor-wait"
             />
             <UploadCloud className={`w-10 h-10 mb-3 ${isScanning ? 'text-blue-500 animate-bounce' : 'text-slate-400'}`} />
             <p className="text-sm text-slate-800 font-bold mb-1">
               {isScanning ? 'Analyzing Image...' : 'Click or Drag receipt image'}
             </p>
             <p className="text-xs text-slate-500">JPG, PNG format recommended for OCR scanning</p>
           </div>
        </div>

        {file && (
          <div className="border border-slate-200 rounded-lg p-4 bg-slate-50/50 flex flex-col md:flex-row gap-6 items-start">
            {file.type.startsWith("image/") && (
              <div className="relative rounded-lg overflow-hidden border border-slate-200 bg-white shrink-0 w-32 h-32 flex items-center justify-center">
                <img 
                  src={URL.createObjectURL(file)} 
                  alt="Receipt Preview" 
                  className="max-w-full max-h-full object-contain p-1"
                />
              </div>
            )}
            <div className="flex-1 w-full">
              <div className="flex items-center gap-2 mb-2">
                <FileText className="w-4 h-4 text-blue-500" />
                <p className="text-sm font-bold text-slate-700 truncate">{file.name}</p>
              </div>
              <p className="text-xs text-slate-500 mb-3">{(file.size / 1024).toFixed(1)} KB • {file.type}</p>
            </div>
          </div>
        )}

        <div className="grid grid-cols-1 md:grid-cols-2 gap-5 pt-4 border-t border-slate-100">
          <div className="md:col-span-2">
            <label className="block text-sm font-medium text-slate-700 mb-1">Expense Title / Vendor</label>
            <input 
              type="text" 
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              className="w-full px-4 py-2 border border-slate-300 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none transition-all"
              placeholder="e.g. Starbucks, Uber"
            />
          </div>

          <div className="flex gap-3">
            <div className="flex-1">
              <label className="block text-sm font-medium text-slate-700 mb-1">Amount</label>
              <input 
                type="number" 
                step="0.01"
                value={amount}
                onChange={(e) => setAmount(e.target.value)}
                className="w-full px-4 py-2 border border-slate-300 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none transition-all bg-yellow-50/50"
                placeholder="0.00"
              />
            </div>
            
            <div className="w-1/3 shrink-0">
              <label className="block text-sm font-medium text-slate-700 mb-1">Currency</label>
              <select
                value={currency}
                onChange={(e) => setCurrency(e.target.value)}
                className="w-full px-4 py-2 border border-slate-300 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none bg-white transition-all font-bold text-slate-700"
              >
                <option value="" disabled>Select</option>
                <option value="USD">USD ($)</option>
                <option value="EUR">EUR (€)</option>
                <option value="GBP">GBP (£)</option>
                <option value="INR">INR (₹)</option>
                <option value="CAD">CAD ($)</option>
                <option value="AUD">AUD ($)</option>
                <option value="JPY">JPY (¥)</option>
                <option value="CNY">CNY (¥)</option>
              </select>
            </div>
          </div>

          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Date</label>
            <input 
              type="text" 
              value={date}
              onChange={(e) => setDate(e.target.value)}
              className="w-full px-4 py-2 border border-slate-300 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none transition-all"
              placeholder="DD/MM/YYYY"
            />
          </div>

          <div className="md:col-span-2">
            <label className="block text-sm font-medium text-slate-700 mb-1">Category</label>
            <select 
              value={category}
              onChange={(e) => setCategory(e.target.value)}
              className="w-full px-4 py-2 border border-slate-300 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none bg-white"
            >
              <option value="" disabled>Select a category</option>
              <option value="Travel">Travel</option>
              <option value="Food">Food & Dining</option>
              <option value="Office">Office Supplies</option>
              <option value="Other">Other / Miscellaneous</option>
            </select>
          </div>
        </div>

        <div className="pt-6">
          <button 
            type="submit" 
            disabled={isScanning}
            className="w-full py-3 px-4 bg-blue-600 hover:bg-blue-700 disabled:bg-blue-300 text-white font-bold rounded-lg shadow-sm transition-colors text-center flex items-center justify-center gap-2"
          >
            {isScanning ? <Loader2 className="w-5 h-5 animate-spin" /> : <CheckCircle className="w-5 h-5" />}
            {isScanning ? 'Wait for Scanner...' : 'Submit Verification Request'}
          </button>
        </div>
      </form>
    </div>
  );
}
