package net.minecraft.network.message;

import java.util.Map;
import org.jspecify.annotations.Nullable;

/**
 * An interface wrapping {@link ArgumentSignatureDataMap}.
 */
public interface SignedCommandArguments {
    /**
     * An empty signed command arguments that always returns {@code null} for
     * {@link #getMessage}.
     */
    SignedCommandArguments EMPTY = new SignedCommandArguments() {
        @Override
        public @Nullable SignedMessage getMessage(String argumentName) {
            return null;
        }
    };

    @Nullable SignedMessage getMessage(String argumentName);

    /**
     * A basic implementation of {@link SignedCommandArguments}.
     */
    record Impl(Map<String, SignedMessage> arguments) implements SignedCommandArguments {
        @Override
        public @Nullable SignedMessage getMessage(String argumentName) {
            return this.arguments.get(argumentName);
        }
    }
}

