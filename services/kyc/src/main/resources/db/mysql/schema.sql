-- MySQL DDL for verification_request table

CREATE DATABASE IF NOT EXISTS ekyc_db;
USE ekyc_db;

CREATE TABLE IF NOT EXISTS verification_request (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  verification_id VARCHAR(100) NOT NULL UNIQUE,
  full_name VARCHAR(255),
  mobile_number VARCHAR(20),
  document_type VARCHAR(50),
  otp VARCHAR(10),
  otp_expires_at DATETIME,
  otp_verified BOOLEAN DEFAULT FALSE,
  document_front_path VARCHAR(500),
  document_back_path VARCHAR(500),
  ocr_name VARCHAR(255),
  ocr_document_number VARCHAR(255),
  ocr_dob VARCHAR(100),
  name_match_score INT,
  selfie_path VARCHAR(500),
  face_match_score INT,
  liveness_score INT,
  status VARCHAR(100),
  created_date DATETIME,
  updated_date DATETIME
);
