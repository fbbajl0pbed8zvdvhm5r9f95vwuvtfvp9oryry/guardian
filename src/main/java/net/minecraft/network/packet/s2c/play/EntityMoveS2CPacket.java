package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class EntityMoveS2CPacket implements Packet<ClientPlayPacketHandler> {
    protected int id;
    protected short dx;
    protected short dy;
    protected short dz;
    protected byte yaw;
    protected byte pitch;
    protected boolean onGround;
    protected boolean hasAngles;

    public static long m_84703404(double d) {
        return MathHelper.lfloor(d * 4096.0);
    }

    public static Vec3d m_71627173(long l, long m, long n) {
        return new Vec3d(l, m, n).scale(2.4414062E-4F);
    }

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
    public short getDx() {
        return this.dx;
    }

    @Environment(EnvType.CLIENT)
    public short getDy() {
        return this.dy;
    }

    @Environment(EnvType.CLIENT)
    public short getDz() {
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

        public Position(int i, short s, short t, short u, boolean bl) {
            super(i);
            this.dx = s;
            this.dy = t;
            this.dz = u;
            this.onGround = bl;
        }

        @Override
        public void read(PacketByteBuf packetByteBuf) throws IOException {
            super.read(packetByteBuf);
            this.dx = packetByteBuf.readShort();
            this.dy = packetByteBuf.readShort();
            this.dz = packetByteBuf.readShort();
            this.onGround = packetByteBuf.readBoolean();
        }

        @Override
        public void write(PacketByteBuf packetByteBuf) throws IOException {
            super.write(packetByteBuf);
            packetByteBuf.writeShort(this.dx);
            packetByteBuf.writeShort(this.dy);
            packetByteBuf.writeShort(this.dz);
            packetByteBuf.writeBoolean(this.onGround);
        }
    }

    public static class PositionAndAngles extends EntityMoveS2CPacket {
        public PositionAndAngles() {
            this.hasAngles = true;
        }

        public PositionAndAngles(int i, short s, short t, short u, byte b, byte c, boolean bl) {
            super(i);
            this.dx = s;
            this.dy = t;
            this.dz = u;
            this.yaw = b;
            this.pitch = c;
            this.onGround = bl;
            this.hasAngles = true;
        }

        @Override
        public void read(PacketByteBuf packetByteBuf) throws IOException {
            super.read(packetByteBuf);
            this.dx = packetByteBuf.readShort();
            this.dy = packetByteBuf.readShort();
            this.dz = packetByteBuf.readShort();
            this.yaw = packetByteBuf.readByte();
            this.pitch = packetByteBuf.readByte();
            this.onGround = packetByteBuf.readBoolean();
        }

        @Override
        public void write(PacketByteBuf packetByteBuf) throws IOException {
            super.write(packetByteBuf);
            packetByteBuf.writeShort(this.dx);
            packetByteBuf.writeShort(this.dy);
            packetByteBuf.writeShort(this.dz);
            packetByteBuf.writeByte(this.yaw);
            packetByteBuf.writeByte(this.pitch);
            packetByteBuf.writeBoolean(this.onGround);
        }
    }
}

