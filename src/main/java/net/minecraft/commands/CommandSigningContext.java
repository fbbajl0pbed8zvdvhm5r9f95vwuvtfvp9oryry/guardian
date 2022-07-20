package net.minecraft.commands;

import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.network.chat.PlayerChatMessage;

public interface CommandSigningContext {
    CommandSigningContext ANONYMOUS = new CommandSigningContext() {
        @Nullable
        public PlayerChatMessage getArgument(String string) {
            return null;
        }
    };

    @Nullable
    PlayerChatMessage getArgument(String var1);

    public static record SignedArguments(Map<String, PlayerChatMessage> arguments) implements CommandSigningContext {
        public SignedArguments(Map<String, PlayerChatMessage> map) {
            this.arguments = map;
        }

        @Nullable
        public PlayerChatMessage getArgument(String string) {
            return (PlayerChatMessage)this.arguments.get(string);
        }

        public Map<String, PlayerChatMessage> arguments() {
            return this.arguments;
        }
    }
}

