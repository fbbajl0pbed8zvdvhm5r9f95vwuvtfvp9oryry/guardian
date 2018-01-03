package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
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
    private boolean entity;

    public LookAtS2CPacket() {
    }

    public LookAtS2CPacket(double d, double e, double f) {
        this.x = d;
        this.y = e;
        this.z = f;
    }

    public LookAtS2CPacket(Entity entity) {
        this.id = entity.getNetworkId();
        this.entity = true;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        if (packetByteBuf.readBoolean()) {
            this.id = packetByteBuf.readVarInt();
            this.entity = true;
        } else {
            this.x = packetByteBuf.readDouble();
            this.y = packetByteBuf.readDouble();
            this.z = packetByteBuf.readDouble();
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeBoolean(this.entity);
        if (this.entity) {
            packetByteBuf.writeVarInt(this.id);
        } else {
            packetByteBuf.writeDouble(this.x);
            packetByteBuf.writeDouble(this.y);
            packetByteBuf.writeDouble(this.z);
        }
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleLookAt(this);
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public Vec3d getTo(World world) {
        if (this.entity) {
            Entity entity = world.getEntity(this.id);
            return entity == null ? null : new Vec3d(entity.x, entity.y + entity.getEyeHeight(), entity.z);
        } else {
            return new Vec3d(this.x, this.y, this.z);
        }
    }
}

