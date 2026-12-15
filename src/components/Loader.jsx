import React from 'react';

const Loader = ({ text='Processing...' }) => (
  <div className="d-flex flex-column align-items-center justify-content-center" style={{minHeight:200}}>
    <div className="spinner-border text-primary" role="status">
      <span className="visually-hidden">Loading...</span>
    </div>
    <div className="mt-3 text-muted">{text}</div>
  </div>
);

export default Loader;
