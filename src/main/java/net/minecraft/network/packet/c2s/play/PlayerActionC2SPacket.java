package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class PlayerActionC2SPacket extends Packet {
    private int field_8811;
    private int field_8812;
    private int field_8813;
    private int field_8814;
    private int field_8815;

    public PlayerActionC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerActionC2SPacket(int var1, int var2, int var3, int var4, int var5) {
        this.field_8815 = var1;
        this.field_8811 = var2;
        this.field_8812 = var3;
        this.field_8813 = var4;
        this.field_8814 = var5;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.field_8815 = var1.readUnsignedByte();
        this.field_8811 = var1.readInt();
        this.field_8812 = var1.readUnsignedByte();
        this.field_8813 = var1.readInt();
        this.field_8814 = var1.readUnsignedByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.field_8815);
        var1.writeInt(this.field_8811);
        var1.writeByte(this.field_8812);
        var1.writeInt(this.field_8813);
        var1.writeByte(this.field_8814);
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onPlayerAction(this);
    }

    public int method_8014() {
        return this.field_8811;
    }

    public int method_8015() {
        return this.field_8812;
    }

    public int method_8016() {
        return this.field_8813;
    }

    public int method_8017() {
        return this.field_8814;
    }

    public int method_8018() {
        return this.field_8815;
    }
}

