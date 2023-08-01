package net.minecraft.network.protocol.common.custom;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

public record GameEventDebugPayload(ResourceKey<GameEvent> type, Vec3 pos) implements CustomPacketPayload {
    public static final ResourceLocation ID = new ResourceLocation("debug/game_event");

    public GameEventDebugPayload(FriendlyByteBuf friendlyByteBuf) {
        this(friendlyByteBuf.readResourceKey(Registries.GAME_EVENT), friendlyByteBuf.readVec3());
    }

    public GameEventDebugPayload(ResourceKey<GameEvent> resourceKey, Vec3 vec3) {
        this.type = resourceKey;
        this.pos = vec3;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeResourceKey(this.type);
        friendlyByteBuf.writeVec3(this.pos);
    }

    public ResourceLocation id() {
        return ID;
    }

    public ResourceKey<GameEvent> type() {
        return this.type;
    }

    public Vec3 pos() {
        return this.pos;
    }
}

