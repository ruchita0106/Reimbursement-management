// src/api.js

const BASE_URL = "http://localhost:8080"; // backend URL
const API_KEY = "MY_SECRET_123";      // your generated API key

// Generic GET request
export async function get(endpoint) {
  const response = await fetch(`${BASE_URL}${endpoint}`, {
    method: "GET",
    headers: {
      "Content-Type": "application/json",
      "X-API-KEY": API_KEY,
    },
  });

  if (!response.ok) {
    const text = await response.text();
    throw new Error(text || "Error fetching data");
  }

  return response.json();
}

// Generic POST request
export async function post(endpoint, data) {
  const response = await fetch(`${BASE_URL}${endpoint}`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      "X-API-KEY": API_KEY,
    },
    body: JSON.stringify(data),
  });

  if (!response.ok) {
    const text = await response.text();
    throw new Error(text || "Error posting data");
  }

  return response.json();
}
