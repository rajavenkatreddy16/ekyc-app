import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import CameraCapture from '../components/CameraCapture';
import { useVerification } from '../context/VerificationContext';
import { uploadSelfie } from '../services/verificationService';
import { useToast } from '../components/ToastProvider';

function dataURLtoFile(dataurl, filename) {
  const arr = dataurl.split(',');
  const mime = arr[0].match(/:(.*?);/)[1];
  const bstr = atob(arr[1]);
  let n = bstr.length;
  const u8arr = new Uint8Array(n);
  while (n--) {
    u8arr[n] = bstr.charCodeAt(n);
  }
  return new File([u8arr], filename, { type: mime });
}

const SelfieCapture = () => {
  const { setSelfieFile, verificationId, customer } = useVerification();
  const [captured, setCaptured] = useState(null);
  const navigate = useNavigate();

  const toast = useToast();

  const handleCapture = async (dataUrl) => {
    setCaptured(dataUrl);
    const file = dataURLtoFile(dataUrl, 'selfie.jpg');
    setSelfieFile(file);
    try {
      const id = verificationId;
      await uploadSelfie(id, file);
      toast.show('Selfie uploaded', 'success');
    } catch (e) {
      toast.show(e.message || 'Failed to upload selfie', 'danger');
    }
  };

  return (
    <div>
      <h5>Step 6 — Selfie Capture</h5>
      <p className="text-muted">Instructions: Look at camera — Blink once — Remove glasses</p>

      <CameraCapture onCapture={handleCapture} captureLabel="Capture Selfie" retakeLabel="Retake Selfie" />

      <div className="d-flex justify-content-end mt-3">
        <button className="btn btn-primary" onClick={() => navigate('/face-verification')} disabled={!captured}>Continue</button>
      </div>
    </div>
  );
};

export default SelfieCapture;
