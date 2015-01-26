package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class ResourcePackS2CPacket implements Packet<ClientPlayPacketHandler> {
    private String url;
    private String hash;

    public ResourcePackS2CPacket() {
    }

    public ResourcePackS2CPacket(String string, String string2) {
        this.url = string;
        this.hash = string2;
        if (string2.length() > 40) {
            throw new IllegalArgumentException("Hash is too long (max 40, was " + string2.length() + ")");
        }
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.url = packetByteBuf.readString(32767);
        this.hash = packetByteBuf.readString(40);
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeString(this.url);
        packetByteBuf.writeString(this.hash);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleResourcePack(this);
    }

    @Environment(EnvType.CLIENT)
    public String getUrl() {
        return this.url;
    }

    @Environment(EnvType.CLIENT)
    public String getHash() {
        return this.hash;
    }
}

