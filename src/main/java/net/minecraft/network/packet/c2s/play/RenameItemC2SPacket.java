package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class RenameItemC2SPacket implements Packet<ServerPlayPacketHandler> {
    private String name;

    public RenameItemC2SPacket() {
    }

    public RenameItemC2SPacket(String string) {
        this.name = string;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.name = packetByteBuf.readString(32767);
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeString(this.name);
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleRenameItem(this);
    }

    public String getName() {
        return this.name;
    }
}

