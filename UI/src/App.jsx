import React from 'react';
import AppRoutes from './routes/AppRoutes';
import Header from './components/Header';
import { ToastProvider } from './components/ToastProvider';

function App(){
  return (
    <ToastProvider>
      <div className="app-container">
        <Header />
        <AppRoutes />
      </div>
    </ToastProvider>
  );
}

export default App;
