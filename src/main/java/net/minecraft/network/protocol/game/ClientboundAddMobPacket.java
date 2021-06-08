package net.minecraft.network.protocol.game;

import java.util.UUID;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class ClientboundAddMobPacket implements Packet<ClientGamePacketListener> {
    private final int id;
    private final UUID uuid;
    private final int type;
    private final double x;
    private final double y;
    private final double z;
    private final int xd;
    private final int yd;
    private final int zd;
    private final byte yRot;
    private final byte xRot;
    private final byte yHeadRot;

    public ClientboundAddMobPacket(LivingEntity entity) {
        this.id = entity.getId();
        this.uuid = entity.getUUID();
        this.type = Registry.ENTITY_TYPE.getId(entity.getType());
        this.x = entity.getX();
        this.y = entity.getY();
        this.z = entity.getZ();
        this.yRot = (byte)(entity.getYRot() * 256.0F / 360.0F);
        this.xRot = (byte)(entity.getXRot() * 256.0F / 360.0F);
        this.yHeadRot = (byte)(entity.yHeadRot * 256.0F / 360.0F);
        double d = 3.9;
        Vec3 vec3 = entity.getDeltaMovement();
        double e = Mth.clamp(vec3.x, -3.9, 3.9);
        double f = Mth.clamp(vec3.y, -3.9, 3.9);
        double g = Mth.clamp(vec3.z, -3.9, 3.9);
        this.xd = (int)(e * 8000.0);
        this.yd = (int)(f * 8000.0);
        this.zd = (int)(g * 8000.0);
    }

    public ClientboundAddMobPacket(FriendlyByteBuf buffer) {
        this.id = buffer.readVarInt();
        this.uuid = buffer.readUUID();
        this.type = buffer.readVarInt();
        this.x = buffer.readDouble();
        this.y = buffer.readDouble();
        this.z = buffer.readDouble();
        this.yRot = buffer.readByte();
        this.xRot = buffer.readByte();
        this.yHeadRot = buffer.readByte();
        this.xd = buffer.readShort();
        this.yd = buffer.readShort();
        this.zd = buffer.readShort();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.id);
        buffer.writeUUID(this.uuid);
        buffer.writeVarInt(this.type);
        buffer.writeDouble(this.x);
        buffer.writeDouble(this.y);
        buffer.writeDouble(this.z);
        buffer.writeByte(this.yRot);
        buffer.writeByte(this.xRot);
        buffer.writeByte(this.yHeadRot);
        buffer.writeShort(this.xd);
        buffer.writeShort(this.yd);
        buffer.writeShort(this.zd);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleAddMob(this);
    }

    public int getId() {
        return this.id;
    }

    public UUID getUUID() {
        return this.uuid;
    }

    public int getType() {
        return this.type;
    }

    public double getX() {
        return this.x;
    }

    public double getY() {
        return this.y;
    }

    public double getZ() {
        return this.z;
    }

    public int getXd() {
        return this.xd;
    }

    public int getYd() {
        return this.yd;
    }

    public int getZd() {
        return this.zd;
    }

    public byte getyRot() {
        return this.yRot;
    }

    public byte getxRot() {
        return this.xRot;
    }

    public byte getyHeadRot() {
        return this.yHeadRot;
    }
}

