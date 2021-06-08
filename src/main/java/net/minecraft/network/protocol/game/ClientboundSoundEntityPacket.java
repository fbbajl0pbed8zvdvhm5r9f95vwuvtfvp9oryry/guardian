package net.minecraft.network.protocol.game;

import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import org.apache.commons.lang3.Validate;

public class ClientboundSoundEntityPacket implements Packet<ClientGamePacketListener> {
    private final SoundEvent sound;
    private final SoundSource source;
    private final int id;
    private final float volume;
    private final float pitch;

    public ClientboundSoundEntityPacket(SoundEvent sound, SoundSource source, Entity entity, float volume, float pitch) {
        Validate.notNull(sound, "sound");
        this.sound = sound;
        this.source = source;
        this.id = entity.getId();
        this.volume = volume;
        this.pitch = pitch;
    }

    public ClientboundSoundEntityPacket(FriendlyByteBuf buffer) {
        this.sound = Registry.SOUND_EVENT.byId(buffer.readVarInt());
        this.source = buffer.readEnum(SoundSource.class);
        this.id = buffer.readVarInt();
        this.volume = buffer.readFloat();
        this.pitch = buffer.readFloat();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(Registry.SOUND_EVENT.getId(this.sound));
        buffer.writeEnum(this.source);
        buffer.writeVarInt(this.id);
        buffer.writeFloat(this.volume);
        buffer.writeFloat(this.pitch);
    }

    public SoundEvent getSound() {
        return this.sound;
    }

    public SoundSource getSource() {
        return this.source;
    }

    public int getId() {
        return this.id;
    }

    public float getVolume() {
        return this.volume;
    }

    public float getPitch() {
        return this.pitch;
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleSoundEntityEvent(this);
    }
}

