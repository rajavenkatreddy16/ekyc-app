import React, { useRef, useState } from 'react';
import Webcam from 'react-webcam';

const videoConstraints = {
  width: 1280,
  height: 720,
  facingMode: 'user'
};

const CameraCapture = ({ onCapture, captureLabel='Capture', retakeLabel='Retake' }) => {
  const webcamRef = useRef(null);
  const [image, setImage] = useState(null);

  const handleCapture = () => {
    const img = webcamRef.current.getScreenshot();
    setImage(img);
    onCapture && onCapture(img);
  };

  const handleRetake = () => {
    setImage(null);
    onCapture && onCapture(null);
  };

  return (
    <div className="camera-wrap">
      {!image ? (
        <Webcam audio={false} ref={webcamRef} screenshotFormat="image/jpeg" videoConstraints={videoConstraints} />
      ) : (
        <img src={image} alt="preview" className="preview-img" />
      )}

      <div>
        {!image ? (
          <button className="btn btn-primary me-2" onClick={handleCapture}>{captureLabel}</button>
        ) : (
          <button className="btn btn-secondary me-2" onClick={handleRetake}>{retakeLabel}</button>
        )}
      </div>
    </div>
  );
};

export default CameraCapture;
