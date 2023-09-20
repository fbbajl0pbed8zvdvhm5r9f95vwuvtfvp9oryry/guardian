package net.minecraft.network.protocol.common.custom;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.level.gameevent.PositionSourceType;

public record GameEventListenerDebugPayload(PositionSource listenerPos, int listenerRange) implements CustomPacketPayload {
    public static final ResourceLocation ID = new ResourceLocation("debug/game_event_listeners");

    public GameEventListenerDebugPayload(FriendlyByteBuf buffer) {
        this(PositionSourceType.fromNetwork(buffer), buffer.readVarInt());
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        PositionSourceType.toNetwork(this.listenerPos, buffer);
        buffer.writeVarInt(this.listenerRange);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }
}

