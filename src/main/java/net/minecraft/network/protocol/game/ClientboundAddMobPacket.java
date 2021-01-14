package net.minecraft.network.protocol.game;

import java.io.IOException;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class ClientboundAddMobPacket implements Packet<ClientGamePacketListener> {
    private int id;
    private UUID uuid;
    private int type;
    private double x;
    private double y;
    private double z;
    private int xd;
    private int yd;
    private int zd;
    private byte yRot;
    private byte xRot;
    private byte yHeadRot;

    public ClientboundAddMobPacket() {
    }

    public ClientboundAddMobPacket(LivingEntity entity) {
        this.id = entity.getId();
        this.uuid = entity.getUUID();
        this.type = Registry.ENTITY_TYPE.getId(entity.getType());
        this.x = entity.getX();
        this.y = entity.getY();
        this.z = entity.getZ();
        this.yRot = (byte)(entity.yRot * 256.0F / 360.0F);
        this.xRot = (byte)(entity.xRot * 256.0F / 360.0F);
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

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.id = friendlyByteBuf.readVarInt();
        this.uuid = friendlyByteBuf.readUUID();
        this.type = friendlyByteBuf.readVarInt();
        this.x = friendlyByteBuf.readDouble();
        this.y = friendlyByteBuf.readDouble();
        this.z = friendlyByteBuf.readDouble();
        this.yRot = friendlyByteBuf.readByte();
        this.xRot = friendlyByteBuf.readByte();
        this.yHeadRot = friendlyByteBuf.readByte();
        this.xd = friendlyByteBuf.readShort();
        this.yd = friendlyByteBuf.readShort();
        this.zd = friendlyByteBuf.readShort();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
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

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public UUID getUUID() {
        return this.uuid;
    }

    @Environment(EnvType.CLIENT)
    public int getType() {
        return this.type;
    }

    @Environment(EnvType.CLIENT)
    public double getX() {
        return this.x;
    }

    @Environment(EnvType.CLIENT)
    public double getY() {
        return this.y;
    }

    @Environment(EnvType.CLIENT)
    public double getZ() {
        return this.z;
    }

    @Environment(EnvType.CLIENT)
    public int getXd() {
        return this.xd;
    }

    @Environment(EnvType.CLIENT)
    public int getYd() {
        return this.yd;
    }

    @Environment(EnvType.CLIENT)
    public int getZd() {
        return this.zd;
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
    public byte getyHeadRot() {
        return this.yHeadRot;
    }
}

