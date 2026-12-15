import React, { useState } from 'react';
import { useForm } from 'react-hook-form';
import { useNavigate } from 'react-router-dom';
import { useVerification } from '../context/VerificationContext';
import { sendOtp, verifyOtp } from '../services/verificationService';
import { useToast } from '../components/ToastProvider';

const OtpVerification = () => {
  const { customer, setOtpVerified, verificationId } = useVerification();
  const { register, handleSubmit, formState: { errors } } = useForm();
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(false);
  const [demoOtp, setDemoOtp] = useState('');
  const navigate = useNavigate();

  const toast = useToast();

  const onSubmit = async (data) => {
    setError(null);
    setLoading(true);
    try {
      const res = await verifyOtp(verificationId, data.otp);
      if (res && res.verified) {
        setOtpVerified(true);
        toast.show('OTP verified', 'success');
        navigate('/document-capture');
      } else {
        setError('OTP not verified');
      }
    } catch (e) {
      setError(e.message || 'Invalid OTP');
    } finally {
      setLoading(false);
    }
  };

  const resend = async () => {
    try {
      const id = verificationId;
      const res = await sendOtp(id);
      toast.show(res.message || 'OTP sent', 'info');
      setDemoOtp(res.otp || '');
    } catch (e) {
      toast.show(e.message || 'Failed to resend OTP', 'danger');
    }
  };

  return (
    <div>
      <h5>Step 2 — OTP Verification</h5>
      <p className="text-muted">Mobile: <strong>{customer.mobileNumber}</strong></p>
      <div className="alert alert-info">Demo OTP : <strong>{demoOtp || '123456'}</strong></div>

      <form onSubmit={handleSubmit(onSubmit)}>
        <div className="mb-3">
          <label className="form-label">Enter OTP</label>
          <input {...register('otp', { required: 'OTP required', pattern: { value: /^[0-9]{6}$/, message: 'OTP must be 6 digits' } })} className="form-control" />
          {errors.otp && <div className="text-danger small">{errors.otp.message}</div>}
        </div>

        {error && <div className="text-danger small mb-2">{error}</div>}

        <div className="d-flex justify-content-between">
          <button type="button" className="btn btn-link" onClick={resend}>Resend OTP</button>
          <button className="btn btn-primary" disabled={loading}>{loading ? 'Verifying...' : 'Verify OTP'}</button>
        </div>
      </form>
    </div>
  );
};

export default OtpVerification;
