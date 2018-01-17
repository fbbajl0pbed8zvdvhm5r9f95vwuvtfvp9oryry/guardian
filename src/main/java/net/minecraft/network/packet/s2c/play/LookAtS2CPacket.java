package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.command.argument.AnchorArgument;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class LookAtS2CPacket implements Packet<ClientPlayPacketHandler> {
    private double x;
    private double y;
    private double z;
    private int id;
    private AnchorArgument.Anchor from;
    private AnchorArgument.Anchor to;
    private boolean entity;

    public LookAtS2CPacket() {
    }

    public LookAtS2CPacket(AnchorArgument.Anchor anchor, double d, double e, double f) {
        this.from = anchor;
        this.x = d;
        this.y = e;
        this.z = f;
    }

    public LookAtS2CPacket(AnchorArgument.Anchor anchor, Entity entity, AnchorArgument.Anchor anchor2) {
        this.from = anchor;
        this.id = entity.getNetworkId();
        this.to = anchor2;
        Vec3d vec3d = anchor2.apply(entity);
        this.x = vec3d.x;
        this.y = vec3d.y;
        this.z = vec3d.z;
        this.entity = true;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.from = packetByteBuf.readEnum(AnchorArgument.Anchor.class);
        this.x = packetByteBuf.readDouble();
        this.y = packetByteBuf.readDouble();
        this.z = packetByteBuf.readDouble();
        if (packetByteBuf.readBoolean()) {
            this.entity = true;
            this.id = packetByteBuf.readVarInt();
            this.to = packetByteBuf.readEnum(AnchorArgument.Anchor.class);
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeEnum(this.from);
        packetByteBuf.writeDouble(this.x);
        packetByteBuf.writeDouble(this.y);
        packetByteBuf.writeDouble(this.z);
        packetByteBuf.writeBoolean(this.entity);
        if (this.entity) {
            packetByteBuf.writeVarInt(this.id);
            packetByteBuf.writeEnum(this.to);
        }
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleLookAt(this);
    }

    @Environment(EnvType.CLIENT)
    public AnchorArgument.Anchor getFrom() {
        return this.from;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public Vec3d getTo(World world) {
        if (this.entity) {
            Entity entity = world.getEntity(this.id);
            return entity == null ? new Vec3d(this.x, this.y, this.z) : this.to.apply(entity);
        } else {
            return new Vec3d(this.x, this.y, this.z);
        }
    }
}

