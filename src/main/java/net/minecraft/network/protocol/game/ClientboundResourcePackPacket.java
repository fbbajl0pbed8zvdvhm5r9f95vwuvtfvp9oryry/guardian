package net.minecraft.network.protocol.game;

import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;

public class ClientboundResourcePackPacket implements Packet<ClientGamePacketListener> {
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
        if (buffer.readBoolean()) {
            this.prompt = buffer.readComponent();
        } else {
            this.prompt = null;
        }
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeUtf(this.url);
        buffer.writeUtf(this.hash);
        buffer.writeBoolean(this.required);
        if (this.prompt != null) {
            buffer.writeBoolean(true);
            buffer.writeComponent(this.prompt);
        } else {
            buffer.writeBoolean(false);
        }
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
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

