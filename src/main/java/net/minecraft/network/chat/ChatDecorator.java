package net.minecraft.network.chat;

import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.FilteredText;

@FunctionalInterface
public interface ChatDecorator {
    ChatDecorator PLAIN = (serverPlayer, component) -> {
        return CompletableFuture.completedFuture(component);
    };

    CompletableFuture<Component> decorate(@Nullable ServerPlayer var1, Component var2);

    default CompletableFuture<FilteredText<Component>> decorateFiltered(@Nullable ServerPlayer serverPlayer, FilteredText<Component> filteredText) {
        CompletableFuture<Component> completableFuture = this.decorate(serverPlayer, (Component)filteredText.raw());
        if (filteredText.filtered() == null) {
            return completableFuture.thenApply(FilteredText::fullyFiltered);
        } else if (!filteredText.isFiltered()) {
            return completableFuture.thenApply(FilteredText::passThrough);
        } else {
            CompletableFuture<Component> completableFuture2 = this.decorate(serverPlayer, (Component)filteredText.filtered());
            return CompletableFuture.allOf(completableFuture, completableFuture2).thenApply((void_) -> {
                return new FilteredText((Component)completableFuture.join(), (Component)completableFuture2.join());
            });
        }
    }

    static FilteredText<PlayerChatMessage> attachUnsignedDecoration(FilteredText<PlayerChatMessage> filteredText, FilteredText<Component> filteredText2) {
        return filteredText.map((playerChatMessage) -> {
            return playerChatMessage.withUnsignedContent((Component)filteredText2.raw());
        }, (playerChatMessage) -> {
            return filteredText2.filtered() != null ? playerChatMessage.withUnsignedContent((Component)filteredText2.filtered()) : playerChatMessage;
        });
    }
}

