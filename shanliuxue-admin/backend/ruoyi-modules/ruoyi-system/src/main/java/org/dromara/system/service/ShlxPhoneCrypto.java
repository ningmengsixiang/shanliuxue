package org.dromara.system.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

/**
 * 后台账号手机号加密工具（I1-04 / D-09）。
 *
 * <p>phone_cipher = 12 字节随机 IV + AES-256-GCM 密文（含 128bit tag），整体写入 VARBINARY；
 * phone_hash = HMAC-SHA256(手机号) 的 64 位小写 hex；phone_mask = 3+4 掩码（如 138****2277）。
 * 明文手机号不写 sys_user.phonenumber、不写日志。</p>
 */
@Component
public class ShlxPhoneCrypto {

    private static final int IV_LENGTH = 12;
    private static final int TAG_BITS = 128;
    private static final String HMAC_ALGORITHM = "HmacSHA256";

    private final byte[] aesKey;
    private final byte[] hmacKey;
    private final SecureRandom secureRandom = new SecureRandom();

    public ShlxPhoneCrypto(@Value("${shlx.phone-crypto.key:}") String base64Key) {
        if (base64Key == null || base64Key.isBlank()) {
            throw new IllegalStateException("shlx.phone-crypto.key 未配置");
        }
        this.aesKey = Base64.getDecoder().decode(base64Key.trim());
        if (this.aesKey.length != 32) {
            throw new IllegalStateException("shlx.phone-crypto.key 必须为 32 字节的 Base64 字符串");
        }
        this.hmacKey = sha256(("shlx-phone-hmac:" + base64Key.trim()).getBytes(StandardCharsets.UTF_8));
    }

    /** AES-256-GCM 加密：返回 [IV(12) | ciphertext+tag]。 */
    public byte[] encrypt(String phone) {
        try {
            byte[] iv = new byte[IV_LENGTH];
            secureRandom.nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(aesKey, "AES"), new GCMParameterSpec(TAG_BITS, iv));
            byte[] cipherText = cipher.doFinal(phone.getBytes(StandardCharsets.UTF_8));
            byte[] out = new byte[iv.length + cipherText.length];
            System.arraycopy(iv, 0, out, 0, iv.length);
            System.arraycopy(cipherText, 0, out, iv.length, cipherText.length);
            return out;
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("手机号加密失败", e);
        }
    }

    /** 解密 phone_cipher；数据不是本工具产出时抛 IllegalStateException。 */
    public String decrypt(byte[] payload) {
        if (payload == null || payload.length <= IV_LENGTH) {
            throw new IllegalStateException("手机号密文为空或格式错误");
        }
        try {
            byte[] iv = new byte[IV_LENGTH];
            System.arraycopy(payload, 0, iv, 0, IV_LENGTH);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(aesKey, "AES"), new GCMParameterSpec(TAG_BITS, iv));
            return new String(cipher.doFinal(payload, IV_LENGTH, payload.length - IV_LENGTH), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("手机号解密失败", e);
        }
    }

    /** HMAC-SHA256 指纹（64 位小写 hex）。 */
    public String hmac(String phone) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(hmacKey, HMAC_ALGORITHM));
            return HexFormat.of().formatHex(mac.doFinal(phone.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("手机号指纹计算失败", e);
        }
    }

    /** 掩码：>=7 位保留前 3 后 4（如 138****2277）；不足 7 位整体打码；不超过 20 字符。 */
    public String mask(String phone) {
        if (phone == null || phone.isBlank()) {
            return null;
        }
        String value = phone.trim();
        String masked;
        if (value.length() >= 7) {
            masked = value.substring(0, 3) + "****" + value.substring(value.length() - 4);
        } else {
            masked = "***";
        }
        return masked.length() > 20 ? masked.substring(0, 20) : masked;
    }

    private static byte[] sha256(byte[] input) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(input);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("SHA-256 不可用", e);
        }
    }
}