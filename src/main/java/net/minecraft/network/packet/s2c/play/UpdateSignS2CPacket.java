package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.text.Text;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class UpdateSignS2CPacket implements Packet {
    private World world;
    private BlockPos blockPos;
    private Text[] signText;

    public UpdateSignS2CPacket() {
    }

    public UpdateSignS2CPacket(World var1, BlockPos var2, Text[] var3) {
        this.world = var1;
        this.blockPos = var2;
        this.signText = new Text[]{var3[0], var3[1], var3[2], var3[3]};
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.blockPos = var1.readBlockPos();
        this.signText = new Text[4];

        for (int var2 = 0; var2 < 4; var2++) {
            this.signText[var2] = var1.readText();
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeBlockPos(this.blockPos);

        for (int var2 = 0; var2 < 4; var2++) {
            var1.writeText(this.signText[var2]);
        }
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onUpdateSign(this);
    }

    @Environment(EnvType.CLIENT)
    public BlockPos getBlockPos() {
        return this.blockPos;
    }

    @Environment(EnvType.CLIENT)
    public Text[] getSignText() {
        return this.signText;
    }
}

