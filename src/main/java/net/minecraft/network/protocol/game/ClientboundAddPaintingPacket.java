package net.minecraft.network.protocol.game;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.decoration.Motive;
import net.minecraft.world.entity.decoration.Painting;

public class ClientboundAddPaintingPacket implements Packet<ClientGamePacketListener> {
    private final int id;
    private final UUID uuid;
    private final BlockPos pos;
    private final Direction direction;
    private final int motive;

    public ClientboundAddPaintingPacket(Painting painting) {
        this.id = painting.getId();
        this.uuid = painting.getUUID();
        this.pos = painting.getPos();
        this.direction = painting.getDirection();
        this.motive = Registry.MOTIVE.getId(painting.motive);
    }

    public ClientboundAddPaintingPacket(FriendlyByteBuf buffer) {
        this.id = buffer.readVarInt();
        this.uuid = buffer.readUUID();
        this.motive = buffer.readVarInt();
        this.pos = buffer.readBlockPos();
        this.direction = Direction.from2DDataValue(buffer.readUnsignedByte());
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.id);
        buffer.writeUUID(this.uuid);
        buffer.writeVarInt(this.motive);
        buffer.writeBlockPos(this.pos);
        buffer.writeByte(this.direction.get2DDataValue());
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleAddPainting(this);
    }

    public int getId() {
        return this.id;
    }

    public UUID getUUID() {
        return this.uuid;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public Direction getDirection() {
        return this.direction;
    }

    public Motive getMotive() {
        return Registry.MOTIVE.byId(this.motive);
    }
}

