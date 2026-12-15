import React, { createContext, useContext, useState } from 'react';

const VerificationContext = createContext(null);

export const useVerification = () => useContext(VerificationContext);

export const VerificationProvider = ({ children }) => {
  const [verificationId, setVerificationId] = useState(null);
  const [customer, setCustomer] = useState({ fullName: '', mobileNumber: '', documentType: 'AADHAAR' });
  const [otpVerified, setOtpVerified] = useState(false);
  const [frontImageFile, setFrontImageFile] = useState(null);
  const [backImageFile, setBackImageFile] = useState(null);
  const [ocrData, setOcrData] = useState(null);
  const [nameMatchScore, setNameMatchScore] = useState(null);
  const [selfieFile, setSelfieFile] = useState(null);
  const [faceMatchScore, setFaceMatchScore] = useState(null);
  const [livenessScore, setLivenessScore] = useState(null);
  const [verificationResult, setVerificationResult] = useState(null);

  const reset = () => {
    setVerificationId(null);
    setCustomer({ fullName: '', mobileNumber: '', documentType: 'AADHAAR' });
    setOtpVerified(false);
    setFrontImageFile(null);
    setBackImageFile(null);
    setOcrData(null);
    setNameMatchScore(null);
    setSelfieFile(null);
    setFaceMatchScore(null);
    setLivenessScore(null);
    setVerificationResult(null);
  };

  return (
    <VerificationContext.Provider
      value={{
        verificationId,
        setVerificationId,
        customer,
        setCustomer,
        otpVerified,
        setOtpVerified,
        frontImageFile,
        setFrontImageFile,
        backImageFile,
        setBackImageFile,
        ocrData,
        setOcrData,
        nameMatchScore,
        setNameMatchScore,
        selfieFile,
        setSelfieFile,
        faceMatchScore,
        setFaceMatchScore,
        livenessScore,
        setLivenessScore,
        verificationResult,
        setVerificationResult,
        reset,
      }}
    >
      {children}
    </VerificationContext.Provider>
  );
};

export default VerificationContext;
