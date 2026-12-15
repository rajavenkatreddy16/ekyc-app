import React from 'react';
import { useForm } from 'react-hook-form';
import { useNavigate } from 'react-router-dom';
import { useVerification } from '../context/VerificationContext';
import { initiateVerification } from '../services/verificationService';
import { useToast } from '../components/ToastProvider';

const CustomerDetails = () => {
  const { register, handleSubmit, formState: { errors } } = useForm();
  const navigate = useNavigate();
  const { customer, setCustomer, setVerificationId } = useVerification();

  const toast = useToast();

  const onSubmit = async (data) => {
    try {
      setCustomer({ fullName: data.name, mobileNumber: data.mobile, documentType: data.documentType });
      const payload = { fullName: data.name, mobileNumber: data.mobile, documentType: data.documentType };
      const res = await initiateVerification(payload);
      if (res && res.verificationId) {
        setVerificationId(res.verificationId);
        toast.show(res.message || 'OTP generated', 'success');
        navigate('/verify-otp');
      } else {
        toast.show('Unexpected response from server', 'danger');
      }
    } catch (err) {
      toast.show(err.message || 'Failed to start verification', 'danger');
    }
  };

  return (
    <div>
      <h5>Step 1 — Customer Details</h5>
      <form onSubmit={handleSubmit(onSubmit)} className="mt-3">
        <div className="mb-3">
          <label className="form-label">Full Name</label>
          <input defaultValue={customer.fullName} {...register('name', { required: 'Name is required' })} className="form-control" />
          {errors.name && <div className="text-danger small">{errors.name.message}</div>}
        </div>

        <div className="mb-3">
          <label className="form-label">Mobile Number</label>
          <input defaultValue={customer.mobileNumber} {...register('mobile', { required: 'Mobile is required', pattern: { value: /^[0-9]{10}$/, message: 'Mobile must be 10 digits' } })} className="form-control" />
          {errors.mobile && <div className="text-danger small">{errors.mobile.message}</div>}
        </div>

        <div className="mb-3">
          <label className="form-label">Document Type</label>
          <select defaultValue={customer.documentType} {...register('documentType')} className="form-select">
            <option value="AADHAAR">Aadhaar</option>
            <option value="PASSPORT">Passport</option>
            <option value="DRIVING_LICENSE">Driving License</option>
            <option value="PAN_CARD">PAN Card</option>
          </select>
        </div>

        <div className="d-flex justify-content-end">
          <button className="btn btn-primary">Continue</button>
        </div>
      </form>
    </div>
  );
};

export default CustomerDetails;
