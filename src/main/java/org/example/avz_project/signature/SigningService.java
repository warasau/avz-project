package org.example.avz_project.signature;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.Signature;
import java.util.Base64;

@Service
public class SigningService {

    private final SignatureKeyProvider keyProvider;
    private final CanonicalizationService canonicalizationService;

    @Value("${signature.algorithm:SHA256withRSA}")
    private String signatureAlgorithm;

    public SigningService(SignatureKeyProvider keyProvider, CanonicalizationService canonicalizationService) {
        this.keyProvider = keyProvider;
        this.canonicalizationService = canonicalizationService;
    }

    public String signPayload(Object payload) {
        try {
            byte[] canonicalBytes = canonicalizationService.canonicalize(payload);

            Signature signature = Signature.getInstance(signatureAlgorithm);
            signature.initSign(keyProvider.getPrivateKey());

            signature.update(canonicalBytes);
            byte[] signatureBytes = signature.sign();

            return Base64.getEncoder().encodeToString(signatureBytes);

        } catch (Exception e) {
            throw new RuntimeException("Error: Failed to sign payload", e);
        }
    }

    public boolean verifyPayload(Object payload, String base64Signature) {
        try {
            byte[] canonicalBytes = canonicalizationService.canonicalize(payload);
            byte[] signatureBytes = Base64.getDecoder().decode(base64Signature);

            Signature signature = Signature.getInstance(signatureAlgorithm);
            signature.initVerify(keyProvider.getPublicKey());
            signature.update(canonicalBytes);

            return signature.verify(signatureBytes);
        } catch (Exception e) {
            throw new RuntimeException("Error: Failed to verify signature", e);
        }
    }
}