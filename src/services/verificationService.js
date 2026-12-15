import api from './api';

const unwrap = (res) => {
  // Many backends wrap payload inside a `data` field. Prefer that when present.
  if (!res) return res;
  const payload = res.data ?? res;
  return payload.data ?? payload;
};

export const initiateVerification = (payload) => api.post('/initiate', payload).then(unwrap);

export const sendOtp = (verificationId) => api.post('/send-otp', { verificationId }).then(unwrap);

export const verifyOtp = (verificationId, otp) => api.post('/verify-otp', { verificationId, otp }).then(unwrap);

export const uploadFrontDocument = (verificationId, file) => {
  const fd = new FormData();
  fd.append('verificationId', verificationId);
  fd.append('documentFrontImage', file);
  return api.post('/document/front', fd, { headers: { 'Content-Type': 'multipart/form-data' } }).then(unwrap);
};

export const uploadBackDocument = (verificationId, file) => {
  const fd = new FormData();
  fd.append('verificationId', verificationId);
  fd.append('documentBackImage', file);
  return api.post('/document/back', fd, { headers: { 'Content-Type': 'multipart/form-data' } }).then(unwrap);
};

export const processOcr = (verificationId) => api.post('/ocr/process', { verificationId }).then(unwrap);

export const nameMatch = (verificationId) => api.post('/name-match', { verificationId }).then(unwrap);

export const uploadSelfie = (verificationId, file) => {
  const fd = new FormData();
  fd.append('verificationId', verificationId);
  fd.append('selfieImage', file);
  return api.post('/selfie', fd, { headers: { 'Content-Type': 'multipart/form-data' } }).then(unwrap);
};

export const faceMatch = (verificationId) => api.post('/face-match', { verificationId }).then(unwrap);

export const getVerificationResult = (verificationId) => api.get(`/result/${verificationId}`).then(unwrap);
