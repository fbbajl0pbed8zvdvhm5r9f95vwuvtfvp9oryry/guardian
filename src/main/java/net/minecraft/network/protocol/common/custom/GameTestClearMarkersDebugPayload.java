package net.minecraft.network.protocol.common.custom;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public final class GameTestClearMarkersDebugPayload extends Record implements CustomPacketPayload {
    public static final ResourceLocation ID = new ResourceLocation("debug/game_test_clear");

    public GameTestClearMarkersDebugPayload(FriendlyByteBuf friendlyByteBuf) {
        this();
    }

    public GameTestClearMarkersDebugPayload() {
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
    }

    public ResourceLocation id() {
        return ID;
    }

    public final String toString() {
        return this.toString<invokedynamic>(this);
    }

    public final int hashCode() {
        return this.hashCode<invokedynamic>(this);
    }

    public final boolean equals(Object object) {
        return this.equals<invokedynamic>(this, object);
    }
}

