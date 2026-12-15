import React from 'react';
import { Routes, Route, Navigate, useLocation } from 'react-router-dom';
import CustomerDetails from '../pages/CustomerDetails';
import OtpVerification from '../pages/OtpVerification';
import DocumentCapture from '../pages/DocumentCapture';
import DocumentBackCapture from '../pages/DocumentBackCapture';
import OcrReview from '../pages/OcrReview';
import SelfieCapture from '../pages/SelfieCapture';
import FaceVerification from '../pages/FaceVerification';
import VerificationResult from '../pages/VerificationResult';
import ProgressBar from '../components/ProgressBar';
import { useVerification } from '../context/VerificationContext';

const Protected = ({ children, check }) => {
  const location = useLocation();
  const ok = check();
  if (!ok) return <Navigate to="/" state={{ from: location }} replace />;
  return children;
};

const AppRoutes = () => {
  const ctx = useVerification();

  return (
    <div>
      <ProgressBar />
      <Routes>
        <Route path="/" element={<CustomerDetails />} />

        <Route path="/verify-otp" element={
          <Protected check={() => !!(ctx.verificationId)}>
            <OtpVerification />
          </Protected>
        } />

        <Route path="/document-capture" element={
          <Protected check={() => ctx.otpVerified}>
            <DocumentCapture />
          </Protected>
        } />

        <Route path="/document-back" element={
          <Protected check={() => ctx.otpVerified && (ctx.customer.documentType === 'AADHAAR' || ctx.customer.documentType === 'DRIVING_LICENSE')}>
            <DocumentBackCapture />
          </Protected>
        } />

        <Route path="/ocr-review" element={
          <Protected check={() => !!ctx.frontImageFile}>
            <OcrReview />
          </Protected>
        } />

        <Route path="/selfie" element={
          <Protected check={() => !!ctx.ocrData}>
            <SelfieCapture />
          </Protected>
        } />

        <Route path="/face-verification" element={
          <Protected check={() => !!ctx.selfieFile}>
            <FaceVerification />
          </Protected>
        } />

        <Route path="/result" element={
          <Protected check={() => !!ctx.verificationResult || !!ctx.faceMatchScore}>
            <VerificationResult />
          </Protected>
        } />

        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </div>
  );
};

export default AppRoutes;
