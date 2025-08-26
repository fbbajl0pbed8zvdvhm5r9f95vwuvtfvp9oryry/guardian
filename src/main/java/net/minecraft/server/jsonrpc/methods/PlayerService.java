package net.minecraft.server.jsonrpc.methods;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.jsonrpc.api.PlayerDto;
import net.minecraft.server.jsonrpc.internalapi.MinecraftApi;
import net.minecraft.server.level.ServerPlayer;

public class PlayerService {
    private static final MutableComponent DEFAULT_KICK_MESSAGE = Component.translatable("multiplayer.disconnect.kicked");

    public static List<PlayerDto> get(MinecraftApi minecraftApi) {
        return minecraftApi.playerListService().getPlayers().stream().map(PlayerDto::from).toList();
    }

    public static List<PlayerDto> kick(MinecraftApi minecraftApi, PlayerService.KickDto kickDto, ClientInfo clientInfo) {
        List<PlayerDto> list = new ArrayList<>();

        for (PlayerDto playerDto : kickDto.players()) {
            ServerPlayer serverPlayer = getServerPlayer(minecraftApi, playerDto);
            if (serverPlayer != null) {
                minecraftApi.playerListService().remove(serverPlayer, clientInfo);
                Component component;
                if (kickDto.message().isPresent() && (kickDto.message().get().literal().isPresent() || kickDto.message().get().translatable().isPresent())) {
                    Message message = kickDto.message().get();
                    if (message.translatable().isPresent()) {
                        if (message.translatableParams().isPresent() && !message.translatableParams().get().isEmpty()) {
                            component = Component.translatable(message.translatable().get(), message.translatableParams().get().toArray());
                        } else {
                            component = Component.translatable(message.translatable().get());
                        }
                    } else {
                        component = message.literal().map(Component::literal).orElse(DEFAULT_KICK_MESSAGE);
                    }
                } else {
                    component = DEFAULT_KICK_MESSAGE;
                }

                serverPlayer.connection.disconnect(component);
                list.add(playerDto);
            }
        }

        return list;
    }

    @Nullable
    private static ServerPlayer getServerPlayer(MinecraftApi minecraftApi, PlayerDto playerDto) {
        if (playerDto.id().isPresent()) {
            return minecraftApi.playerListService().getPlayer(playerDto.id().get());
        } else {
            return playerDto.name().isPresent() ? minecraftApi.playerListService().getPlayerByName(playerDto.name().get()) : null;
        }
    }

    public record KickDto(List<PlayerDto> players, Optional<Message> message) {
        public static final Codec<PlayerService.KickDto> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    PlayerDto.CODEC.codec().listOf().fieldOf("players").forGetter(PlayerService.KickDto::players),
                    Message.CODEC.optionalFieldOf("message").forGetter(PlayerService.KickDto::message)
                )
                .apply(instance, PlayerService.KickDto::new)
        );
    }
}

