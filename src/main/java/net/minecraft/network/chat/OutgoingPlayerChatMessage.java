package net.minecraft.network.chat;

import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.game.ClientboundPlayerChatHeaderPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerChatPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;

public interface OutgoingPlayerChatMessage {
    Component serverContent();

    void sendToPlayer(ServerPlayer player, boolean shouldFilter, ChatType.Bound boundChatType);

    void sendHeadersToRemainingPlayers(PlayerList playerList);

    static OutgoingPlayerChatMessage create(PlayerChatMessage message) {
        return message.signer().isSystem() ? new OutgoingPlayerChatMessage.NotTracked(message) : new OutgoingPlayerChatMessage.Tracked(message);
    }

    class NotTracked implements OutgoingPlayerChatMessage {
        private final PlayerChatMessage message;

        public NotTracked(PlayerChatMessage message) {
            this.message = message;
        }

        @Override
        public Component serverContent() {
            return this.message.serverContent();
        }

        @Override
        public void sendToPlayer(ServerPlayer player, boolean shouldFilter, ChatType.Bound boundChatType) {
            PlayerChatMessage playerChatMessage = this.message.filter(shouldFilter);
            if (!playerChatMessage.isFullyFiltered()) {
                RegistryAccess registryAccess = player.level.registryAccess();
                ChatType.BoundNetwork boundNetwork = boundChatType.toNetwork(registryAccess);
                player.connection.send(new ClientboundPlayerChatPacket(playerChatMessage, boundNetwork));
                player.connection.addPendingMessage(playerChatMessage);
            }
        }

        @Override
        public void sendHeadersToRemainingPlayers(PlayerList playerList) {
        }
    }

    class Tracked implements OutgoingPlayerChatMessage {
        private final PlayerChatMessage message;
        private final Set<ServerPlayer> playersWithFullMessage = Sets.newIdentityHashSet();

        public Tracked(PlayerChatMessage message) {
            this.message = message;
        }

        @Override
        public Component serverContent() {
            return this.message.serverContent();
        }

        @Override
        public void sendToPlayer(ServerPlayer player, boolean shouldFilter, ChatType.Bound boundChatType) {
            PlayerChatMessage playerChatMessage = this.message.filter(shouldFilter);
            if (!playerChatMessage.isFullyFiltered()) {
                this.playersWithFullMessage.add(player);
                RegistryAccess registryAccess = player.level.registryAccess();
                ChatType.BoundNetwork boundNetwork = boundChatType.toNetwork(registryAccess);
                player.connection
                    .send(
                        new ClientboundPlayerChatPacket(playerChatMessage, boundNetwork),
                        PacketSendListener.exceptionallySend(() -> new ClientboundPlayerChatHeaderPacket(this.message))
                    );
                player.connection.addPendingMessage(playerChatMessage);
            }
        }

        @Override
        public void sendHeadersToRemainingPlayers(PlayerList playerList) {
            playerList.broadcastMessageHeader(this.message, this.playersWithFullMessage);
        }
    }
}

