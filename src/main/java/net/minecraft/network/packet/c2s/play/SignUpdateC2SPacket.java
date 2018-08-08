package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

public class SignUpdateC2SPacket implements Packet<ServerPlayPacketHandler> {
    private BlockPos pos;
    private String[] lines;

    public SignUpdateC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public SignUpdateC2SPacket(BlockPos blockPos, Text text, Text text2, Text text3, Text text4) {
        this.pos = blockPos;
        this.lines = new String[]{text.getString(), text2.getString(), text3.getString(), text4.getString()};
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.pos = packetByteBuf.readBlockPos();
        this.lines = new String[4];

        for (int i = 0; i < 4; i++) {
            this.lines[i] = packetByteBuf.readString(384);
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeBlockPos(this.pos);

        for (int i = 0; i < 4; i++) {
            packetByteBuf.writeString(this.lines[i]);
        }
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleSignUpdate(this);
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public String[] getLines() {
        return this.lines;
    }
}

