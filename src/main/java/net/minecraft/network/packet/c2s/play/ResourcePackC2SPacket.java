package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class ResourcePackC2SPacket implements Packet {
    private String hash;
    private ResourcePackC2SPacket__Response response;

    public ResourcePackC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ResourcePackC2SPacket(String var1, ResourcePackC2SPacket__Response var2) {
        if (var1.length() > 40) {
            var1 = var1.substring(0, 40);
        }

        this.hash = var1;
        this.response = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.hash = var1.readString(40);
        this.response = (ResourcePackC2SPacket__Response)var1.readEnum(ResourcePackC2SPacket__Response.class);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.hash);
        var1.writeEnum(this.response);
    }

    public void handle(ServerPlayPacketHandler var1) {
        var1.handleResourcePackResponse(this);
    }
}

