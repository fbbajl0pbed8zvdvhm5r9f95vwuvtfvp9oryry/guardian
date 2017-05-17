package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.resource.Identifier;

public class SelectAdvancementsTabS2CPacket implements Packet<ClientPlayPacketHandler> {
    @Nullable
    private Identifier tab;

    public SelectAdvancementsTabS2CPacket() {
    }

    public SelectAdvancementsTabS2CPacket(@Nullable Identifier identifier) {
        this.tab = identifier;
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleSelectAdvancementsTab(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        if (packetByteBuf.readBoolean()) {
            this.tab = packetByteBuf.readIdentifier();
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeBoolean(this.tab != null);
        if (this.tab != null) {
            packetByteBuf.writeIdentifier(this.tab);
        }
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public Identifier getTab() {
        return this.tab;
    }
}

