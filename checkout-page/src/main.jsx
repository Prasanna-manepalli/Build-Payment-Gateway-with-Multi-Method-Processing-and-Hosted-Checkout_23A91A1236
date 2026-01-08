import React from 'react';
import ReactDOM from 'react-dom/client';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import Checkout from './pages/Checkout';

ReactDOM.createRoot(document.getElementById('root')).render(
  <BrowserRouter>
    <Routes>
      <Route path="/checkout" element={<Checkout />} />
      {/* Redirect any other path (including "/") to /checkout */}
      <Route
        path="*"
        element={<Navigate to="/checkout?order_id=test123" replace />}
      />
    </Routes>
  </BrowserRouter>
);
