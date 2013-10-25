package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class HandSwingC2SPacket extends Packet {
    private int field_8759;
    private int field_8760;

    public HandSwingC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public HandSwingC2SPacket(Entity var1, int var2) {
        this.field_8759 = var1.getEntityId();
        this.field_8760 = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.field_8759 = var1.readInt();
        this.field_8760 = var1.readByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.field_8759);
        var1.writeByte(this.field_8760);
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onHandSwing(this);
    }

    @Override
    public String dataToString() {
        return String.format("id=%d, type=%d", this.field_8759, this.field_8760);
    }

    public int method_7949() {
        return this.field_8760;
    }
}

