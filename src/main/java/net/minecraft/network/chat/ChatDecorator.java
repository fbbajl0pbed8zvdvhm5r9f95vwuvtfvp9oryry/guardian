package net.minecraft.network.chat;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerPlayer;

@FunctionalInterface
public interface ChatDecorator {
    ChatDecorator PLAIN = (serverPlayer, component) -> {
        return CompletableFuture.completedFuture(component);
    };

    CompletableFuture<Component> decorate(@Nullable ServerPlayer var1, Component var2);

    default CompletableFuture<PlayerChatMessage> decorate(@Nullable ServerPlayer serverPlayer, PlayerChatMessage playerChatMessage) {
        if (playerChatMessage.signedContent().isDecorated()) {
            return CompletableFuture.completedFuture(playerChatMessage);
        } else {
            CompletableFuture var10000 = this.decorate(serverPlayer, playerChatMessage.serverContent());
            Objects.requireNonNull(playerChatMessage);
            return var10000.thenApply(playerChatMessage::withUnsignedContent);
        }
    }

    static PlayerChatMessage attachIfNotDecorated(PlayerChatMessage playerChatMessage, Component component) {
        return !playerChatMessage.signedContent().isDecorated() ? playerChatMessage.withUnsignedContent(component) : playerChatMessage;
    }
}

