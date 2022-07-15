package net.minecraft.commands;

import net.minecraft.commands.arguments.ArgumentSignatures;
import net.minecraft.network.chat.LastSeenMessages;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.MessageSigner;
import net.minecraft.network.chat.SignedMessageChain;

public interface CommandSigningContext {
    static CommandSigningContext anonymous() {
        final MessageSigner messageSigner = MessageSigner.system();
        return new CommandSigningContext() {
            public SignedArgument getArgument(String string) {
                return CommandSigningContext.SignedArgument.UNSIGNED;
            }

            public MessageSigner argumentSigner() {
                return messageSigner;
            }

            public SignedMessageChain.Decoder decoder() {
                return SignedMessageChain.Decoder.UNSIGNED;
            }
        };
    }

    SignedArgument getArgument(String var1);

    MessageSigner argumentSigner();

    SignedMessageChain.Decoder decoder();

    public static record SignedArguments(SignedMessageChain.Decoder decoder, MessageSigner argumentSigner, ArgumentSignatures argumentSignatures, boolean signedPreview, LastSeenMessages lastSeenMessages) implements CommandSigningContext {
        public SignedArguments(SignedMessageChain.Decoder decoder, MessageSigner messageSigner, ArgumentSignatures argumentSignatures, boolean bl, LastSeenMessages lastSeenMessages) {
            this.decoder = decoder;
            this.argumentSigner = messageSigner;
            this.argumentSignatures = argumentSignatures;
            this.signedPreview = bl;
            this.lastSeenMessages = lastSeenMessages;
        }

        public SignedArgument getArgument(String string) {
            return new SignedArgument(this.argumentSignatures.get(string), this.signedPreview, this.lastSeenMessages);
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

        public LastSeenMessages lastSeenMessages() {
            return this.lastSeenMessages;
        }
    }

    public static record SignedArgument(MessageSignature signature, boolean signedPreview, LastSeenMessages lastSeenMessages) {
        public static final SignedArgument UNSIGNED;

        public SignedArgument(MessageSignature messageSignature, boolean bl, LastSeenMessages lastSeenMessages) {
            this.signature = messageSignature;
            this.signedPreview = bl;
            this.lastSeenMessages = lastSeenMessages;
        }

        public MessageSignature signature() {
            return this.signature;
        }

        public boolean signedPreview() {
            return this.signedPreview;
        }

        public LastSeenMessages lastSeenMessages() {
            return this.lastSeenMessages;
        }

        static {
            UNSIGNED = new SignedArgument(MessageSignature.EMPTY, false, LastSeenMessages.EMPTY);
        }
    }
}

