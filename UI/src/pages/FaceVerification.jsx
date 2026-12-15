import React, { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import Loader from '../components/Loader';
import { useVerification } from '../context/VerificationContext';
import { faceMatch } from '../services/verificationService';
import { useToast } from '../components/ToastProvider';

const FaceVerification = () => {
  const { verificationId, setFaceMatchScore, setLivenessScore, setVerificationResult } = useVerification();
  const navigate = useNavigate();

  const toast = useToast();

  useEffect(() => {
    const run = async () => {
      try {
        const id = verificationId;
        const res = await faceMatch(id);
        if (res) {
          setFaceMatchScore(res.faceMatchScore);
          setLivenessScore(res.livenessScore);
          setVerificationResult(res);
          toast.show('Face verification completed', 'success');
          navigate('/result');
        }
      } catch (e) {
        toast.show(e.message || 'Face match failed', 'danger');
      }
    };
    run();
  }, []);

  return (
    <div>
      <h5>Step 7 — Face Verification</h5>
      <Loader text="Verifying face and liveness..." />
    </div>
  );
};

export default FaceVerification;
