package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.BlockPos;

public class SignUpdateS2CPacket implements Packet {
    private BlockPos pos;
    private String[] lines;

    public SignUpdateS2CPacket() {
    }

    public SignUpdateS2CPacket(BlockPos var1, String[] var2) {
        this.pos = var1;
        this.lines = new String[]{var2[0], var2[1], var2[2], var2[3]};
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.pos = var1.readBlockPos();
        this.lines = new String[4];

        for (int var2 = 0; var2 < 4; var2++) {
            this.lines[var2] = var1.readString(15);
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeBlockPos(this.pos);

        for (int var2 = 0; var2 < 4; var2++) {
            var1.writeString(this.lines[var2]);
        }
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleSignBlockEntityUpdate(this);
    }

    @Environment(EnvType.CLIENT)
    public BlockPos getPos() {
        return this.pos;
    }

    @Environment(EnvType.CLIENT)
    public String[] getLines() {
        return this.lines;
    }
}

