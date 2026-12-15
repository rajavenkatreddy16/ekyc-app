import React from 'react';
import { useVerification } from '../context/VerificationContext';
import { useNavigate } from 'react-router-dom';
import { getVerificationResult } from '../services/verificationService';
import { useEffect } from 'react';
import { useToast } from '../components/ToastProvider';

const VerificationResult = () => {
  const { otpVerified, ocrData, nameMatchScore, faceMatchScore, livenessScore, verificationResult, verificationId, setVerificationResult, reset } = useVerification();
  const navigate = useNavigate();
  const toast = useToast();

  useEffect(() => {
    const run = async () => {
      try {
        if (verificationId) {
          const res = await getVerificationResult(verificationId);
          setVerificationResult(res);
        }
      } catch (e) {
        toast.show(e.message || 'Failed to fetch result', 'danger');
      }
    };
    run();
  }, [verificationId]);
  const downloadReport = () => {
    const payload = {
      otpVerification: otpVerified ? 'PASS' : 'FAIL',
      nameMatch: nameMatchScore != null ? `${nameMatchScore}%` : 'N/A',
      faceMatch: faceMatchScore != null ? `${faceMatchScore}%` : 'N/A',
      liveness: livenessScore != null ? `${livenessScore}%` : 'N/A',
      finalStatus: success ? 'VERIFIED' : 'FAILED',
    };
    const blob = new Blob([JSON.stringify(payload, null, 2)], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = 'ekyc-report.json';
    a.click();
    URL.revokeObjectURL(url);
  };

  const handleRestart = () => {
    reset();
    navigate('/');
  };

  const final = verificationResult || {};
  const success = (final.status && final.status.toUpperCase() === 'VERIFIED') || (!!faceMatchScore && !!livenessScore);

  return (
    <div>
      <h5>Step 8 — Verification Result</h5>

      <div className={success ? 'alert alert-success mt-3' : 'alert alert-danger mt-3'}>
        <h5 className="mb-1">{success ? 'VERIFIED' : 'VERIFICATION FAILED'}</h5>
        <div>Verification ID: <strong>{verificationId || final.verificationId}</strong></div>
        <div>OTP Verification: <strong>{final.otpVerified || otpVerified ? 'PASS' : 'FAIL'}</strong></div>
        <div>Name Match Score: <strong>{final.nameMatchScore || nameMatchScore || 'N/A'}</strong></div>
        <div>Face Match Score: <strong>{final.faceMatchScore || faceMatchScore || 'N/A'}</strong></div>
        <div>Liveness Score: <strong>{final.livenessScore || livenessScore || 'N/A'}</strong></div>
        <div>Final Status: <strong>{final.status || (success ? 'VERIFIED' : 'FAILED')}</strong></div>
      </div>

      <div className="d-flex justify-content-end mt-3">
        <button className="btn btn-outline-secondary me-2" onClick={handleRestart}>Start New Verification</button>
        <button className="btn btn-primary" onClick={downloadReport}>Download Report</button>
      </div>
    </div>
  );
};

export default VerificationResult;
