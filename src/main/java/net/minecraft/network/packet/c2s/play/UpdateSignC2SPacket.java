package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.text.Text;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.math.BlockPos;

public class UpdateSignC2SPacket implements Packet {
    private BlockPos signPos;
    private Text[] text;

    public UpdateSignC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public UpdateSignC2SPacket(BlockPos var1, Text[] var2) {
        this.signPos = var1;
        this.text = new Text[]{var2[0], var2[1], var2[2], var2[3]};
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.signPos = var1.readBlockPos();
        this.text = new Text[4];

        for (int var2 = 0; var2 < 4; var2++) {
            this.text[var2] = var1.readText();
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeBlockPos(this.signPos);

        for (int var2 = 0; var2 < 4; var2++) {
            var1.writeText(this.text[var2]);
        }
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onSignUpdate(this);
    }

    public BlockPos getSignPos() {
        return this.signPos;
    }

    public Text[] getText() {
        return this.text;
    }
}

