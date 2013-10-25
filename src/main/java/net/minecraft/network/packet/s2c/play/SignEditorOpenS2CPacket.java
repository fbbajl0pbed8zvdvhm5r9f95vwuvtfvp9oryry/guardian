package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class SignEditorOpenS2CPacket extends Packet {
    private int field_8688;
    private int field_8689;
    private int field_8690;

    public SignEditorOpenS2CPacket() {
    }

    public SignEditorOpenS2CPacket(int var1, int var2, int var3) {
        this.field_8688 = var1;
        this.field_8689 = var2;
        this.field_8690 = var3;
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onSignEditorOpen(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.field_8688 = var1.readInt();
        this.field_8689 = var1.readInt();
        this.field_8690 = var1.readInt();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.field_8688);
        var1.writeInt(this.field_8689);
        var1.writeInt(this.field_8690);
    }

    @Environment(EnvType.CLIENT)
    public int method_7815() {
        return this.field_8688;
    }

    @Environment(EnvType.CLIENT)
    public int method_7816() {
        return this.field_8689;
    }

    @Environment(EnvType.CLIENT)
    public int method_7817() {
        return this.field_8690;
    }
}

