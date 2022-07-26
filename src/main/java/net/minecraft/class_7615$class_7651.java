package net.minecraft;

import net.minecraft.network.message.MessageHeader;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.network.message.MessageVerifier;
import net.minecraft.network.message.SignedMessage;

public class class_7615$class_7651 implements MessageVerifier {
    private final boolean field_39952;

    public class_7615$class_7651(boolean bl) {
        this.field_39952 = bl;
    }

    private MessageVerifier.Status method_45102(MessageSignatureData messageSignatureData) {
        if (!messageSignatureData.isEmpty()) {
            return MessageVerifier.Status.BROKEN_CHAIN;
        } else {
            return this.field_39952 ? MessageVerifier.Status.BROKEN_CHAIN : MessageVerifier.Status.NOT_SECURE;
        }
    }

    @Override
    public MessageVerifier.Status verify(MessageHeader header, MessageSignatureData signature, byte[] bodyDigest) {
        return this.method_45102(signature);
    }

    @Override
    public MessageVerifier.Status verify(SignedMessage message) {
        return this.method_45102(message.headerSignature());
    }
}

