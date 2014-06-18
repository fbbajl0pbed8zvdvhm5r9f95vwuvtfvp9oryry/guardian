package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

public class SignUpdateC2SPacket implements Packet {
    private BlockPos pos;
    private Text[] lines;

    public SignUpdateC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public SignUpdateC2SPacket(BlockPos var1, Text[] var2) {
        this.pos = var1;
        this.lines = new Text[]{var2[0], var2[1], var2[2], var2[3]};
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.pos = var1.readBlockPos();
        this.lines = new Text[4];

        for (int var2 = 0; var2 < 4; var2++) {
            this.lines[var2] = var1.readText();
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeBlockPos(this.pos);

        for (int var2 = 0; var2 < 4; var2++) {
            var1.writeText(this.lines[var2]);
        }
    }

    public void handle(ServerPlayPacketHandler var1) {
        var1.handleSignUpdate(this);
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public Text[] getLines() {
        return this.lines;
    }
}

