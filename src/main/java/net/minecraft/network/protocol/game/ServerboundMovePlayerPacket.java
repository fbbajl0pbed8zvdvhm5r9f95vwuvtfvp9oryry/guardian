package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public abstract class ServerboundMovePlayerPacket implements Packet<ServerGamePacketListener> {
    protected final double x;
    protected final double y;
    protected final double z;
    protected final float yRot;
    protected final float xRot;
    protected final boolean onGround;
    protected final boolean hasPos;
    protected final boolean hasRot;

    protected ServerboundMovePlayerPacket(double x, double y, double z, float yRot, float xRot, boolean onGround, boolean hasPos, boolean hasRot) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yRot = yRot;
        this.xRot = xRot;
        this.onGround = onGround;
        this.hasPos = hasPos;
        this.hasRot = hasRot;
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ServerGamePacketListener handler) {
        handler.handleMovePlayer(this);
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

    public boolean hasPosition() {
        return this.hasPos;
    }

    public boolean hasRotation() {
        return this.hasRot;
    }

    public static class Pos extends ServerboundMovePlayerPacket {
        public Pos(double x, double y, double z, boolean onGround) {
            super(x, y, z, 0.0F, 0.0F, onGround, true, false);
        }

        public static ServerboundMovePlayerPacket.Pos read(FriendlyByteBuf buffer) {
            double d = buffer.readDouble();
            double e = buffer.readDouble();
            double f = buffer.readDouble();
            boolean bl = buffer.readUnsignedByte() != 0;
            return new ServerboundMovePlayerPacket.Pos(d, e, f, bl);
        }

        /**
         * Writes the raw packet data to the data stream.
         */
        @Override
        public void write(FriendlyByteBuf buffer) {
            buffer.writeDouble(this.x);
            buffer.writeDouble(this.y);
            buffer.writeDouble(this.z);
            buffer.writeByte(this.onGround ? 1 : 0);
        }
    }

    public static class PosRot extends ServerboundMovePlayerPacket {
        public PosRot(double x, double y, double z, float yRot, float xRot, boolean onGround) {
            super(x, y, z, yRot, xRot, onGround, true, true);
        }

        public static ServerboundMovePlayerPacket.PosRot read(FriendlyByteBuf buffer) {
            double d = buffer.readDouble();
            double e = buffer.readDouble();
            double f = buffer.readDouble();
            float g = buffer.readFloat();
            float h = buffer.readFloat();
            boolean bl = buffer.readUnsignedByte() != 0;
            return new ServerboundMovePlayerPacket.PosRot(d, e, f, g, h, bl);
        }

        /**
         * Writes the raw packet data to the data stream.
         */
        @Override
        public void write(FriendlyByteBuf buffer) {
            buffer.writeDouble(this.x);
            buffer.writeDouble(this.y);
            buffer.writeDouble(this.z);
            buffer.writeFloat(this.yRot);
            buffer.writeFloat(this.xRot);
            buffer.writeByte(this.onGround ? 1 : 0);
        }
    }

    public static class Rot extends ServerboundMovePlayerPacket {
        public Rot(float yRot, float xRot, boolean onGround) {
            super(0.0, 0.0, 0.0, yRot, xRot, onGround, false, true);
        }

        public static ServerboundMovePlayerPacket.Rot read(FriendlyByteBuf buffer) {
            float f = buffer.readFloat();
            float g = buffer.readFloat();
            boolean bl = buffer.readUnsignedByte() != 0;
            return new ServerboundMovePlayerPacket.Rot(f, g, bl);
        }

        /**
         * Writes the raw packet data to the data stream.
         */
        @Override
        public void write(FriendlyByteBuf buffer) {
            buffer.writeFloat(this.yRot);
            buffer.writeFloat(this.xRot);
            buffer.writeByte(this.onGround ? 1 : 0);
        }
    }

    public static class StatusOnly extends ServerboundMovePlayerPacket {
        public StatusOnly(boolean onGround) {
            super(0.0, 0.0, 0.0, 0.0F, 0.0F, onGround, false, false);
        }

        public static ServerboundMovePlayerPacket.StatusOnly read(FriendlyByteBuf buffer) {
            boolean bl = buffer.readUnsignedByte() != 0;
            return new ServerboundMovePlayerPacket.StatusOnly(bl);
        }

        /**
         * Writes the raw packet data to the data stream.
         */
        @Override
        public void write(FriendlyByteBuf buffer) {
            buffer.writeByte(this.onGround ? 1 : 0);
        }
    }
}

