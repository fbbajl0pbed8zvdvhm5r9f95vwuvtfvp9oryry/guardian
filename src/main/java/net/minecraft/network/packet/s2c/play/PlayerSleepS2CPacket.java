package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class PlayerSleepS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int id;
    private BlockPos pos;

    public PlayerSleepS2CPacket() {
    }

    public PlayerSleepS2CPacket(PlayerEntity playerEntity, BlockPos blockPos) {
        this.id = playerEntity.getNetworkId();
        this.pos = blockPos;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readVarInt();
        this.pos = packetByteBuf.readBlockPos();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.id);
        packetByteBuf.writeBlockPos(this.pos);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handlePlayerSleep(this);
    }

    @Environment(EnvType.CLIENT)
    public PlayerEntity getPlayer(World world) {
        return (PlayerEntity)world.getEntity(this.id);
    }

    @Environment(EnvType.CLIENT)
    public BlockPos getPos() {
        return this.pos;
    }
}

