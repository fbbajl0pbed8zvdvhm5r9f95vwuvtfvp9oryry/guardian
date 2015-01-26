package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.World;

public class EntityMoveS2CPacket implements Packet<ClientPlayPacketHandler> {
    protected int id;
    protected byte dx;
    protected byte dy;
    protected byte dz;
    protected byte yaw;
    protected byte pitch;
    protected boolean onGround;
    protected boolean hasAngles;

    public EntityMoveS2CPacket() {
    }

    public EntityMoveS2CPacket(int i) {
        this.id = i;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readVarInt();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.id);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleEntityMove(this);
    }

    @Override
    public String toString() {
        return "Entity_" + super.toString();
    }

    @Environment(EnvType.CLIENT)
    public Entity getEntity(World world) {
        return world.getEntity(this.id);
    }

    @Environment(EnvType.CLIENT)
    public byte getDx() {
        return this.dx;
    }

    @Environment(EnvType.CLIENT)
    public byte getDy() {
        return this.dy;
    }

    @Environment(EnvType.CLIENT)
    public byte getDz() {
        return this.dz;
    }

    @Environment(EnvType.CLIENT)
    public byte getYaw() {
        return this.yaw;
    }

    @Environment(EnvType.CLIENT)
    public byte getPitch() {
        return this.pitch;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasAngles() {
        return this.hasAngles;
    }

    @Environment(EnvType.CLIENT)
    public boolean getOnGround() {
        return this.onGround;
    }

    public static class Angles extends EntityMoveS2CPacket {
        public Angles() {
            this.hasAngles = true;
        }

        public Angles(int i, byte b, byte c, boolean bl) {
            super(i);
            this.yaw = b;
            this.pitch = c;
            this.hasAngles = true;
            this.onGround = bl;
        }

        @Override
        public void read(PacketByteBuf packetByteBuf) throws IOException {
            super.read(packetByteBuf);
            this.yaw = packetByteBuf.readByte();
            this.pitch = packetByteBuf.readByte();
            this.onGround = packetByteBuf.readBoolean();
        }

        @Override
        public void write(PacketByteBuf packetByteBuf) throws IOException {
            super.write(packetByteBuf);
            packetByteBuf.writeByte(this.yaw);
            packetByteBuf.writeByte(this.pitch);
            packetByteBuf.writeBoolean(this.onGround);
        }
    }

    public static class Position extends EntityMoveS2CPacket {
        public Position() {
        }

        public Position(int i, byte b, byte c, byte d, boolean bl) {
            super(i);
            this.dx = b;
            this.dy = c;
            this.dz = d;
            this.onGround = bl;
        }

        @Override
        public void read(PacketByteBuf packetByteBuf) throws IOException {
            super.read(packetByteBuf);
            this.dx = packetByteBuf.readByte();
            this.dy = packetByteBuf.readByte();
            this.dz = packetByteBuf.readByte();
            this.onGround = packetByteBuf.readBoolean();
        }

        @Override
        public void write(PacketByteBuf packetByteBuf) throws IOException {
            super.write(packetByteBuf);
            packetByteBuf.writeByte(this.dx);
            packetByteBuf.writeByte(this.dy);
            packetByteBuf.writeByte(this.dz);
            packetByteBuf.writeBoolean(this.onGround);
        }
    }

    public static class PositionAndAngles extends EntityMoveS2CPacket {
        public PositionAndAngles() {
            this.hasAngles = true;
        }

        public PositionAndAngles(int i, byte b, byte c, byte d, byte e, byte f, boolean bl) {
            super(i);
            this.dx = b;
            this.dy = c;
            this.dz = d;
            this.yaw = e;
            this.pitch = f;
            this.onGround = bl;
            this.hasAngles = true;
        }

        @Override
        public void read(PacketByteBuf packetByteBuf) throws IOException {
            super.read(packetByteBuf);
            this.dx = packetByteBuf.readByte();
            this.dy = packetByteBuf.readByte();
            this.dz = packetByteBuf.readByte();
            this.yaw = packetByteBuf.readByte();
            this.pitch = packetByteBuf.readByte();
            this.onGround = packetByteBuf.readBoolean();
        }

        @Override
        public void write(PacketByteBuf packetByteBuf) throws IOException {
            super.write(packetByteBuf);
            packetByteBuf.writeByte(this.dx);
            packetByteBuf.writeByte(this.dy);
            packetByteBuf.writeByte(this.dz);
            packetByteBuf.writeByte(this.yaw);
            packetByteBuf.writeByte(this.pitch);
            packetByteBuf.writeBoolean(this.onGround);
        }
    }
}

