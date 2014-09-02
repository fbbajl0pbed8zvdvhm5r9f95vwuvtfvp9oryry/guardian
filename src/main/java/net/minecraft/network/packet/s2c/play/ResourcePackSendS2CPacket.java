package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class ResourcePackSendS2CPacket implements Packet {
    private String url;
    private String hash;

    public ResourcePackSendS2CPacket() {
    }

    public ResourcePackSendS2CPacket(String var1, String var2) {
        this.url = var1;
        this.hash = var2;
        if (var2.length() > 40) {
            throw new IllegalArgumentException("Hash is too long (max 40, was " + var2.length() + ")");
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.url = var1.readString(32767);
        this.hash = var1.readString(40);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.url);
        var1.writeString(this.hash);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onResourcePackSend(this);
    }

    @Environment(EnvType.CLIENT)
    public String getURL() {
        return this.url;
    }

    @Environment(EnvType.CLIENT)
    public String getHash() {
        return this.hash;
    }
}

