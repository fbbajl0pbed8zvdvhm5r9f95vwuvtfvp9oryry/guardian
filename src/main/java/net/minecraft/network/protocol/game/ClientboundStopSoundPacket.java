package net.minecraft.network.protocol.game;

import java.io.IOException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;

public class ClientboundStopSoundPacket implements Packet<ClientGamePacketListener> {
    private ResourceLocation name;
    private SoundSource source;

    public ClientboundStopSoundPacket() {
    }

    public ClientboundStopSoundPacket(@Nullable ResourceLocation name, @Nullable SoundSource source) {
        this.name = name;
        this.source = source;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        int i = friendlyByteBuf.readByte();
        if ((i & 1) > 0) {
            this.source = friendlyByteBuf.readEnum(SoundSource.class);
        }

        if ((i & 2) > 0) {
            this.name = friendlyByteBuf.readResourceLocation();
        }
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        if (this.source != null) {
            if (this.name != null) {
                buffer.writeByte(3);
                buffer.writeEnum(this.source);
                buffer.writeResourceLocation(this.name);
            } else {
                buffer.writeByte(1);
                buffer.writeEnum(this.source);
            }
        } else if (this.name != null) {
            buffer.writeByte(2);
            buffer.writeResourceLocation(this.name);
        } else {
            buffer.writeByte(0);
        }
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public ResourceLocation getName() {
        return this.name;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public SoundSource getSource() {
        return this.source;
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleStopSoundEvent(this);
    }
}

