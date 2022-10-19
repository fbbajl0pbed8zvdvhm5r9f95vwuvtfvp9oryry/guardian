package net.minecraft.network.chat;

import net.minecraft.server.level.ServerPlayer;

public interface OutgoingChatMessage {
    Component content();

    void sendToPlayer(ServerPlayer var1, boolean var2, ChatType.Bound var3);

    static OutgoingChatMessage create(PlayerChatMessage playerChatMessage) {
        return (OutgoingChatMessage)(playerChatMessage.isSystem() ? new Disguised(playerChatMessage.decoratedContent()) : new Player(playerChatMessage));
    }

    public static record Disguised(Component content) implements OutgoingChatMessage {
        public Disguised(Component component) {
            this.content = component;
        }

        public Component content() {
            return this.content;
        }

        public void sendToPlayer(ServerPlayer serverPlayer, boolean bl, ChatType.Bound bound) {
            serverPlayer.connection.sendDisguisedChatMessage(this.content, bound);
        }
    }

    public static record Player(PlayerChatMessage message) implements OutgoingChatMessage {
        public Player(PlayerChatMessage playerChatMessage) {
            this.message = playerChatMessage;
        }

        public Component content() {
            return this.message.decoratedContent();
        }

        public void sendToPlayer(ServerPlayer serverPlayer, boolean bl, ChatType.Bound bound) {
            PlayerChatMessage playerChatMessage = this.message.filter(bl);
            if (!playerChatMessage.isFullyFiltered()) {
                serverPlayer.connection.sendPlayerChatMessage(playerChatMessage, bound);
            }

        }

        public PlayerChatMessage message() {
            return this.message;
        }
    }
}

