package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class PlayerInteractEntityC2SPacket implements Packet {
    private int targetId;
    private PlayerInteractEntityC2SPacket__Action action;
    private Vec3d offset;

    public PlayerInteractEntityC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerInteractEntityC2SPacket(Entity var1, PlayerInteractEntityC2SPacket__Action var2) {
        this.targetId = var1.getNetworkId();
        this.action = var2;
    }

    @Environment(EnvType.CLIENT)
    public PlayerInteractEntityC2SPacket(Entity var1, Vec3d var2) {
        this(var1, PlayerInteractEntityC2SPacket__Action.INTERACT_AT);
        this.offset = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.targetId = var1.readVarInt();
        this.action = (PlayerInteractEntityC2SPacket__Action)var1.readEnum(PlayerInteractEntityC2SPacket__Action.class);
        if (this.action == PlayerInteractEntityC2SPacket__Action.INTERACT_AT) {
            this.offset = new Vec3d(var1.readFloat(), var1.readFloat(), var1.readFloat());
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.targetId);
        var1.writeEnum(this.action);
        if (this.action == PlayerInteractEntityC2SPacket__Action.INTERACT_AT) {
            var1.writeFloat((float)this.offset.x);
            var1.writeFloat((float)this.offset.y);
            var1.writeFloat((float)this.offset.z);
        }
    }

    public void handle(ServerPlayPacketHandler var1) {
        var1.handleInteractEntity(this);
    }

    public Entity getInteractTarget(World var1) {
        return var1.getEntity(this.targetId);
    }

    public PlayerInteractEntityC2SPacket__Action getAction() {
        return this.action;
    }

    public Vec3d getOffset() {
        return this.offset;
    }
}

