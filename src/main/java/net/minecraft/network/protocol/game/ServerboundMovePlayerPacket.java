package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ServerboundMovePlayerPacket implements Packet<ServerGamePacketListener> {
    protected double x;
    protected double y;
    protected double z;
    protected float yRot;
    protected float xRot;
    protected boolean onGround;
    protected boolean hasPos;
    protected boolean hasRot;

    public ServerboundMovePlayerPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ServerboundMovePlayerPacket(boolean bl) {
        this.onGround = bl;
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ServerGamePacketListener handler) {
        handler.handleMovePlayer(this);
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.onGround = friendlyByteBuf.readUnsignedByte() != 0;
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeByte(this.onGround ? 1 : 0);
    }

    public double getX(double defaultValue) {
        return this.hasPos ? this.x : defaultValue;
    }

    public double getY(double defaultValue) {
        return this.hasPos ? this.y : defaultValue;
    }

    public double getZ(double defaultValue) {
        return this.hasPos ? this.z : defaultValue;
    }

    public float getYRot(float defaultValue) {
        return this.hasRot ? this.yRot : defaultValue;
    }

    public float getXRot(float defaultValue) {
        return this.hasRot ? this.xRot : defaultValue;
    }

    public boolean isOnGround() {
        return this.onGround;
    }

    public static class Pos extends ServerboundMovePlayerPacket {
        public Pos() {
            this.hasPos = true;
        }

        @Environment(EnvType.CLIENT)
        public Pos(double x, double y, double z, boolean onGround) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.onGround = onGround;
            this.hasPos = true;
        }

        @Override
        public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
            this.x = friendlyByteBuf.readDouble();
            this.y = friendlyByteBuf.readDouble();
            this.z = friendlyByteBuf.readDouble();
            super.read(friendlyByteBuf);
        }

        /**
         * Writes the raw packet data to the data stream.
         */
        @Override
        public void write(FriendlyByteBuf buffer) throws IOException {
            buffer.writeDouble(this.x);
            buffer.writeDouble(this.y);
            buffer.writeDouble(this.z);
            super.write(buffer);
        }
    }

    public static class PosRot extends ServerboundMovePlayerPacket {
        public PosRot() {
            this.hasPos = true;
            this.hasRot = true;
        }

        @Environment(EnvType.CLIENT)
        public PosRot(double x, double y, double z, float yRot, float xRot, boolean onGround) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.yRot = yRot;
            this.xRot = xRot;
            this.onGround = onGround;
            this.hasRot = true;
            this.hasPos = true;
        }

        @Override
        public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
            this.x = friendlyByteBuf.readDouble();
            this.y = friendlyByteBuf.readDouble();
            this.z = friendlyByteBuf.readDouble();
            this.yRot = friendlyByteBuf.readFloat();
            this.xRot = friendlyByteBuf.readFloat();
            super.read(friendlyByteBuf);
        }

        /**
         * Writes the raw packet data to the data stream.
         */
        @Override
        public void write(FriendlyByteBuf buffer) throws IOException {
            buffer.writeDouble(this.x);
            buffer.writeDouble(this.y);
            buffer.writeDouble(this.z);
            buffer.writeFloat(this.yRot);
            buffer.writeFloat(this.xRot);
            super.write(buffer);
        }
    }

    public static class Rot extends ServerboundMovePlayerPacket {
        public Rot() {
            this.hasRot = true;
        }

        @Environment(EnvType.CLIENT)
        public Rot(float yRot, float xRot, boolean onGround) {
            this.yRot = yRot;
            this.xRot = xRot;
            this.onGround = onGround;
            this.hasRot = true;
        }

        @Override
        public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
            this.yRot = friendlyByteBuf.readFloat();
            this.xRot = friendlyByteBuf.readFloat();
            super.read(friendlyByteBuf);
        }

        /**
         * Writes the raw packet data to the data stream.
         */
        @Override
        public void write(FriendlyByteBuf buffer) throws IOException {
            buffer.writeFloat(this.yRot);
            buffer.writeFloat(this.xRot);
            super.write(buffer);
        }
    }
}

