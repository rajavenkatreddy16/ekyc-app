import React from 'react';

const Header = () => {
  return (
    <div className="d-flex align-items-center mb-3">
      <div className="me-3">
        <div style={{width:48,height:48,borderRadius:8,background:'#0d6efd'}} />
      </div>
      <div>
        <h4 className="mb-0">eKYC Verification Portal</h4>
        <small className="text-muted">Digital Identity & Biometric Verification POC</small>
      </div>
    </div>
  );
};

export default Header;
