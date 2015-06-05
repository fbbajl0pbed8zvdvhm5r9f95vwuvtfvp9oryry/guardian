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
    private Text[] lines;

    public SignUpdateC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public SignUpdateC2SPacket(BlockPos blockPos, Text[] texts) {
        this.pos = blockPos;
        this.lines = new Text[]{texts[0], texts[1], texts[2], texts[3]};
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.pos = packetByteBuf.readBlockPos();
        this.lines = new Text[4];

        for (int i = 0; i < 4; i++) {
            String string = packetByteBuf.readString(384);
            Text text = Text.Serializer.fromJson(string);
            this.lines[i] = text;
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeBlockPos(this.pos);

        for (int i = 0; i < 4; i++) {
            Text text = this.lines[i];
            String string = Text.Serializer.toJson(text);
            packetByteBuf.writeString(string);
        }
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleSignUpdate(this);
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public Text[] getLines() {
        return this.lines;
    }
}

