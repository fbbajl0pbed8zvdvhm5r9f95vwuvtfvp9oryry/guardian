package net.minecraft.network.protocol.game;

import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public abstract class ClientboundMoveEntityPacket implements Packet<ClientGamePacketListener> {
    protected final int entityId;
    protected final short xa;
    protected final short ya;
    protected final short za;
    protected final byte yRot;
    protected final byte xRot;
    protected final boolean onGround;
    protected final boolean hasRot;
    protected final boolean hasPos;

    protected ClientboundMoveEntityPacket(int entityId, short xa, short ya, short za, byte yRot, byte xRot, boolean onGround, boolean hasRot, boolean hasPos) {
        this.entityId = entityId;
        this.xa = xa;
        this.ya = ya;
        this.za = za;
        this.yRot = yRot;
        this.xRot = xRot;
        this.onGround = onGround;
        this.hasRot = hasRot;
        this.hasPos = hasPos;
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleMoveEntity(this);
    }

    @Override
    public String toString() {
        return "Entity_" + super.toString();
    }

    @Nullable
    public Entity getEntity(Level level) {
        return level.getEntity(this.entityId);
    }

    public short getXa() {
        return this.xa;
    }

    public short getYa() {
        return this.ya;
    }

    public short getZa() {
        return this.za;
    }

    public byte getyRot() {
        return this.yRot;
    }

    public byte getxRot() {
        return this.xRot;
    }

    public boolean hasRotation() {
        return this.hasRot;
    }

    public boolean hasPosition() {
        return this.hasPos;
    }

    public boolean isOnGround() {
        return this.onGround;
    }

    public static class Pos extends ClientboundMoveEntityPacket {
        public Pos(int entityId, short xa, short ya, short za, boolean onGround) {
            super(entityId, xa, ya, za, (byte)0, (byte)0, onGround, false, true);
        }

        public static ClientboundMoveEntityPacket.Pos read(FriendlyByteBuf buffer) {
            int i = buffer.readVarInt();
            short s = buffer.readShort();
            short t = buffer.readShort();
            short u = buffer.readShort();
            boolean bl = buffer.readBoolean();
            return new ClientboundMoveEntityPacket.Pos(i, s, t, u, bl);
        }

        /**
         * Writes the raw packet data to the data stream.
         */
        @Override
        public void write(FriendlyByteBuf buffer) {
            buffer.writeVarInt(this.entityId);
            buffer.writeShort(this.xa);
            buffer.writeShort(this.ya);
            buffer.writeShort(this.za);
            buffer.writeBoolean(this.onGround);
        }
    }

    public static class PosRot extends ClientboundMoveEntityPacket {
        public PosRot(int entityId, short xa, short ya, short za, byte yRot, byte xRot, boolean onGround) {
            super(entityId, xa, ya, za, yRot, xRot, onGround, true, true);
        }

        public static ClientboundMoveEntityPacket.PosRot read(FriendlyByteBuf buffer) {
            int i = buffer.readVarInt();
            short s = buffer.readShort();
            short t = buffer.readShort();
            short u = buffer.readShort();
            byte b = buffer.readByte();
            byte c = buffer.readByte();
            boolean bl = buffer.readBoolean();
            return new ClientboundMoveEntityPacket.PosRot(i, s, t, u, b, c, bl);
        }

        /**
         * Writes the raw packet data to the data stream.
         */
        @Override
        public void write(FriendlyByteBuf buffer) {
            buffer.writeVarInt(this.entityId);
            buffer.writeShort(this.xa);
            buffer.writeShort(this.ya);
            buffer.writeShort(this.za);
            buffer.writeByte(this.yRot);
            buffer.writeByte(this.xRot);
            buffer.writeBoolean(this.onGround);
        }
    }

    public static class Rot extends ClientboundMoveEntityPacket {
        public Rot(int entityId, byte yRot, byte xRot, boolean onGround) {
            super(entityId, (short)0, (short)0, (short)0, yRot, xRot, onGround, true, false);
        }

        public static ClientboundMoveEntityPacket.Rot read(FriendlyByteBuf buffer) {
            int i = buffer.readVarInt();
            byte b = buffer.readByte();
            byte c = buffer.readByte();
            boolean bl = buffer.readBoolean();
            return new ClientboundMoveEntityPacket.Rot(i, b, c, bl);
        }

        /**
         * Writes the raw packet data to the data stream.
         */
        @Override
        public void write(FriendlyByteBuf buffer) {
            buffer.writeVarInt(this.entityId);
            buffer.writeByte(this.yRot);
            buffer.writeByte(this.xRot);
            buffer.writeBoolean(this.onGround);
        }
    }
}

