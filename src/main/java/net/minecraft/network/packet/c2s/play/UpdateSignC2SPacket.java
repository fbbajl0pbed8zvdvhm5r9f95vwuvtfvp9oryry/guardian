package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class UpdateSignC2SPacket extends Packet {
    private int field_8826;
    private int field_8827;
    private int field_8828;
    private String[] field_8829;

    public UpdateSignC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public UpdateSignC2SPacket(int var1, int var2, int var3, String[] var4) {
        this.field_8826 = var1;
        this.field_8827 = var2;
        this.field_8828 = var3;
        this.field_8829 = new String[]{var4[0], var4[1], var4[2], var4[3]};
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.field_8826 = var1.readInt();
        this.field_8827 = var1.readShort();
        this.field_8828 = var1.readInt();
        this.field_8829 = new String[4];

        for (int var2 = 0; var2 < 4; var2++) {
            this.field_8829[var2] = var1.readString(15);
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.field_8826);
        var1.writeShort(this.field_8827);
        var1.writeInt(this.field_8828);

        for (int var2 = 0; var2 < 4; var2++) {
            var1.method_7423(this.field_8829[var2]);
        }
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onSignUpdate(this);
    }

    public int method_8033() {
        return this.field_8826;
    }

    public int method_8034() {
        return this.field_8827;
    }

    public int method_8035() {
        return this.field_8828;
    }

    public String[] method_8036() {
        return this.field_8829;
    }
}

