package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SignUpdateS2CPacket implements Packet {
    private World world;
    private BlockPos pos;
    private Text[] lines;

    public SignUpdateS2CPacket() {
    }

    public SignUpdateS2CPacket(World var1, BlockPos var2, Text[] var3) {
        this.world = var1;
        this.pos = var2;
        this.lines = new Text[]{var3[0], var3[1], var3[2], var3[3]};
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

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleSignBlockEntityUpdate(this);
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

