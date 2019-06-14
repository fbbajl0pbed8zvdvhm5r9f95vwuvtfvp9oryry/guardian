package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.decoration.Motive;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.registry.Registry;

public class AddPaintingS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int id;
    private UUID uuid;
    private BlockPos pos;
    private Direction facing;
    private int motive;

    public AddPaintingS2CPacket() {
    }

    public AddPaintingS2CPacket(PaintingEntity paintingEntity) {
        this.id = paintingEntity.getNetworkId();
        this.uuid = paintingEntity.getUuid();
        this.pos = paintingEntity.getBlockPos();
        this.facing = paintingEntity.getHorizontalFacing();
        this.motive = Registry.MOTIVE.getId(paintingEntity.motive);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readVarInt();
        this.uuid = packetByteBuf.readUuid();
        this.motive = packetByteBuf.readVarInt();
        this.pos = packetByteBuf.readBlockPos();
        this.facing = Direction.byIdHorizontal(packetByteBuf.readUnsignedByte());
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.id);
        packetByteBuf.writeUuid(this.uuid);
        packetByteBuf.writeVarInt(this.motive);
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
    public Motive getMotive() {
        return Registry.MOTIVE.get(this.motive);
    }
}

