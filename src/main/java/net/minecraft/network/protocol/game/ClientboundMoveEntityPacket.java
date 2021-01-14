package net.minecraft.network.protocol.game;

import java.io.IOException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ClientboundMoveEntityPacket implements Packet<ClientGamePacketListener> {
    protected int entityId;
    protected short xa;
    protected short ya;
    protected short za;
    protected byte yRot;
    protected byte xRot;
    protected boolean onGround;
    protected boolean hasRot;
    protected boolean hasPos;

    public static long entityToPacket(double entityPosition) {
        return Mth.lfloor(entityPosition * 4096.0);
    }

    @Environment(EnvType.CLIENT)
    public static double packetToEntity(long packetPosition) {
        return packetPosition / 4096.0;
    }

    @Environment(EnvType.CLIENT)
    public Vec3 updateEntityPosition(Vec3 entityPosition) {
        double d = this.xa == 0 ? entityPosition.x : packetToEntity(entityToPacket(entityPosition.x) + this.xa);
        double e = this.ya == 0 ? entityPosition.y : packetToEntity(entityToPacket(entityPosition.y) + this.ya);
        double f = this.za == 0 ? entityPosition.z : packetToEntity(entityToPacket(entityPosition.z) + this.za);
        return new Vec3(d, e, f);
    }

    public static Vec3 packetToEntity(long x, long y, long z) {
        return new Vec3(x, y, z).scale(2.4414062E-4F);
    }

    public ClientboundMoveEntityPacket() {
    }

    public ClientboundMoveEntityPacket(int i) {
        this.entityId = i;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.entityId = friendlyByteBuf.readVarInt();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeVarInt(this.entityId);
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
    @Environment(EnvType.CLIENT)
    public Entity getEntity(Level level) {
        return level.getEntity(this.entityId);
    }

    @Environment(EnvType.CLIENT)
    public byte getyRot() {
        return this.yRot;
    }

    @Environment(EnvType.CLIENT)
    public byte getxRot() {
        return this.xRot;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasRotation() {
        return this.hasRot;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasPosition() {
        return this.hasPos;
    }

    @Environment(EnvType.CLIENT)
    public boolean isOnGround() {
        return this.onGround;
    }

    public static class Pos extends ClientboundMoveEntityPacket {
        public Pos() {
            this.hasPos = true;
        }

        public Pos(int entityId, short xa, short ya, short za, boolean onGround) {
            super(entityId);
            this.xa = xa;
            this.ya = ya;
            this.za = za;
            this.onGround = onGround;
            this.hasPos = true;
        }

        @Override
        public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
            super.read(friendlyByteBuf);
            this.xa = friendlyByteBuf.readShort();
            this.ya = friendlyByteBuf.readShort();
            this.za = friendlyByteBuf.readShort();
            this.onGround = friendlyByteBuf.readBoolean();
        }

        /**
         * Writes the raw packet data to the data stream.
         */
        @Override
        public void write(FriendlyByteBuf buffer) throws IOException {
            super.write(buffer);
            buffer.writeShort(this.xa);
            buffer.writeShort(this.ya);
            buffer.writeShort(this.za);
            buffer.writeBoolean(this.onGround);
        }
    }

    public static class PosRot extends ClientboundMoveEntityPacket {
        public PosRot() {
            this.hasRot = true;
            this.hasPos = true;
        }

        public PosRot(int entityId, short xa, short ya, short za, byte yRot, byte xRot, boolean onGround) {
            super(entityId);
            this.xa = xa;
            this.ya = ya;
            this.za = za;
            this.yRot = yRot;
            this.xRot = xRot;
            this.onGround = onGround;
            this.hasRot = true;
            this.hasPos = true;
        }

        @Override
        public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
            super.read(friendlyByteBuf);
            this.xa = friendlyByteBuf.readShort();
            this.ya = friendlyByteBuf.readShort();
            this.za = friendlyByteBuf.readShort();
            this.yRot = friendlyByteBuf.readByte();
            this.xRot = friendlyByteBuf.readByte();
            this.onGround = friendlyByteBuf.readBoolean();
        }

        /**
         * Writes the raw packet data to the data stream.
         */
        @Override
        public void write(FriendlyByteBuf buffer) throws IOException {
            super.write(buffer);
            buffer.writeShort(this.xa);
            buffer.writeShort(this.ya);
            buffer.writeShort(this.za);
            buffer.writeByte(this.yRot);
            buffer.writeByte(this.xRot);
            buffer.writeBoolean(this.onGround);
        }
    }

    public static class Rot extends ClientboundMoveEntityPacket {
        public Rot() {
            this.hasRot = true;
        }

        public Rot(int entityId, byte yRot, byte xRot, boolean onGround) {
            super(entityId);
            this.yRot = yRot;
            this.xRot = xRot;
            this.hasRot = true;
            this.onGround = onGround;
        }

        @Override
        public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
            super.read(friendlyByteBuf);
            this.yRot = friendlyByteBuf.readByte();
            this.xRot = friendlyByteBuf.readByte();
            this.onGround = friendlyByteBuf.readBoolean();
        }

        /**
         * Writes the raw packet data to the data stream.
         */
        @Override
        public void write(FriendlyByteBuf buffer) throws IOException {
            super.write(buffer);
            buffer.writeByte(this.yRot);
            buffer.writeByte(this.xRot);
            buffer.writeBoolean(this.onGround);
        }
    }
}

