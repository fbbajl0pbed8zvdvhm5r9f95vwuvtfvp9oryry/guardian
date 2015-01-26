package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SignUpdateS2CPacket implements Packet<ClientPlayPacketHandler> {
    private World world;
    private BlockPos pos;
    private Text[] lines;

    public SignUpdateS2CPacket() {
    }

    public SignUpdateS2CPacket(World world, BlockPos blockPos, Text[] texts) {
        this.world = world;
        this.pos = blockPos;
        this.lines = new Text[]{texts[0], texts[1], texts[2], texts[3]};
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.pos = packetByteBuf.readBlockPos();
        this.lines = new Text[4];

        for (int i = 0; i < 4; i++) {
            this.lines[i] = packetByteBuf.readText();
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeBlockPos(this.pos);

        for (int i = 0; i < 4; i++) {
            packetByteBuf.writeText(this.lines[i]);
        }
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleSignBlockEntityUpdate(this);
    }

    @Environment(EnvType.CLIENT)
    public BlockPos getPos() {
        return this.pos;
    }

    @Environment(EnvType.CLIENT)
    public Text[] getLines() {
        return this.lines;
    }
}

