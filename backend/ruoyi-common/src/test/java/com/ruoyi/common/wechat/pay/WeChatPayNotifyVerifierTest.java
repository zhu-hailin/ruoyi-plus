package com.ruoyi.common.wechat.pay;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.time.Duration;
import java.util.Base64;
import java.util.HashSet;
import java.util.Set;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.wechat.pay.java.core.RSAPublicKeyConfig;
import com.wechat.pay.java.core.notification.NotificationParser;
import com.wechat.pay.java.service.payments.model.Transaction;

class WeChatPayNotifyVerifierTest
{
    private static final String API_V3_KEY = "0123456789abcdef0123456789abcdef";

    private static final String PUBLIC_KEY_ID = "PUB_KEY_ID_TEST_0001";

    private KeyPair pair;

    private WeChatPayNotifyVerifier verifier;

    private MemoryReplay replay;

    private long now;

    @BeforeEach
    void setUp() throws Exception
    {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        pair = generator.generateKeyPair();
        WeChatPayProperties properties = WeChatPayPropertiesTest.validProperties();
        properties.setPrivateKey(WeChatPayPropertiesTest.pem("PRIVATE KEY", pair.getPrivate().getEncoded()));
        properties.setPublicKey(WeChatPayPropertiesTest.pem("PUBLIC KEY", pair.getPublic().getEncoded()));
        RSAPublicKeyConfig config = properties.toConfig();
        replay = new MemoryReplay();
        now = 1_700_000_000L;
        verifier = new WeChatPayNotifyVerifier(new NotificationParser(config), PUBLIC_KEY_ID, replay, () -> now);
    }

    @Test
    void validSignatureDecryptsTransaction() throws Exception
    {
        String body = signedBody(plaintext(), API_V3_KEY);
        Transaction transaction = verifier.parse(PUBLIC_KEY_ID, Long.toString(now), "header-nonce-1", signatureFor(body, "header-nonce-1"), body,
                Transaction.class);
        assertEquals("P202601010101010000000001", transaction.getOutTradeNo());
        assertEquals(Transaction.TradeStateEnum.SUCCESS, transaction.getTradeState());
        assertEquals(Integer.valueOf(1), transaction.getAmount().getTotal());
    }

    @Test
    void paymentNoticeExposesNotifyId() throws Exception
    {
        String body = signedBody(plaintext(), API_V3_KEY);
        VerifiedPayNotify notify = verifier.parsePayment(PUBLIC_KEY_ID, Long.toString(now), "header-nonce-2", signatureFor(body, "header-nonce-2"), body);
        assertEquals("notice-1", notify.getNotifyId());
        assertEquals("TRANSACTION.SUCCESS", notify.getEventType());
        assertEquals("openid-1", notify.getTransaction().getOpenid());
    }

    @Test
    void badSignatureDoesNotConsumeNonce() throws Exception
    {
        String body = signedBody(plaintext(), API_V3_KEY);
        String nonce = "header-nonce-3";
        String signature = signatureFor(body, nonce);
        String broken = "A" + signature.substring(1);
        assertThrows(WeChatPayNotifyException.class,
                () -> verifier.parse(PUBLIC_KEY_ID, Long.toString(now), nonce, broken, body, Transaction.class));
        Transaction transaction = verifier.parse(PUBLIC_KEY_ID, Long.toString(now), nonce, signature, body, Transaction.class);
        assertEquals("P202601010101010000000001", transaction.getOutTradeNo());
    }

    @Test
    void replayedNonceIsRejected() throws Exception
    {
        String body = signedBody(plaintext(), API_V3_KEY);
        String nonce = "header-nonce-4";
        String signature = signatureFor(body, nonce);
        verifier.parse(PUBLIC_KEY_ID, Long.toString(now), nonce, signature, body, Transaction.class);
        WeChatPayNotifyException error = assertThrows(WeChatPayNotifyException.class,
                () -> verifier.parse(PUBLIC_KEY_ID, Long.toString(now), nonce, signature, body, Transaction.class));
        assertEquals(401, error.getStatus());
    }

    @Test
    void staleTimestampAndSignTestAreRejected() throws Exception
    {
        String body = signedBody(plaintext(), API_V3_KEY);
        WeChatPayNotifyException stale = assertThrows(WeChatPayNotifyException.class,
                () -> verifier.parse(PUBLIC_KEY_ID, Long.toString(now - 600), "header-nonce-5", signatureFor(body, "header-nonce-5"), body,
                        Transaction.class));
        assertEquals(401, stale.getStatus());
        WeChatPayNotifyException probe = assertThrows(WeChatPayNotifyException.class,
                () -> verifier.parse(PUBLIC_KEY_ID, Long.toString(now), "header-nonce-6", "WECHATPAY/SIGNTEST/probe", body, Transaction.class));
        assertEquals(401, probe.getStatus());
    }

    @Test
    void wrongSerialAndWrongKeyAreRejected() throws Exception
    {
        String body = signedBody(plaintext(), API_V3_KEY);
        assertThrows(WeChatPayNotifyException.class,
                () -> verifier.parse("PUB_KEY_ID_OTHER", Long.toString(now), "header-nonce-7", signatureFor(body, "header-nonce-7"), body,
                        Transaction.class));
        String tampered = signedBody(plaintext(), "fedcba9876543210fedcba9876543210");
        WeChatPayNotifyException decrypt = assertThrows(WeChatPayNotifyException.class,
                () -> verifier.parse(PUBLIC_KEY_ID, Long.toString(now), "header-nonce-8", signatureFor(tampered, "header-nonce-8"), tampered,
                        Transaction.class));
        assertEquals(400, decrypt.getStatus());
    }

    private String plaintext()
    {
        return "{\"out_trade_no\":\"P202601010101010000000001\",\"transaction_id\":\"4200000001\",\"trade_state\":\"SUCCESS\","
                + "\"appid\":\"wx-app\",\"mchid\":\"1234567890\",\"success_time\":\"2026-01-01T00:00:00+08:00\","
                + "\"amount\":{\"total\":1,\"currency\":\"CNY\",\"payer_total\":1},\"payer\":{\"openid\":\"openid-1\"}}";
    }

    private String signedBody(String plain, String apiV3Key) throws Exception
    {
        String nonce = "0123456789ab";
        String associated = "transaction";
        String ciphertext = encrypt(plain, apiV3Key, nonce, associated);
        return "{\"id\":\"notice-1\",\"create_time\":\"2026-01-01T00:00:00+08:00\",\"event_type\":\"TRANSACTION.SUCCESS\","
                + "\"resource_type\":\"encrypt-resource\",\"summary\":\"pay\",\"resource\":{\"algorithm\":\"AEAD_AES_256_GCM\","
                + "\"ciphertext\":\"" + ciphertext + "\",\"associated_data\":\"" + associated + "\",\"original_type\":\"transaction\","
                + "\"nonce\":\"" + nonce + "\"}}";
    }

    private String sign(String body, String nonce) throws Exception
    {
        return signMessage(now + "\n" + nonce + "\n" + body + "\n");
    }

    private String signMessage(String message) throws Exception
    {
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initSign(pair.getPrivate());
        signature.update(message.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(signature.sign());
    }

    private String encrypt(String plain, String apiV3Key, String nonce, String associated) throws Exception
    {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(apiV3Key.getBytes(StandardCharsets.UTF_8), "AES"),
                new GCMParameterSpec(128, nonce.getBytes(StandardCharsets.UTF_8)));
        cipher.updateAAD(associated.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8)));
    }

    /**
     * 每个测试里的签名随机串并不相同，这个方法按调用方传入的随机串签名。
     */
    private String signatureFor(String body, String nonce) throws Exception
    {
        return sign(body, nonce);
    }

    private static final class MemoryReplay implements NotifyReplayStore
    {
        private final Set<String> seen = new HashSet<String>();

        @Override
        public boolean rememberNonce(String serialNumber, String nonce, Duration ttl)
        {
            return seen.add(serialNumber + ":" + nonce);
        }
    }
}
