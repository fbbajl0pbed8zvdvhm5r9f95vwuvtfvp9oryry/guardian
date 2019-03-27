package net.minecraft.unmapped;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.resource.Identifier;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;
import net.minecraft.util.math.BlockPos;

public class C_83417865 implements Packet<ServerPlayPacketHandler> {
    private BlockPos f_08726941;
    private Identifier f_93343992;
    private Identifier f_36705452;
    private String f_31461528;

    public C_83417865() {
    }

    @Environment(EnvType.CLIENT)
    public C_83417865(BlockPos blockPos, Identifier identifier, Identifier identifier2, String string) {
        this.f_08726941 = blockPos;
        this.f_93343992 = identifier;
        this.f_36705452 = identifier2;
        this.f_31461528 = string;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.f_08726941 = packetByteBuf.readBlockPos();
        this.f_93343992 = packetByteBuf.readIdentifier();
        this.f_36705452 = packetByteBuf.readIdentifier();
        this.f_31461528 = packetByteBuf.readString(32767);
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeBlockPos(this.f_08726941);
        packetByteBuf.writeIdentifier(this.f_93343992);
        packetByteBuf.writeIdentifier(this.f_36705452);
        packetByteBuf.writeString(this.f_31461528);
    }

    public void m_86550338(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.m_43067844(this);
    }

    public BlockPos m_43404312() {
        return this.f_08726941;
    }

    public Identifier m_37315932() {
        return this.f_36705452;
    }

    public Identifier m_42767711() {
        return this.f_93343992;
    }

    public String m_83956508() {
        return this.f_31461528;
    }
}

