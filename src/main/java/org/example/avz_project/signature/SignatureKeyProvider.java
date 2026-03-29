package org.example.avz_project.signature;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.ResourceUtils;

import java.io.InputStream;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.cert.Certificate;

@Component
public class SignatureKeyProvider {
    @Value("${signature.key-store-path}")
    private String keyStorePath;

    @Value("${signature.key-store-password}")
    private String keyStorePassword;

    @Value("${signature.key-alias}")
    private String keyAlias;

    @Value("${signature.key-password}")
    private String keyPassword;

    private PrivateKey privateKey;
    private PublicKey publicKey;

    @PostConstruct
    public void init() {
        try {
            KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
            try (InputStream is = ResourceUtils.getURL(keyStorePath).openStream()) {
                keyStore.load(is, keyStorePassword.toCharArray());
            }

            this.privateKey = (PrivateKey) keyStore.getKey(keyAlias, keyPassword.toCharArray());

            Certificate cert = keyStore.getCertificate(keyAlias);
            if (cert != null) this.publicKey = cert.getPublicKey();
            if (this.privateKey == null) throw new IllegalStateException("Error: Private key not found for alias: " + keyAlias);

        } catch (Exception e) {
            throw new RuntimeException("Error: Failed to initialize Signature Key Provider", e);
        }
    }

    public PrivateKey getPrivateKey() {
        return this.privateKey;
    }

    public PublicKey getPublicKey() {
        return this.publicKey;
    }
}