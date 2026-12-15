import React from 'react';
import { useLocation } from 'react-router-dom';
import { useVerification } from '../context/VerificationContext';

const steps = [
  { key: '/', label: 'Customer' },
  { key: '/verify-otp', label: 'OTP' },
  { key: '/document-capture', label: 'Doc Front' },
  { key: '/document-back', label: 'Doc Back' },
  { key: '/ocr-review', label: 'OCR' },
  { key: '/selfie', label: 'Selfie' },
  { key: '/face-verification', label: 'Face' },
  { key: '/result', label: 'Result' },
];

const ProgressBar = () => {
  const location = useLocation();
  const { customer, otpVerified, frontImageFile, backImageFile, ocrData, selfieFile, faceMatchScore } = useVerification();

  const isCompleted = (step) => {
    switch (step) {
      case '/':
        return !!(customer && (customer.fullName || customer.fullname) && (customer.mobileNumber || customer.mobile));
      case '/verify-otp':
        return otpVerified;
      case '/document-capture':
        return !!frontImageFile;
      case '/document-back':
        return !!backImageFile || (customer && (customer.documentType === 'PAN_CARD' || customer.documentType === 'PASSPORT'));
      case '/ocr-review':
        return !!ocrData;
      case '/selfie':
        return !!selfieFile;
      case '/face-verification':
        return !!faceMatchScore;
      default:
        return false;
    }
  };

  return (
    <div className="mb-3">
      <div className="d-flex justify-content-between align-items-center mb-2">
        {steps.map((s, idx) => (
          <div key={s.key} className="text-center" style={{flex:1}}>
            <div className={`badge ${location.pathname === s.key ? 'bg-primary' : isCompleted(s.key) ? 'bg-success' : 'bg-light text-muted'}`}>{idx+1}</div>
            <div className="step-label">{s.label}</div>
          </div>
        ))}
      </div>
      <div className="progress" style={{height:8}}>
        <div className="progress-bar bg-primary" role="progressbar" style={{width: `${(steps.findIndex(s=>s.key===location.pathname)+1)/steps.length*100}%`}} />
      </div>
    </div>
  );
};

export default ProgressBar;
