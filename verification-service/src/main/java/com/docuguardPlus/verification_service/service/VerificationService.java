package com.docuguardPlus.verification_service.service;
import org.springframework.stereotype.Service;
import com.docuguardPlus.verification_service.dto.VerificationRequest;
import com.docuguardPlus.verification_service.dto.VerifyResponse;


import java.io.File;
import java.nio.file.Files;
import java.security.MessageDigest;

@Service
public class VerificationService {

    public VerifyResponse verifyDocument(
            VerificationRequest request
    ) throws Exception {

        File file =
                new File(
                        request.getFilePath()
                );

        String currentHash =
                generateSHA256Hash(file);

        String status =
                currentHash.equals(
                        request.getOriginalHash()
                )
                        ? "VALID"
                        : "TAMPERED";

        return new VerifyResponse(
                request.getDocumentId(),
                status
        );
    }

    private String generateSHA256Hash(
            File file
    ) throws Exception {

        MessageDigest digest =
                MessageDigest.getInstance("SHA-256");

        byte[] fileBytes =
                Files.readAllBytes(
                        file.toPath()
                );

        byte[] hashBytes =
                digest.digest(fileBytes);

        StringBuilder hexString =
                new StringBuilder();

        for (byte b : hashBytes) {

            String hex =
                    Integer.toHexString(
                            0xff & b
                    );

            if (hex.length() == 1) {
                hexString.append('0');
            }

            hexString.append(hex);
        }

        return hexString.toString();
    }
}