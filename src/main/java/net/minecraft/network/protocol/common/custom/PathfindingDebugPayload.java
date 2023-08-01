package net.minecraft.network.protocol.common.custom;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.pathfinder.Path;

public record PathfindingDebugPayload(int entityId, Path path, float maxNodeDistance) implements CustomPacketPayload {
    public static final ResourceLocation ID = new ResourceLocation("debug/path");

    public PathfindingDebugPayload(FriendlyByteBuf friendlyByteBuf) {
        this(friendlyByteBuf.readInt(), Path.createFromStream(friendlyByteBuf), friendlyByteBuf.readFloat());
    }

    public PathfindingDebugPayload(int i, Path path, float f) {
        this.entityId = i;
        this.path = path;
        this.maxNodeDistance = f;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeInt(this.entityId);
        this.path.writeToStream(friendlyByteBuf);
        friendlyByteBuf.writeFloat(this.maxNodeDistance);
    }

    public ResourceLocation id() {
        return ID;
    }

    public int entityId() {
        return this.entityId;
    }

    public Path path() {
        return this.path;
    }

    public float maxNodeDistance() {
        return this.maxNodeDistance;
    }
}

