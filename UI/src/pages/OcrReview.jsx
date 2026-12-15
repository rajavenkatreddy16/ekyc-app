import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useVerification } from '../context/VerificationContext';
import { processOcr, nameMatch } from '../services/verificationService';
import { useToast } from '../components/ToastProvider';

const OcrReview = () => {
  const { frontImageFile, backImageFile, customer, verificationId, ocrData, setOcrData, nameMatchScore, setNameMatchScore, reset } = useVerification();
  const [loading, setLoading] = useState(true);
  const [ocr, setOcr] = useState(null);
  const [matched, setMatched] = useState(null);
  const navigate = useNavigate();

  const toast = useToast();

  useEffect(() => {
    const run = async () => {
      try {
        setLoading(true);
        const id = verificationId;
        const res = await processOcr(id);
        setOcr(res);
        setOcrData(res);

        // call name match
        const nm = await nameMatch(id);
        if (nm) {
          setNameMatchScore(nm.matchScore || nm.score || 0);
          setMatched(typeof nm.matched === 'boolean' ? nm.matched : (nm.matchScore >= 80));
        }
      } catch (e) {
        toast.show(e.message || 'OCR failed', 'danger');
      } finally {
        setLoading(false);
      }
    };
    run();
  }, []);

  if (loading) return <div className="my-4">Extracting data from document...</div>;

  const isNameMatched = matched ?? false;

  return (
    <div>
      <h5>Step 5 — OCR Review</h5>
      <div className="mt-3">
        <div><strong>Entered Name:</strong> {customer.fullName}</div>
        <div><strong>Extracted Name:</strong> {ocr.name}</div>
        <div><strong>Document Number:</strong> {ocr.documentNumber}</div>
        <div><strong>DOB:</strong> {ocr.dob}</div>

        {isNameMatched ? (
          <div className="mt-2 text-success">✓ Name Match ({nameMatchScore || 0}%)</div>
        ) : (
          <div className="alert alert-danger mt-3">
            <div className="mb-2">Name does not match the entered value. (Score: {nameMatchScore || 0}%)</div>
            <div className="d-flex gap-2">
              <button className="btn btn-outline-secondary" onClick={() => { reset(); navigate('/'); }}>Start New Verification</button>
              {(nameMatchScore || 0) > 70 && (
                <button className="btn btn-warning" onClick={() => { setMatched(true); }}>Accept and Continue</button>
              )}
            </div>
          </div>
        )}

      </div>

      <div className="d-flex justify-content-end mt-3">
        <button className="btn btn-primary" onClick={() => navigate('/selfie')} disabled={!isNameMatched}>Continue</button>
      </div>
    </div>
  );
};

export default OcrReview;
