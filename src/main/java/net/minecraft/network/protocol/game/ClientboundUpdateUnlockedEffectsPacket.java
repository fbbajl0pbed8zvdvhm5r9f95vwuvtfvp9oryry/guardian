package net.minecraft.network.protocol.game;

import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.level.mines.WorldEffect;

public record ClientboundUpdateUnlockedEffectsPacket(List<WorldEffect> unlockedEffects) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundUpdateUnlockedEffectsPacket> STREAM_CODEC = Packet.codec(
        ClientboundUpdateUnlockedEffectsPacket::write, ClientboundUpdateUnlockedEffectsPacket::new
    );

    private ClientboundUpdateUnlockedEffectsPacket(RegistryFriendlyByteBuf registryFriendlyByteBuf) {
        this(WorldEffect.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(registryFriendlyByteBuf));
    }

    private void write(RegistryFriendlyByteBuf registryFriendlyByteBuf) {
        WorldEffect.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(registryFriendlyByteBuf, this.unlockedEffects);
    }

    @Override
    public PacketType<ClientboundUpdateUnlockedEffectsPacket> type() {
        return GamePacketTypes.CLIENTBOUND_UPDATE_UNLOCKED_EFFECTS;
    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handleUpdateUnlockedEffects(this);
    }
}

