import React from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter } from 'react-router-dom';
import 'bootstrap/dist/css/bootstrap.min.css';
import './index.css';
import App from './App';
import { VerificationProvider } from './context/VerificationContext';

const container = document.getElementById('root');
const root = createRoot(container);

root.render(
  <React.StrictMode>
    <VerificationProvider>
      <BrowserRouter>
        <App />
      </BrowserRouter>
    </VerificationProvider>
  </React.StrictMode>
);
