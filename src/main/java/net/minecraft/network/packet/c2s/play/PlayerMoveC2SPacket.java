package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class PlayerMoveC2SPacket implements Packet<ServerPlayPacketHandler> {
    protected double x;
    protected double minY;
    protected double z;
    protected float yaw;
    protected float pitch;
    protected boolean onGround;
    protected boolean hasPos;
    protected boolean hasAngles;

    public PlayerMoveC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerMoveC2SPacket(boolean bl) {
        this.onGround = bl;
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handlePlayerMove(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.onGround = packetByteBuf.readUnsignedByte() != 0;
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeByte(this.onGround ? 1 : 0);
    }

    public double getX(double d) {
        return this.hasPos ? this.x : d;
    }

    public double getMinY(double d) {
        return this.hasPos ? this.minY : d;
    }

    public double getZ(double d) {
        return this.hasPos ? this.z : d;
    }

    public float getYaw(float f) {
        return this.hasAngles ? this.yaw : f;
    }

    public float getPitch(float f) {
        return this.hasAngles ? this.pitch : f;
    }

    public boolean getOnGround() {
        return this.onGround;
    }

    public boolean hasPos() {
        return this.hasPos;
    }

    public static class Angles extends PlayerMoveC2SPacket {
        public Angles() {
            this.hasAngles = true;
        }

        @Environment(EnvType.CLIENT)
        public Angles(float f, float g, boolean bl) {
            this.yaw = f;
            this.pitch = g;
            this.onGround = bl;
            this.hasAngles = true;
        }

        @Override
        public void read(PacketByteBuf packetByteBuf) throws IOException {
            this.yaw = packetByteBuf.readFloat();
            this.pitch = packetByteBuf.readFloat();
            super.read(packetByteBuf);
        }

        @Override
        public void write(PacketByteBuf packetByteBuf) throws IOException {
            packetByteBuf.writeFloat(this.yaw);
            packetByteBuf.writeFloat(this.pitch);
            super.write(packetByteBuf);
        }
    }

    public static class Position extends PlayerMoveC2SPacket {
        public Position() {
            this.hasPos = true;
        }

        @Environment(EnvType.CLIENT)
        public Position(double d, double e, double f, boolean bl) {
            this.x = d;
            this.minY = e;
            this.z = f;
            this.onGround = bl;
            this.hasPos = true;
        }

        @Override
        public void read(PacketByteBuf packetByteBuf) throws IOException {
            this.x = packetByteBuf.readDouble();
            this.minY = packetByteBuf.readDouble();
            this.z = packetByteBuf.readDouble();
            super.read(packetByteBuf);
        }

        @Override
        public void write(PacketByteBuf packetByteBuf) throws IOException {
            packetByteBuf.writeDouble(this.x);
            packetByteBuf.writeDouble(this.minY);
            packetByteBuf.writeDouble(this.z);
            super.write(packetByteBuf);
        }
    }

    public static class PositionAndAngles extends PlayerMoveC2SPacket {
        public PositionAndAngles() {
            this.hasPos = true;
            this.hasAngles = true;
        }

        @Environment(EnvType.CLIENT)
        public PositionAndAngles(double d, double e, double f, float g, float h, boolean bl) {
            this.x = d;
            this.minY = e;
            this.z = f;
            this.yaw = g;
            this.pitch = h;
            this.onGround = bl;
            this.hasAngles = true;
            this.hasPos = true;
        }

        @Override
        public void read(PacketByteBuf packetByteBuf) throws IOException {
            this.x = packetByteBuf.readDouble();
            this.minY = packetByteBuf.readDouble();
            this.z = packetByteBuf.readDouble();
            this.yaw = packetByteBuf.readFloat();
            this.pitch = packetByteBuf.readFloat();
            super.read(packetByteBuf);
        }

        @Override
        public void write(PacketByteBuf packetByteBuf) throws IOException {
            packetByteBuf.writeDouble(this.x);
            packetByteBuf.writeDouble(this.minY);
            packetByteBuf.writeDouble(this.z);
            packetByteBuf.writeFloat(this.yaw);
            packetByteBuf.writeFloat(this.pitch);
            super.write(packetByteBuf);
        }
    }
}

