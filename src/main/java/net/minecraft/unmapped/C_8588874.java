package net.minecraft.unmapped;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.resource.Identifier;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;
import net.minecraft.util.math.BlockPos;

public class C_8588874 implements Packet<ServerPlayPacketHandler> {
    private BlockPos f_7138069;
    private Identifier f_0911324;
    private Identifier f_8374400;
    private String f_6247400;

    public C_8588874() {
    }

    @Environment(EnvType.CLIENT)
    public C_8588874(BlockPos blockPos, Identifier identifier, Identifier identifier2, String string) {
        this.f_7138069 = blockPos;
        this.f_0911324 = identifier;
        this.f_8374400 = identifier2;
        this.f_6247400 = string;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.f_7138069 = packetByteBuf.readBlockPos();
        this.f_0911324 = packetByteBuf.readIdentifier();
        this.f_8374400 = packetByteBuf.readIdentifier();
        this.f_6247400 = packetByteBuf.readString(32767);
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeBlockPos(this.f_7138069);
        packetByteBuf.writeIdentifier(this.f_0911324);
        packetByteBuf.writeIdentifier(this.f_8374400);
        packetByteBuf.writeString(this.f_6247400);
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.m_0812635(this);
    }

    public BlockPos m_1441699() {
        return this.f_7138069;
    }

    public Identifier m_7972657() {
        return this.f_8374400;
    }

    public Identifier m_2622688() {
        return this.f_0911324;
    }

    public String m_0199082() {
        return this.f_6247400;
    }
}

