package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundCategory;

public class StopSoundS2CPacket implements Packet<ClientPlayPacketHandler> {
    private Identifier sound;
    private SoundCategory category;

    public StopSoundS2CPacket() {
    }

    public StopSoundS2CPacket(@Nullable Identifier identifier, @Nullable SoundCategory soundCategory) {
        this.sound = identifier;
        this.category = soundCategory;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        int i = packetByteBuf.readByte();
        if ((i & 1) > 0) {
            this.category = packetByteBuf.readEnum(SoundCategory.class);
        }

        if ((i & 2) > 0) {
            this.sound = packetByteBuf.readIdentifier();
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        if (this.category != null) {
            if (this.sound != null) {
                packetByteBuf.writeByte(3);
                packetByteBuf.writeEnum(this.category);
                packetByteBuf.writeIdentifier(this.sound);
            } else {
                packetByteBuf.writeByte(1);
                packetByteBuf.writeEnum(this.category);
            }
        } else if (this.sound != null) {
            packetByteBuf.writeByte(2);
            packetByteBuf.writeIdentifier(this.sound);
        } else {
            packetByteBuf.writeByte(0);
        }
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public Identifier getSound() {
        return this.sound;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public SoundCategory getCategory() {
        return this.category;
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleStopSound(this);
    }
}

