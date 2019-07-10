package net.minecraft.unmapped;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket;
import net.minecraft.util.math.BlockPos;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_36919255 implements Packet<ClientPlayPacketHandler> {
    private static final Logger f_97155134 = LogManager.getLogger();
    private BlockPos f_49717554;
    private BlockState f_80348045;
    PlayerHandActionC2SPacket.Action f_06635149;
    private boolean f_81934182;

    public C_36919255() {
    }

    public C_36919255(BlockPos blockPos, BlockState blockState, PlayerHandActionC2SPacket.Action action, boolean bl) {
        this.f_49717554 = blockPos.immutable();
        this.f_80348045 = blockState;
        this.f_06635149 = action;
        this.f_81934182 = bl;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.f_49717554 = packetByteBuf.readBlockPos();
        this.f_80348045 = Block.STATE_REGISTRY.get(packetByteBuf.readVarInt());
        this.f_06635149 = packetByteBuf.readEnum(PlayerHandActionC2SPacket.Action.class);
        this.f_81934182 = packetByteBuf.readBoolean();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeBlockPos(this.f_49717554);
        packetByteBuf.writeVarInt(Block.serialize(this.f_80348045));
        packetByteBuf.writeEnum(this.f_06635149);
        packetByteBuf.writeBoolean(this.f_81934182);
    }

    public void m_20653002(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.m_00518293(this);
    }

    @Environment(EnvType.CLIENT)
    public BlockState m_01129226() {
        return this.f_80348045;
    }

    @Environment(EnvType.CLIENT)
    public BlockPos m_12668164() {
        return this.f_49717554;
    }

    @Environment(EnvType.CLIENT)
    public boolean m_24834544() {
        return this.f_81934182;
    }

    @Environment(EnvType.CLIENT)
    public PlayerHandActionC2SPacket.Action m_72475682() {
        return this.f_06635149;
    }
}

