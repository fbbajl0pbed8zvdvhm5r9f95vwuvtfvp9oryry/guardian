package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import org.apache.commons.lang3.Validate;

public class ClientboundSoundPacket implements Packet<ClientGamePacketListener> {
    private SoundEvent sound;
    private SoundSource source;
    private int x;
    private int y;
    private int z;
    private float volume;
    private float pitch;

    public ClientboundSoundPacket() {
    }

    public ClientboundSoundPacket(SoundEvent sound, SoundSource source, double x, double y, double z, float volume, float pitch) {
        Validate.notNull(sound, "sound");
        this.sound = sound;
        this.source = source;
        this.x = (int)(x * 8.0);
        this.y = (int)(y * 8.0);
        this.z = (int)(z * 8.0);
        this.volume = volume;
        this.pitch = pitch;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.sound = Registry.SOUND_EVENT.byId(friendlyByteBuf.readVarInt());
        this.source = friendlyByteBuf.readEnum(SoundSource.class);
        this.x = friendlyByteBuf.readInt();
        this.y = friendlyByteBuf.readInt();
        this.z = friendlyByteBuf.readInt();
        this.volume = friendlyByteBuf.readFloat();
        this.pitch = friendlyByteBuf.readFloat();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeVarInt(Registry.SOUND_EVENT.getId(this.sound));
        buffer.writeEnum(this.source);
        buffer.writeInt(this.x);
        buffer.writeInt(this.y);
        buffer.writeInt(this.z);
        buffer.writeFloat(this.volume);
        buffer.writeFloat(this.pitch);
    }

    @Environment(EnvType.CLIENT)
    public SoundEvent getSound() {
        return this.sound;
    }

    @Environment(EnvType.CLIENT)
    public SoundSource getSource() {
        return this.source;
    }

    @Environment(EnvType.CLIENT)
    public double getX() {
        return this.x / 8.0F;
    }

    @Environment(EnvType.CLIENT)
    public double getY() {
        return this.y / 8.0F;
    }

    @Environment(EnvType.CLIENT)
    public double getZ() {
        return this.z / 8.0F;
    }

    @Environment(EnvType.CLIENT)
    public float getVolume() {
        return this.volume;
    }

    @Environment(EnvType.CLIENT)
    public float getPitch() {
        return this.pitch;
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleSoundEvent(this);
    }
}

