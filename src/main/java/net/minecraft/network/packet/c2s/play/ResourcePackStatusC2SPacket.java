package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2592;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class ResourcePackStatusC2SPacket implements Packet {
    private String shasum;
    private class_2592 field_11725;

    public ResourcePackStatusC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ResourcePackStatusC2SPacket(String var1, class_2592 var2) {
        if (var1.length() > 40) {
            var1 = var1.substring(0, 40);
        }

        this.shasum = var1;
        this.field_11725 = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.shasum = var1.readString(40);
        this.field_11725 = (class_2592)var1.readEnumConstant(class_2592.class);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.shasum);
        var1.writeEnum(this.field_11725);
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onResourcePackStatus(this);
    }
}

