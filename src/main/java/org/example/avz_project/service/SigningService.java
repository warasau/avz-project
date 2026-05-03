package org.example.avz_project.service;

import org.apache.tomcat.Jar;
import org.example.avz_project.config.SignatureKeyProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.Signature;
import java.util.Base64;

@Service
public class SigningService {

    private final SignatureKeyProvider keyProvider;
    private final JsonCanonicalizer jsonCanonicalizer;

    @Value("${signature.algorithm:SHA256withRSA}")
    private String signatureAlgorithm;

    public SigningService(SignatureKeyProvider keyProvider, JsonCanonicalizer jsonCanonicalizer) {
        this.keyProvider = keyProvider;
        this.jsonCanonicalizer = jsonCanonicalizer;
    }

    public String signPayload(Object payload) {
        try {
            byte[] canonicalBytes = jsonCanonicalizer.canonicalize(payload);

            Signature signature = Signature.getInstance(signatureAlgorithm);
            signature.initSign(keyProvider.getPrivateKey());

            signature.update(canonicalBytes);
            byte[] signatureBytes = signature.sign();

            return Base64.getEncoder().encodeToString(signatureBytes);

        } catch (Exception e) {
            throw new RuntimeException("Error: Failed to sign payload", e);
        }
    }

    public byte[] signRawBytes(byte[] data) {
        try {
            Signature signature = Signature.getInstance(signatureAlgorithm);
            signature.initSign(keyProvider.getPrivateKey());
            signature.update(data);
            return signature.sign();
        } catch (Exception e) {
            throw new RuntimeException("Failed to sign raw bytes", e);
        }
    }

    public boolean verifyPayload(Object payload, String base64Signature) {
        try {
            byte[] canonicalBytes = jsonCanonicalizer.canonicalize(payload);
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