package com.fileEncryption.secure_notes_api.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.security.SecureRandom;
import java.util.Base64;

@Service
public class EncryptionService {

    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int GCM_TAG_LENGTH = 128;
    private static final int IV_LENGTH = 12;

    @Value("${secret.key}")
    private String secretKey;

    public String encrypt(String data) {
        try {

            byte[] iv = new byte[IV_LENGTH];
            SecureRandom secureRandom = new SecureRandom();
            secureRandom.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(ALGORITHM);

            SecretKeySpec keySpec =
                    new SecretKeySpec(secretKey.getBytes(), "AES");

            GCMParameterSpec gcmSpec =
                    new GCMParameterSpec(GCM_TAG_LENGTH, iv);

            cipher.init(Cipher.ENCRYPT_MODE, keySpec, gcmSpec);

            byte[] encryptedBytes =
                    cipher.doFinal(data.getBytes());

            ByteBuffer byteBuffer =
                    ByteBuffer.allocate(iv.length + encryptedBytes.length);

            byteBuffer.put(iv);
            byteBuffer.put(encryptedBytes);

            return Base64.getEncoder()
                    .encodeToString(byteBuffer.array());

        } catch (Exception e) {
            throw new RuntimeException("Encryption error", e);
        }
    }

    public String decrypt(String encryptedData) {

        try {

            byte[] decodedBytes =
                    Base64.getDecoder().decode(encryptedData);

            ByteBuffer byteBuffer =
                    ByteBuffer.wrap(decodedBytes);

            byte[] iv = new byte[IV_LENGTH];
            byteBuffer.get(iv);

            byte[] encryptedBytes =
                    new byte[byteBuffer.remaining()];

            byteBuffer.get(encryptedBytes);

            Cipher cipher = Cipher.getInstance(ALGORITHM);

            SecretKeySpec keySpec =
                    new SecretKeySpec(secretKey.getBytes(), "AES");

            GCMParameterSpec gcmSpec =
                    new GCMParameterSpec(GCM_TAG_LENGTH, iv);

            cipher.init(Cipher.DECRYPT_MODE, keySpec, gcmSpec);

            byte[] decryptedBytes =
                    cipher.doFinal(encryptedBytes);

            return new String(decryptedBytes);

        } catch (Exception e) {
            throw new RuntimeException("Decryption error", e);
        }
    }
}