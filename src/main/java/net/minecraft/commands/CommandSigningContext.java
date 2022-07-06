package net.minecraft.commands;

import java.time.Instant;
import java.util.UUID;
import net.minecraft.Util;
import net.minecraft.commands.arguments.ArgumentSignatures;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.util.Crypt;

public interface CommandSigningContext {
    CommandSigningContext NONE = (string) -> {
        return MessageSignature.unsigned(Util.NIL_UUID);
    };

    MessageSignature getArgumentSignature(String var1);

    default boolean signedArgumentPreview(String string) {
        return false;
    }

    public static record SignedArguments(UUID sender, Instant timeStamp, ArgumentSignatures argumentSignatures, boolean signedPreview) implements CommandSigningContext {
        public SignedArguments(UUID uUID, Instant instant, ArgumentSignatures argumentSignatures, boolean bl) {
            this.sender = uUID;
            this.timeStamp = instant;
            this.argumentSignatures = argumentSignatures;
            this.signedPreview = bl;
        }

        public MessageSignature getArgumentSignature(String string) {
            Crypt.SaltSignaturePair saltSignaturePair = this.argumentSignatures.get(string);
            return saltSignaturePair != null ? new MessageSignature(this.sender, this.timeStamp, saltSignaturePair) : MessageSignature.unsigned(this.sender);
        }

        public boolean signedArgumentPreview(String string) {
            return this.signedPreview;
        }

        public UUID sender() {
            return this.sender;
        }

        public Instant timeStamp() {
            return this.timeStamp;
        }

        public ArgumentSignatures argumentSignatures() {
            return this.argumentSignatures;
        }

        public boolean signedPreview() {
            return this.signedPreview;
        }
    }
}

