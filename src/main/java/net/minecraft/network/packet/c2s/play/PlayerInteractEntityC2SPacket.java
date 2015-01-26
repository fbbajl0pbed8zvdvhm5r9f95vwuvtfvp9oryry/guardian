package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class PlayerInteractEntityC2SPacket implements Packet<ServerPlayPacketHandler> {
    private int targetId;
    private PlayerInteractEntityC2SPacket.Action action;
    private Vec3d offset;

    public PlayerInteractEntityC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerInteractEntityC2SPacket(Entity entity, PlayerInteractEntityC2SPacket.Action action) {
        this.targetId = entity.getNetworkId();
        this.action = action;
    }

    @Environment(EnvType.CLIENT)
    public PlayerInteractEntityC2SPacket(Entity entity, Vec3d vec3d) {
        this(entity, PlayerInteractEntityC2SPacket.Action.INTERACT_AT);
        this.offset = vec3d;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.targetId = packetByteBuf.readVarInt();
        this.action = packetByteBuf.readEnum(PlayerInteractEntityC2SPacket.Action.class);
        if (this.action == PlayerInteractEntityC2SPacket.Action.INTERACT_AT) {
            this.offset = new Vec3d(packetByteBuf.readFloat(), packetByteBuf.readFloat(), packetByteBuf.readFloat());
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.targetId);
        packetByteBuf.writeEnum(this.action);
        if (this.action == PlayerInteractEntityC2SPacket.Action.INTERACT_AT) {
            packetByteBuf.writeFloat((float)this.offset.x);
            packetByteBuf.writeFloat((float)this.offset.y);
            packetByteBuf.writeFloat((float)this.offset.z);
        }
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleInteractEntity(this);
    }

    public Entity getInteractTarget(World world) {
        return world.getEntity(this.targetId);
    }

    public PlayerInteractEntityC2SPacket.Action getAction() {
        return this.action;
    }

    public Vec3d getOffset() {
        return this.offset;
    }

    public enum Action {
        INTERACT,
        ATTACK,
        INTERACT_AT;
    }
}

