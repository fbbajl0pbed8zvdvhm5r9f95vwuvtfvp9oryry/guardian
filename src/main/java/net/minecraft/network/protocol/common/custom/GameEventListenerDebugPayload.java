package net.minecraft.network.protocol.common.custom;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.level.gameevent.PositionSourceType;

public record GameEventListenerDebugPayload(PositionSource listenerPos, int listenerRange) implements CustomPacketPayload {
    public static final ResourceLocation ID = new ResourceLocation("debug/game_event_listeners");

    public GameEventListenerDebugPayload(FriendlyByteBuf friendlyByteBuf) {
        this(PositionSourceType.fromNetwork(friendlyByteBuf), friendlyByteBuf.readVarInt());
    }

    public GameEventListenerDebugPayload(PositionSource positionSource, int i) {
        this.listenerPos = positionSource;
        this.listenerRange = i;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        PositionSourceType.toNetwork(this.listenerPos, friendlyByteBuf);
        friendlyByteBuf.writeVarInt(this.listenerRange);
    }

    public ResourceLocation id() {
        return ID;
    }

    public PositionSource listenerPos() {
        return this.listenerPos;
    }

    public int listenerRange() {
        return this.listenerRange;
    }
}

