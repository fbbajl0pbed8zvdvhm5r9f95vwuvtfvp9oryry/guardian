package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class AddPaintingS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int id;
    private UUID uuid;
    private BlockPos pos;
    private Direction facing;
    private String motive;

    public AddPaintingS2CPacket() {
    }

    public AddPaintingS2CPacket(PaintingEntity paintingEntity) {
        this.id = paintingEntity.getNetworkId();
        this.uuid = paintingEntity.getUuid();
        this.pos = paintingEntity.getBlockPos();
        this.facing = paintingEntity.dir;
        this.motive = paintingEntity.motive.name;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readVarInt();
        this.uuid = packetByteBuf.readUuid();
        this.motive = packetByteBuf.readString(PaintingEntity.Motive.SKULL_AND_ROSES_LENGTH);
        this.pos = packetByteBuf.readBlockPos();
        this.facing = Direction.byIdHorizontal(packetByteBuf.readUnsignedByte());
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.id);
        packetByteBuf.writeUuid(this.uuid);
        packetByteBuf.writeString(this.motive);
        packetByteBuf.writeBlockPos(this.pos);
        packetByteBuf.writeByte(this.facing.getIdHorizontal());
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleAddPainting(this);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public UUID getUuid() {
        return this.uuid;
    }

    @Environment(EnvType.CLIENT)
    public BlockPos getPos() {
        return this.pos;
    }

    @Environment(EnvType.CLIENT)
    public Direction getFacing() {
        return this.facing;
    }

    @Environment(EnvType.CLIENT)
    public String getMotive() {
        return this.motive;
    }
}

