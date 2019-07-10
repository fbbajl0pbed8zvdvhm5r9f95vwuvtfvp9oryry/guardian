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

public class C_2627924 implements Packet<ClientPlayPacketHandler> {
    private static final Logger f_6602725 = LogManager.getLogger();
    private BlockPos f_5332903;
    private BlockState f_5953912;
    PlayerHandActionC2SPacket.Action f_7220937;
    private boolean f_2343123;

    public C_2627924() {
    }

    public C_2627924(BlockPos blockPos, BlockState blockState, PlayerHandActionC2SPacket.Action action, boolean bl) {
        this.f_5332903 = blockPos.immutable();
        this.f_5953912 = blockState;
        this.f_7220937 = action;
        this.f_2343123 = bl;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.f_5332903 = packetByteBuf.readBlockPos();
        this.f_5953912 = Block.STATE_REGISTRY.get(packetByteBuf.readVarInt());
        this.f_7220937 = packetByteBuf.readEnum(PlayerHandActionC2SPacket.Action.class);
        this.f_2343123 = packetByteBuf.readBoolean();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeBlockPos(this.f_5332903);
        packetByteBuf.writeVarInt(Block.serialize(this.f_5953912));
        packetByteBuf.writeEnum(this.f_7220937);
        packetByteBuf.writeBoolean(this.f_2343123);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.m_3645208(this);
    }

    @Environment(EnvType.CLIENT)
    public BlockState m_4012488() {
        return this.f_5953912;
    }

    @Environment(EnvType.CLIENT)
    public BlockPos m_5348335() {
        return this.f_5332903;
    }

    @Environment(EnvType.CLIENT)
    public boolean m_9699665() {
        return this.f_2343123;
    }

    @Environment(EnvType.CLIENT)
    public PlayerHandActionC2SPacket.Action m_3638425() {
        return this.f_7220937;
    }
}

