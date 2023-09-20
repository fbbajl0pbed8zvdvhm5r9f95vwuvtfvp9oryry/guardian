package net.minecraft.network.protocol.common;

import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;

public class ClientboundResourcePackPacket implements Packet<ClientCommonPacketListener> {
    public static final int MAX_HASH_LENGTH = 40;
    private final String url;
    private final String hash;
    private final boolean required;
    @Nullable
    private final Component prompt;

    public ClientboundResourcePackPacket(String url, String hash, boolean required, @Nullable Component prompt) {
        if (hash.length() > 40) {
            throw new IllegalArgumentException("Hash is too long (max 40, was " + hash.length() + ")");
        }

        this.url = url;
        this.hash = hash;
        this.required = required;
        this.prompt = prompt;
    }

    public ClientboundResourcePackPacket(FriendlyByteBuf buffer) {
        this.url = buffer.readUtf();
        this.hash = buffer.readUtf(40);
        this.required = buffer.readBoolean();
        this.prompt = buffer.readNullable(FriendlyByteBuf::readComponent);
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeUtf(this.url);
        buffer.writeUtf(this.hash);
        buffer.writeBoolean(this.required);
        buffer.writeNullable(this.prompt, FriendlyByteBuf::writeComponent);
    }

    /**
     * Passes this Packet on to the PacketListener for processing.
     */
    public void handle(ClientCommonPacketListener handler) {
        handler.handleResourcePack(this);
    }

    public String getUrl() {
        return this.url;
    }

    public String getHash() {
        return this.hash;
    }

    public boolean isRequired() {
        return this.required;
    }

    @Nullable
    public Component getPrompt() {
        return this.prompt;
    }
}

