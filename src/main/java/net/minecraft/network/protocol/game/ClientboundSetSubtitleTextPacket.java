package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;

public class ClientboundSetSubtitleTextPacket implements Packet<ClientGamePacketListener> {
    private final Component text;

    public ClientboundSetSubtitleTextPacket(Component text) {
        this.text = text;
    }

    public ClientboundSetSubtitleTextPacket(FriendlyByteBuf buffer) {
        this.text = buffer.readComponent();
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeComponent(this.text);
    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.setSubtitleText(this);
    }

    public Component getText() {
        return this.text;
    }
}

