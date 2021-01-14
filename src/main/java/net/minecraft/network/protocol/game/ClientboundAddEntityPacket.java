package net.minecraft.network.protocol.game;

import java.io.IOException;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;

public class ClientboundAddEntityPacket implements Packet<ClientGamePacketListener> {
    private int id;
    private UUID uuid;
    private double x;
    private double y;
    private double z;
    private int xa;
    private int ya;
    private int za;
    private int xRot;
    private int yRot;
    private EntityType<?> type;
    private int data;

    public ClientboundAddEntityPacket() {
    }

    public ClientboundAddEntityPacket(int id, UUID uuid, double x, double y, double z, float xRot, float yRot, EntityType<?> type, int data, Vec3 deltaMovement) {
        this.id = id;
        this.uuid = uuid;
        this.x = x;
        this.y = y;
        this.z = z;
        this.xRot = Mth.floor(xRot * 256.0F / 360.0F);
        this.yRot = Mth.floor(yRot * 256.0F / 360.0F);
        this.type = type;
        this.data = data;
        this.xa = (int)(Mth.clamp(deltaMovement.x, -3.9, 3.9) * 8000.0);
        this.ya = (int)(Mth.clamp(deltaMovement.y, -3.9, 3.9) * 8000.0);
        this.za = (int)(Mth.clamp(deltaMovement.z, -3.9, 3.9) * 8000.0);
    }

    public ClientboundAddEntityPacket(Entity entity) {
        this(entity, 0);
    }

    public ClientboundAddEntityPacket(Entity entity, int data) {
        this(
            entity.getId(),
            entity.getUUID(),
            entity.getX(),
            entity.getY(),
            entity.getZ(),
            entity.xRot,
            entity.yRot,
            entity.getType(),
            data,
            entity.getDeltaMovement()
        );
    }

    public ClientboundAddEntityPacket(Entity entity, EntityType<?> type, int data, BlockPos pos) {
        this(entity.getId(), entity.getUUID(), pos.getX(), pos.getY(), pos.getZ(), entity.xRot, entity.yRot, type, data, entity.getDeltaMovement());
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.id = friendlyByteBuf.readVarInt();
        this.uuid = friendlyByteBuf.readUUID();
        this.type = Registry.ENTITY_TYPE.byId(friendlyByteBuf.readVarInt());
        this.x = friendlyByteBuf.readDouble();
        this.y = friendlyByteBuf.readDouble();
        this.z = friendlyByteBuf.readDouble();
        this.xRot = friendlyByteBuf.readByte();
        this.yRot = friendlyByteBuf.readByte();
        this.data = friendlyByteBuf.readInt();
        this.xa = friendlyByteBuf.readShort();
        this.ya = friendlyByteBuf.readShort();
        this.za = friendlyByteBuf.readShort();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeVarInt(this.id);
        buffer.writeUUID(this.uuid);
        buffer.writeVarInt(Registry.ENTITY_TYPE.getId(this.type));
        buffer.writeDouble(this.x);
        buffer.writeDouble(this.y);
        buffer.writeDouble(this.z);
        buffer.writeByte(this.xRot);
        buffer.writeByte(this.yRot);
        buffer.writeInt(this.data);
        buffer.writeShort(this.xa);
        buffer.writeShort(this.ya);
        buffer.writeShort(this.za);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleAddEntity(this);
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
    public double getXa() {
        return this.xa / 8000.0;
    }

    @Environment(EnvType.CLIENT)
    public double getYa() {
        return this.ya / 8000.0;
    }

    @Environment(EnvType.CLIENT)
    public double getZa() {
        return this.za / 8000.0;
    }

    @Environment(EnvType.CLIENT)
    public int getxRot() {
        return this.xRot;
    }

    @Environment(EnvType.CLIENT)
    public int getyRot() {
        return this.yRot;
    }

    @Environment(EnvType.CLIENT)
    public EntityType<?> getType() {
        return this.type;
    }

    @Environment(EnvType.CLIENT)
    public int getData() {
        return this.data;
    }
}

