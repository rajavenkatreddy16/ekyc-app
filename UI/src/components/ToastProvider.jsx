import React, { createContext, useContext, useState, useCallback } from 'react';

const ToastContext = createContext(null);

export const useToast = () => useContext(ToastContext);

export const ToastProvider = ({ children }) => {
  const [toasts, setToasts] = useState([]);

  const show = useCallback((message, variant = 'info', ttl = 4000) => {
    const id = Date.now() + Math.random();
    setToasts((t) => [...t, { id, message, variant }]);
    setTimeout(() => {
      setToasts((t) => t.filter(x => x.id !== id));
    }, ttl);
  }, []);

  return (
    <ToastContext.Provider value={{ show }}>
      {children}
      <div style={{position:'fixed', right:20, top:20, zIndex:1050}}>
        {toasts.map(t => (
          <div key={t.id} className={`alert alert-${t.variant} shadow-sm`} role="alert" style={{minWidth:240}}>
            {t.message}
          </div>
        ))}
      </div>
    </ToastContext.Provider>
  );
};

export default ToastProvider;
