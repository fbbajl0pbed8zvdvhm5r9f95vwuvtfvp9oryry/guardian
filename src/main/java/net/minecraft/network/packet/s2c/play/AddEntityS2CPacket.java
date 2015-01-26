package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.MathHelper;

public class AddEntityS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int id;
    private int x;
    private int y;
    private int z;
    private int velocityX;
    private int velocityY;
    private int velocityZ;
    private int pitch;
    private int yaw;
    private int type;
    private int data;

    public AddEntityS2CPacket() {
    }

    public AddEntityS2CPacket(Entity entity, int i) {
        this(entity, i, 0);
    }

    public AddEntityS2CPacket(Entity entity, int i, int j) {
        this.id = entity.getNetworkId();
        this.x = MathHelper.floor(entity.x * 32.0);
        this.y = MathHelper.floor(entity.y * 32.0);
        this.z = MathHelper.floor(entity.z * 32.0);
        this.pitch = MathHelper.floor(entity.pitch * 256.0F / 360.0F);
        this.yaw = MathHelper.floor(entity.yaw * 256.0F / 360.0F);
        this.type = i;
        this.data = j;
        if (j > 0) {
            double d = entity.velocityX;
            double e = entity.velocityY;
            double f = entity.velocityZ;
            double g = 3.9;
            if (d < -g) {
                d = -g;
            }

            if (e < -g) {
                e = -g;
            }

            if (f < -g) {
                f = -g;
            }

            if (d > g) {
                d = g;
            }

            if (e > g) {
                e = g;
            }

            if (f > g) {
                f = g;
            }

            this.velocityX = (int)(d * 8000.0);
            this.velocityY = (int)(e * 8000.0);
            this.velocityZ = (int)(f * 8000.0);
        }
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readVarInt();
        this.type = packetByteBuf.readByte();
        this.x = packetByteBuf.readInt();
        this.y = packetByteBuf.readInt();
        this.z = packetByteBuf.readInt();
        this.pitch = packetByteBuf.readByte();
        this.yaw = packetByteBuf.readByte();
        this.data = packetByteBuf.readInt();
        if (this.data > 0) {
            this.velocityX = packetByteBuf.readShort();
            this.velocityY = packetByteBuf.readShort();
            this.velocityZ = packetByteBuf.readShort();
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.id);
        packetByteBuf.writeByte(this.type);
        packetByteBuf.writeInt(this.x);
        packetByteBuf.writeInt(this.y);
        packetByteBuf.writeInt(this.z);
        packetByteBuf.writeByte(this.pitch);
        packetByteBuf.writeByte(this.yaw);
        packetByteBuf.writeInt(this.data);
        if (this.data > 0) {
            packetByteBuf.writeShort(this.velocityX);
            packetByteBuf.writeShort(this.velocityY);
            packetByteBuf.writeShort(this.velocityZ);
        }
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleAddEntity(this);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public int getX() {
        return this.x;
    }

    @Environment(EnvType.CLIENT)
    public int getY() {
        return this.y;
    }

    @Environment(EnvType.CLIENT)
    public int getZ() {
        return this.z;
    }

    @Environment(EnvType.CLIENT)
    public int getVelocityX() {
        return this.velocityX;
    }

    @Environment(EnvType.CLIENT)
    public int getVelocityY() {
        return this.velocityY;
    }

    @Environment(EnvType.CLIENT)
    public int getVelocityZ() {
        return this.velocityZ;
    }

    @Environment(EnvType.CLIENT)
    public int getPitch() {
        return this.pitch;
    }

    @Environment(EnvType.CLIENT)
    public int getYaw() {
        return this.yaw;
    }

    @Environment(EnvType.CLIENT)
    public int getType() {
        return this.type;
    }

    @Environment(EnvType.CLIENT)
    public int getData() {
        return this.data;
    }

    public void setX(int i) {
        this.x = i;
    }

    public void setY(int i) {
        this.y = i;
    }

    public void setZ(int i) {
        this.z = i;
    }

    public void setVelocityX(int i) {
        this.velocityX = i;
    }

    public void setVelocityY(int i) {
        this.velocityY = i;
    }

    public void setVelocityZ(int i) {
        this.velocityZ = i;
    }

    @Environment(EnvType.CLIENT)
    public void setData(int i) {
        this.data = i;
    }
}

