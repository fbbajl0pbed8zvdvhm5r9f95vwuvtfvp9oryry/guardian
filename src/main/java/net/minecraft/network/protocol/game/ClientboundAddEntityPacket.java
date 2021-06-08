package net.minecraft.network.protocol.game;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;

public class ClientboundAddEntityPacket implements Packet<ClientGamePacketListener> {
    public static final double MAGICAL_QUANTIZATION = 8000.0;
    private final int id;
    private final UUID uuid;
    private final double x;
    private final double y;
    private final double z;
    private final int xa;
    private final int ya;
    private final int za;
    private final int xRot;
    private final int yRot;
    private final EntityType<?> type;
    private final int data;
    public static final double LIMIT = 3.9;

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
            entity.getXRot(),
            entity.getYRot(),
            entity.getType(),
            data,
            entity.getDeltaMovement()
        );
    }

    public ClientboundAddEntityPacket(Entity entity, EntityType<?> type, int data, BlockPos pos) {
        this(entity.getId(), entity.getUUID(), pos.getX(), pos.getY(), pos.getZ(), entity.getXRot(), entity.getYRot(), type, data, entity.getDeltaMovement());
    }

    public ClientboundAddEntityPacket(FriendlyByteBuf buffer) {
        this.id = buffer.readVarInt();
        this.uuid = buffer.readUUID();
        this.type = Registry.ENTITY_TYPE.byId(buffer.readVarInt());
        this.x = buffer.readDouble();
        this.y = buffer.readDouble();
        this.z = buffer.readDouble();
        this.xRot = buffer.readByte();
        this.yRot = buffer.readByte();
        this.data = buffer.readInt();
        this.xa = buffer.readShort();
        this.ya = buffer.readShort();
        this.za = buffer.readShort();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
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

    public int getId() {
        return this.id;
    }

    public UUID getUUID() {
        return this.uuid;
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

    public double getXa() {
        return this.xa / 8000.0;
    }

    public double getYa() {
        return this.ya / 8000.0;
    }

    public double getZa() {
        return this.za / 8000.0;
    }

    public int getxRot() {
        return this.xRot;
    }

    public int getyRot() {
        return this.yRot;
    }

    public EntityType<?> getType() {
        return this.type;
    }

    public int getData() {
        return this.data;
    }
}

