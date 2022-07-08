package net.minecraft.commands;

import net.minecraft.commands.arguments.ArgumentSignatures;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.MessageSigner;
import net.minecraft.network.chat.SignedMessageChain;

public interface CommandSigningContext {
    static CommandSigningContext anonymous() {
        final MessageSigner messageSigner = MessageSigner.system();
        return new CommandSigningContext() {
            public MessageSignature getArgumentSignature(String string) {
                return MessageSignature.EMPTY;
            }

            public MessageSigner argumentSigner() {
                return messageSigner;
            }

            public boolean signedArgumentPreview(String string) {
                return false;
            }

            public SignedMessageChain.Decoder decoder() {
                return SignedMessageChain.Decoder.UNSIGNED;
            }
        };
    }

    MessageSignature getArgumentSignature(String var1);

    MessageSigner argumentSigner();

    SignedMessageChain.Decoder decoder();

    boolean signedArgumentPreview(String var1);

    public static record SignedArguments(SignedMessageChain.Decoder decoder, MessageSigner argumentSigner, ArgumentSignatures argumentSignatures, boolean signedPreview) implements CommandSigningContext {
        public SignedArguments(SignedMessageChain.Decoder decoder, MessageSigner messageSigner, ArgumentSignatures argumentSignatures, boolean bl) {
            this.decoder = decoder;
            this.argumentSigner = messageSigner;
            this.argumentSignatures = argumentSignatures;
            this.signedPreview = bl;
        }

        public MessageSignature getArgumentSignature(String string) {
            return this.argumentSignatures.get(string);
        }

        public boolean signedArgumentPreview(String string) {
            return this.signedPreview;
        }

        public SignedMessageChain.Decoder decoder() {
            return this.decoder;
        }

        public MessageSigner argumentSigner() {
            return this.argumentSigner;
        }

        public ArgumentSignatures argumentSignatures() {
            return this.argumentSignatures;
        }

        public boolean signedPreview() {
            return this.signedPreview;
        }
    }
}

