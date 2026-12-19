
package com.queuewise;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.ECPrivateKey;
import java.security.interfaces.ECPublicKey;
import java.util.Base64;

public class VapidKeyGenerator {

    public static void main(String[] args) throws Exception {

        KeyPairGenerator generator =
                KeyPairGenerator.getInstance("EC");

        generator.initialize(256);

        KeyPair keyPair = generator.generateKeyPair();

        ECPublicKey publicKey =
                (ECPublicKey) keyPair.getPublic();

        ECPrivateKey privateKey =
                (ECPrivateKey) keyPair.getPrivate();

        byte[] publicBytes = new byte[65];

        publicBytes[0] = 0x04;

        System.arraycopy(
                publicKey.getW().getAffineX().toByteArray(),
                Math.max(0, publicKey.getW().getAffineX().toByteArray().length - 32),
                publicBytes,
                1,
                Math.min(32, publicKey.getW().getAffineX().toByteArray().length)
        );

        System.arraycopy(
                publicKey.getW().getAffineY().toByteArray(),
                Math.max(0, publicKey.getW().getAffineY().toByteArray().length - 32),
                publicBytes,
                33,
                Math.min(32, publicKey.getW().getAffineY().toByteArray().length)
        );

        byte[] privateBytes = privateKey.getS().toByteArray();

        byte[] privateKeyBytes = new byte[32];

        System.arraycopy(
                privateBytes,
                Math.max(0, privateBytes.length - 32),
                privateKeyBytes,
                Math.max(0, 32 - privateBytes.length),
                Math.min(32, privateBytes.length)
        );

        System.out.println("VAPID PUBLIC KEY:");
        System.out.println(
                Base64.getUrlEncoder()
                        .withoutPadding()
                        .encodeToString(publicBytes)
        );

        System.out.println("\nVAPID PRIVATE KEY:");
        System.out.println(
                Base64.getUrlEncoder()
                        .withoutPadding()
                        .encodeToString(privateKeyBytes)
        );
    }
}

