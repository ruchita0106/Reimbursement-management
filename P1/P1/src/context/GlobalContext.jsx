import React, { createContext, useState, useContext } from 'react';

const GlobalContext = createContext();

export const useGlobalContext = () => useContext(GlobalContext);

export const GlobalProvider = ({ children }) => {
  const savedUser = JSON.parse(localStorage.getItem('user')) || null;
  const savedToken = localStorage.getItem('token') || null;
  const [currentUser, setCurrentUser] = useState(savedUser);
  const [token, setToken] = useState(savedToken);

  const [expenses, setExpenses] = useState([
    {
      id: 1,
      employeeName: "Rahul Sharma",
      title: "Client Dinner NYC",
      amount: 450.00,
      category: "Food",
      fileName: "dinner_receipt.pdf",
      status: "pending",
      currentStage: "finance",
      approvals: {
        manager: "approved",
        finance: "pending",
        director: "pending"
      },
      date: new Date().toLocaleDateString()
    },
    {
      id: 2,
      employeeName: "Priya Mehta",
      title: "Annual Software License",
      amount: 2400.00,
      category: "Office",
      fileName: "invoice_adobe.pdf",
      status: "pending",
      currentStage: "manager",
      approvals: {
        manager: "pending",
        finance: "pending",
        director: "pending"
      },
      date: new Date().toLocaleDateString()
    }
  ]);

  const [feedbacks, setFeedbacks] = useState([]);

  return (
    <GlobalContext.Provider value={{ expenses, setExpenses, feedbacks, setFeedbacks, currentUser, setCurrentUser, token, setToken }}>
      {children}
    </GlobalContext.Provider>
  );
};
