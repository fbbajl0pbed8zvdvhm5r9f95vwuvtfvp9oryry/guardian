package net.minecraft.server.dedicated.management.dispatch;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.server.dedicated.management.ManagementConnectionId;
import net.minecraft.server.dedicated.management.RpcKickReason;
import net.minecraft.server.dedicated.management.RpcPlayer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

public class PlayersRpcDispatcher {
    private static final MutableText DEFAULT_KICK_REASON = Text.translatable("multiplayer.disconnect.kicked");

    public static List<RpcPlayer> get(ManagementHandlerDispatcher dispatcher) {
        return dispatcher.getPlayerListHandler().getPlayerList().stream().map(RpcPlayer::of).toList();
    }

    public static List<RpcPlayer> kick(ManagementHandlerDispatcher dispatcher, PlayersRpcDispatcher.RpcEntry players, ManagementConnectionId remote) {
        List<RpcPlayer> list = new ArrayList<>();

        for (RpcPlayer rpcPlayer : players.players()) {
            ServerPlayerEntity serverPlayerEntity = getPlayer(dispatcher, rpcPlayer);
            if (serverPlayerEntity != null) {
                dispatcher.getPlayerListHandler().removePlayer(serverPlayerEntity, remote);
                Text text;
                if (players.message().isPresent() && (players.message().get().literal().isPresent() || players.message().get().translatable().isPresent())) {
                    RpcKickReason rpcKickReason = players.message().get();
                    if (rpcKickReason.translatable().isPresent()) {
                        if (rpcKickReason.translatableParams().isPresent() && !rpcKickReason.translatableParams().get().isEmpty()) {
                            text = Text.translatable(rpcKickReason.translatable().get(), rpcKickReason.translatableParams().get().toArray());
                        } else {
                            text = Text.translatable(rpcKickReason.translatable().get());
                        }
                    } else {
                        text = rpcKickReason.literal().map(Text::literal).orElse(DEFAULT_KICK_REASON);
                    }
                } else {
                    text = DEFAULT_KICK_REASON;
                }

                serverPlayerEntity.networkHandler.disconnect(text);
                list.add(rpcPlayer);
            }
        }

        return list;
    }

    @Nullable
    private static ServerPlayerEntity getPlayer(ManagementHandlerDispatcher dispatcher, RpcPlayer player) {
        if (player.id().isPresent()) {
            return dispatcher.getPlayerListHandler().getPlayer(player.id().get());
        } else {
            return player.name().isPresent() ? dispatcher.getPlayerListHandler().getPlayer(player.name().get()) : null;
        }
    }

    public record RpcEntry(List<RpcPlayer> players, Optional<RpcKickReason> message) {
        public static final Codec<PlayersRpcDispatcher.RpcEntry> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    RpcPlayer.CODEC.codec().listOf().fieldOf("players").forGetter(PlayersRpcDispatcher.RpcEntry::players),
                    RpcKickReason.CODEC.optionalFieldOf("message").forGetter(PlayersRpcDispatcher.RpcEntry::message)
                )
                .apply(instance, PlayersRpcDispatcher.RpcEntry::new)
        );
    }
}

