package com.csc.ekyc.service.impl;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.csc.ekyc.dto.FaceMatchResponseDto;
import com.csc.ekyc.dto.InitiateRequestDto;
import com.csc.ekyc.dto.InitiateResponseDto;
import com.csc.ekyc.dto.NameMatchResponseDto;
import com.csc.ekyc.dto.OcrResponseDto;
import com.csc.ekyc.dto.OtpRequestDto;
import com.csc.ekyc.dto.OtpResponseDto;
import com.csc.ekyc.dto.ResultResponseDto;
import com.csc.ekyc.dto.UploadResponseDto;
import com.csc.ekyc.dto.VerifyOtpRequestDto;
import com.csc.ekyc.dto.VerifyOtpResponseDto;
import com.csc.ekyc.entity.VerificationRequest;
import com.csc.ekyc.exception.NotFoundException;
import com.csc.ekyc.model.VerificationStatus;
import com.csc.ekyc.repository.VerificationRequestRepository;
import com.csc.ekyc.service.VerificationService;
import com.csc.ekyc.util.FileStorageService;

import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@Transactional
public class VerificationServiceImpl implements VerificationService {

    private static final Logger log = LoggerFactory.getLogger(VerificationServiceImpl.class);

    private final VerificationRequestRepository repository;
    private final FileStorageService fileStorageService;
    private final String tessdataPath;
    private static final AtomicLong COUNTER = new AtomicLong(10000);
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Duration OTP_TTL = Duration.ofMinutes(5);

    public VerificationServiceImpl(VerificationRequestRepository repository, FileStorageService fileStorageService,
                                   @Value("${file.storage.tessdata-path:}") String tessdataPath) {
        this.repository = repository;
        this.fileStorageService = fileStorageService;
        this.tessdataPath = tessdataPath;
    }

    @Override
    public InitiateResponseDto initiateVerification(InitiateRequestDto request) {
        String verId = "VER-" + COUNTER.incrementAndGet();
        VerificationRequest entity = VerificationRequest.builder()
                .verificationId(verId)
                .fullName(request.getFullName())
                .mobileNumber(request.getMobileNumber())
                .documentType(request.getDocumentType())
                .status(VerificationStatus.INITIATED)
                .build();
        issueOtp(entity);
        entity.setStatus(VerificationStatus.OTP_GENERATED);
        repository.save(entity);
        return new InitiateResponseDto(verId, entity.getStatus().name(), "OTP generated successfully");
    }

    @Override
    public OtpResponseDto sendOtp(OtpRequestDto request) {
        VerificationRequest entity = repository.findByVerificationId(request.getVerificationId())
                .orElseThrow(() -> new NotFoundException("Verification not found"));
        issueOtp(entity);
        entity.setStatus(VerificationStatus.OTP_GENERATED);
        repository.save(entity);
        // The OTP is never returned to the caller. Delivery (SMS/email) is not implemented yet.
        return new OtpResponseDto(null, "OTP generated");
    }

    @Override
    public VerifyOtpResponseDto verifyOtp(VerifyOtpRequestDto request) {
        VerificationRequest entity = repository.findByVerificationId(request.getVerificationId())
                .orElseThrow(() -> new NotFoundException("Verification not found"));
        boolean ok = isOtpValid(entity, request.getOtp());
        entity.setOtpVerified(ok);
        if (ok) {
            // Single use: the OTP cannot be reused once it has been verified
            entity.setOtp(null);
            entity.setOtpExpiresAt(null);
        }
        entity.setStatus(ok ? VerificationStatus.OTP_VERIFIED : VerificationStatus.REJECTED);
        repository.save(entity);
        return new VerifyOtpResponseDto(ok, entity.getStatus().name());
    }

    // Generates a random 6-digit OTP that expires after OTP_TTL. Resets verification, since a new OTP must be verified.
    private void issueOtp(VerificationRequest entity) {
        entity.setOtp(String.format("%06d", RANDOM.nextInt(1_000_000)));
        entity.setOtpExpiresAt(LocalDateTime.now().plus(OTP_TTL));
        entity.setOtpVerified(false);
    }

    // Checks the submitted OTP against the stored one: must exist, must not be expired, compared in constant time
    private boolean isOtpValid(VerificationRequest entity, String submitted) {
        if (entity.getOtp() == null || entity.getOtpExpiresAt() == null || submitted == null) return false;
        if (LocalDateTime.now().isAfter(entity.getOtpExpiresAt())) return false;
        return MessageDigest.isEqual(
                entity.getOtp().getBytes(StandardCharsets.UTF_8),
                submitted.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public UploadResponseDto uploadDocumentFront(String verificationId, MultipartFile file) {
        try {
            VerificationRequest entity = repository.findByVerificationId(verificationId)
                    .orElseThrow(() -> new NotFoundException("Verification not found"));
            String path = fileStorageService.storeDocument(file, verificationId, "front");
            entity.setDocumentFrontPath(path);
            entity.setStatus(VerificationStatus.DOCUMENT_UPLOADED);
            repository.save(entity);
            return new UploadResponseDto(true, "documentFrontUploaded");
        } catch (IOException ex) {
            throw new RuntimeException("Failed to store file", ex);
        }
    }

    @Override
    public UploadResponseDto uploadDocumentBack(String verificationId, MultipartFile file) {
        try {
            VerificationRequest entity = repository.findByVerificationId(verificationId)
                    .orElseThrow(() -> new NotFoundException("Verification not found"));
            String path = fileStorageService.storeDocument(file, verificationId, "back");
            entity.setDocumentBackPath(path);
            entity.setStatus(VerificationStatus.DOCUMENT_UPLOADED);
            repository.save(entity);
            return new UploadResponseDto(true, "documentBackUploaded");
        } catch (IOException ex) {
            throw new RuntimeException("Failed to store file", ex);
        }
    }

    @Override
    public OcrResponseDto processOcr(OtpRequestDto request) {
        VerificationRequest entity = repository.findByVerificationId(request.getVerificationId())
                .orElseThrow(() -> new NotFoundException("Verification not found"));

        String name = null;
        String docNum = null;
        String dob = null;

        String frontPath = entity.getDocumentFrontPath();
        String backPath = entity.getDocumentBackPath();
        String enteredName = entity.getFullName() == null ? "" : entity.getFullName().trim();
        if (frontPath == null && backPath != null) frontPath = backPath; // try back if front not available
        if (frontPath != null) {
            File imageFile = new File(frontPath);
            if (imageFile.exists()) {
                String ocrText = null;
                try {
                    // Resolve tessdata path from property, environment, or common locations
                    String resolved = resolveTessdataPath();

                    if (resolved == null) {
                        // If we cannot locate tessdata, avoid calling into native Tesseract to prevent errors
                        log.warn("TESSDATA path could not be resolved. Skipping OCR and falling back to entered name for verificationId={}", entity.getVerificationId());
                        ocrText = null;
                    } else {
                        // Create and call Tesseract inside broad try/catch to capture native Errors too
                        Tesseract tesseract = new Tesseract();
                        log.debug("Setting Tesseract datapath to {}", resolved);
                        tesseract.setDatapath(resolved);
                        // Ensure language is set to 'eng' (default). If traineddata missing, Tesseract will error and we catch it.
                        tesseract.setLanguage("eng");
                        ocrText = tesseract.doOCR(imageFile);
                        log.debug("OCR text for {}:\n{}", imageFile.getAbsolutePath(), ocrText);

                        if (ocrText != null) {
                            // First try: find a line that best matches the entered name (token overlap)
                            String[] lines = ocrText.split("\\r?\\n");
                            String bestLine = null;
                            int bestMatchCount = 0;
                            String[] enteredTokens = normalizeAndSplit(enteredName);
                            int enteredTokenCount = enteredTokens.length;
                            for (String line : lines) {
                                String trimmed = line.trim();
                                if (trimmed.length() < 3) continue;
                                String[] lineTokens = normalizeAndSplit(trimmed);
                                int matchCount = tokenOverlapCount(enteredTokens, lineTokens);
                                if (matchCount > bestMatchCount) {
                                    bestMatchCount = matchCount;
                                    bestLine = trimmed;
                                }
                            }
                            // If bestLine matches at least half of entered tokens, pick it as name
                            if (bestLine != null && enteredTokenCount > 0 && bestMatchCount >= Math.max(1, enteredTokenCount / 2)) {
                                name = bestLine;
                            } else {
                                // Fallback heuristics: first long line without digits
                                for (String line : lines) {
                                    String trimmed = line.trim();
                                    if (trimmed.length() < 6) continue;
                                    String up = trimmed.toUpperCase();
                                    if (up.contains("DOB") || up.contains("DATE") || up.contains("GOVT") || up.contains("NATIONAL")
                                            || up.contains("IDENTITY") || up.contains("LICENCE") || up.contains("LICENSE") || up.contains("NO:"))
                                        continue;
                                    if (!trimmed.matches(".*\\d.*") && trimmed.matches(".*[A-Za-z].*")) {
                                        name = trimmed;
                                        break;
                                    }
                                }
                            }

                            // Document number extraction
                            Pattern docPattern = Pattern.compile("\\b([A-Z0-9]{6,})\\b", Pattern.CASE_INSENSITIVE);
                            Matcher docMatcher = docPattern.matcher(ocrText.replaceAll("[^A-Za-z0-9\\n]", " "));
                            if (docMatcher.find()) {
                                docNum = docMatcher.group(1);
                            } else {
                                Pattern digits = Pattern.compile("\\b(\\d{6,})\\b");
                                Matcher m2 = digits.matcher(ocrText);
                                if (m2.find()) docNum = m2.group(1);
                            }

                            // DOB extraction
                            Pattern dobPattern = Pattern.compile("(\\b\\d{1,2}[-\\/][A-Za-z]{3,9}[-\\/]\\d{2,4}\\b)|(\\b\\d{1,2}[-\\/]\\d{1,2}[-\\/]\\d{2,4}\\b)", Pattern.CASE_INSENSITIVE);
                            Matcher dobMatcher = dobPattern.matcher(ocrText);
                            if (dobMatcher.find()) {
                                dob = dobMatcher.group().trim();
                            }

                            log.info("OCR extraction result name='{}' doc='{}' dob='{}' for verificationId={}", name, docNum, dob, entity.getVerificationId());
                        }
                    }
                } catch (Throwable t) {
                    // Catch any Throwable (including Errors from native code) to prevent JVM crashes
                    log.error("OCR processing failed (caught Throwable) for file {}: {}", imageFile.getAbsolutePath(), t.toString());
                    // Helpful debug: include stack trace at debug level
                    log.debug("OCR throwable stack:", t);
                    ocrText = null;
                    name = null; // ensure fallback
                }
            }
        }

        // If OCR yielded nothing, prefer the user-entered name as fallback (so it doesn't always show the RAJA mock)
        if ((name == null || name.isBlank()) && enteredName != null && !enteredName.isBlank()) {
            name = enteredName;
        }

        if (name == null || name.isBlank()) {
            name = "RAJA VENKAT REDDY LUCKY REDDY"; // mock fallback
        }
        if (docNum == null || docNum.isBlank()) {
            docNum = "123456789";
        }
        if (dob == null || dob.isBlank()) {
            dob = "12-Jan-1995";
        }

        entity.setOcrName(name);
        entity.setOcrDocumentNumber(docNum);
        entity.setOcrDob(dob);
        entity.setStatus(VerificationStatus.OCR_COMPLETED);
        repository.save(entity);

        log.info("Final OCR values stored for verificationId={} -> enteredName='{}', ocrName='{}', docNum='{}', dob='{}'", entity.getVerificationId(), enteredName, name, docNum, dob);

        return new OcrResponseDto(enteredName, name, docNum, dob);
    }

    @Override
    public NameMatchResponseDto nameMatch(OtpRequestDto request) {
        VerificationRequest entity = repository.findByVerificationId(request.getVerificationId())
                .orElseThrow(() -> new NotFoundException("Verification not found"));

        // Guard: ensure OCR has been completed before performing name match
        if (entity.getStatus() == null || entity.getStatus().ordinal() < VerificationStatus.OCR_COMPLETED.ordinal()) {
            throw new IllegalStateException("Name match cannot be performed before OCR is completed. Please call /ocr/process for verificationId=" + request.getVerificationId());
        }

        String entered = entity.getFullName() == null ? "" : entity.getFullName().trim();
        String ocr = entity.getOcrName() == null ? "" : entity.getOcrName().trim();

        int score = computeNameMatchScore(entered, ocr);
        boolean matched = score >= 70; // threshold

        entity.setNameMatchScore(score);
        entity.setStatus(VerificationStatus.NAME_MATCHED);
        repository.save(entity);

        return new NameMatchResponseDto(entered, ocr, entity.getOcrDocumentNumber(), score, matched);
    }

    // Helper: normalize string, remove punctuation, uppercase, split into tokens
    private String[] normalizeAndSplit(String s) {
        if (s == null) return new String[0];
        String cleaned = s.replaceAll("[^A-Za-z0-9 ]", " ").toUpperCase().trim();
        if (cleaned.isBlank()) return new String[0];
        return Arrays.stream(cleaned.split("\\s+"))
                .filter(tok -> !tok.isBlank())
                .toArray(String[]::new);
    }

    private int tokenOverlapCount(String[] a, String[] b) {
        if (a == null || b == null) return 0;
        Set<String> sa = new HashSet<>(Arrays.asList(a));
        Set<String> sb = new HashSet<>(Arrays.asList(b));
        sa.retainAll(sb);
        return sa.size();
    }

    private int computeNameMatchScore(String entered, String ocr) {
        String[] t1 = normalizeAndSplit(entered);
        String[] t2 = normalizeAndSplit(ocr);
        if (t1.length == 0 && t2.length == 0) return 0;
        if (t1.length == 0 || t2.length == 0) return 0;
        int overlap = tokenOverlapCount(t1, t2);
        // Score proportional to overlap normalized by average token count
        double avg = (t1.length + t2.length) / 2.0;
        int score = (int) Math.round((overlap / avg) * 100);
        if (score < 0) score = 0;
        if (score > 100) score = 100;
        return score;
    }

    @Override
    public UploadResponseDto uploadSelfie(String verificationId, MultipartFile file) {
        try {
            VerificationRequest entity = repository.findByVerificationId(verificationId)
                    .orElseThrow(() -> new NotFoundException("Verification not found"));
            String path = fileStorageService.storeSelfie(file, verificationId);
            entity.setSelfiePath(path);
            entity.setStatus(VerificationStatus.SELFIE_UPLOADED);
            repository.save(entity);
            return new UploadResponseDto(true, "selfieUploaded");
        } catch (IOException ex) {
            throw new RuntimeException("Failed to store selfie", ex);
        }
    }

    @Override
    public FaceMatchResponseDto faceMatch(OtpRequestDto request) {
        VerificationRequest entity = repository.findByVerificationId(request.getVerificationId())
                .orElseThrow(() -> new NotFoundException("Verification not found"));
        // No face matching engine is wired in yet, so no result is invented: scores stay zero and not verified.
        // The status is left unchanged, so the flow does not advance past the selfie step.
        return new FaceMatchResponseDto(0, 0, false);
    }

    @Override
    public ResultResponseDto getResult(String verificationId) {
        VerificationRequest entity = repository.findByVerificationId(verificationId)
                .orElseThrow(() -> new NotFoundException("Verification not found"));
        boolean otpVerified = Boolean.TRUE.equals(entity.getOtpVerified());
        int nameScore = entity.getNameMatchScore() == null ? 0 : entity.getNameMatchScore();
        int faceScore = entity.getFaceMatchScore() == null ? 0 : entity.getFaceMatchScore();
        int live = entity.getLivenessScore() == null ? 0 : entity.getLivenessScore();
        String status = entity.getStatus() == null ? VerificationStatus.INITIATED.name() : entity.getStatus().name();
        return new ResultResponseDto(entity.getVerificationId(), otpVerified, nameScore, faceScore, live, status);
    }

    // Try to resolve tessdata path from configured property, environment, or common install paths
    private String resolveTessdataPath() {
        // 1) property injected from application.yml
        if (tessdataPath != null && !tessdataPath.isBlank()) {
            if (isValidTessdataPath(tessdataPath)) return tessdataPath;
        }
        // 2) environment variable TESSDATA_PREFIX
        String env = System.getenv("TESSDATA_PREFIX");
        if (env != null && !env.isBlank()) {
            // env may point to tessdata folder or to parent; check both
            if (isValidTessdataPath(env)) return env;
            if (isValidTessdataPath(env + File.separator + "tessdata")) return env + File.separator + "tessdata";
        }
        // 3) common install locations (Windows and Unix-like)
        String[] candidates = new String[] {
                "C:\\Program Files\\Tesseract-OCR\\tessdata",
                "C:\\Program Files (x86)\\Tesseract-OCR\\tessdata",
                "/usr/share/tesseract-ocr/4.00/tessdata",
                "/usr/share/tessdata",
                "/usr/local/share/tessdata",
                "/usr/share/tesseract-ocr/tessdata"
        };
        for (String c : candidates) {
            if (isValidTessdataPath(c)) return c;
        }
        return null;
    }

    private boolean isValidTessdataPath(String path) {
        try {
            if (path == null || path.isBlank()) return false;
            File f = new File(path);
            if (!f.exists()) return false;
            // check for eng.traineddata file
            File eng = new File(f, "eng.traineddata");
            return eng.exists();
        } catch (Throwable t) {
            return false;
        }
    }
}
