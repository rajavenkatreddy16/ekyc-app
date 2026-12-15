import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import CameraCapture from '../components/CameraCapture';
import { useVerification } from '../context/VerificationContext';
import { uploadFrontDocument } from '../services/verificationService';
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

const DocumentCapture = () => {
  const { customer, setFrontImageFile, verificationId } = useVerification();
  const [captured, setCaptured] = useState(null);
  const navigate = useNavigate();

  const toast = useToast();

  const handleCapture = async (dataUrl) => {
    setCaptured(dataUrl);
    const file = dataURLtoFile(dataUrl, 'front.jpg');
    setFrontImageFile(file);
    try {
      const id = customer.verificationId || verificationId;
      await uploadFrontDocument(id, file);
      toast.show('Front document uploaded', 'success');
    } catch (e) {
      toast.show(e.message || 'Failed to upload front image', 'danger');
    }
  };

  const handleContinue = () => {
    if (customer.documentType === 'AADHAAR' || customer.documentType === 'DRIVING_LICENSE') {
      navigate('/document-back');
    } else {
      navigate('/ocr-review');
    }
  };

  return (
    <div>
      <h5>Step 3 — Document Capture (Front)</h5>
      <p className="text-muted">Document Type: <strong>{customer.documentType}</strong></p>

      <CameraCapture onCapture={handleCapture} captureLabel="Capture Front Side" retakeLabel="Retake Front Side" />

      <div className="d-flex justify-content-end mt-3">
        <button className="btn btn-primary" onClick={handleContinue} disabled={!captured}>Continue</button>
      </div>
    </div>
  );
};

export default DocumentCapture;
