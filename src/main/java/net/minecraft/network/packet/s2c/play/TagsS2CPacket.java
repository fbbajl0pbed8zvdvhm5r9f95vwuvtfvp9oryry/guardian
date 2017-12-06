package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.tag.TagManager;

public class TagsS2CPacket implements Packet<ClientPlayPacketHandler> {
    private TagManager tags;

    public TagsS2CPacket() {
    }

    public TagsS2CPacket(TagManager tagManager) {
        this.tags = tagManager;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.tags = TagManager.deserialize(packetByteBuf);
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        this.tags.serialize(packetByteBuf);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleTags(this);
    }

    @Environment(EnvType.CLIENT)
    public TagManager getTags() {
        return this.tags;
    }
}

