package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class UpdateSignS2CPacket extends Packet {
    private int field_8743;
    private int field_8744;
    private int field_8745;
    private String[] field_8746;

    public UpdateSignS2CPacket() {
    }

    public UpdateSignS2CPacket(int var1, int var2, int var3, String[] var4) {
        this.field_8743 = var1;
        this.field_8744 = var2;
        this.field_8745 = var3;
        this.field_8746 = new String[]{var4[0], var4[1], var4[2], var4[3]};
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.field_8743 = var1.readInt();
        this.field_8744 = var1.readShort();
        this.field_8745 = var1.readInt();
        this.field_8746 = new String[4];

        for (int var2 = 0; var2 < 4; var2++) {
            this.field_8746[var2] = var1.readString(15);
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.field_8743);
        var1.writeShort(this.field_8744);
        var1.writeInt(this.field_8745);

        for (int var2 = 0; var2 < 4; var2++) {
            var1.method_7423(this.field_8746[var2]);
        }
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onUpdateSign(this);
    }

    @Environment(EnvType.CLIENT)
    public int method_7906() {
        return this.field_8743;
    }

    @Environment(EnvType.CLIENT)
    public int method_7907() {
        return this.field_8744;
    }

    @Environment(EnvType.CLIENT)
    public int method_7908() {
        return this.field_8745;
    }

    @Environment(EnvType.CLIENT)
    public String[] method_7909() {
        return this.field_8746;
    }
}

