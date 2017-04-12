package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.unmapped.C_33560435;
import org.apache.commons.lang3.Validate;

public class SoundEventS2CPacket implements Packet<ClientPlayPacketHandler> {
    private SoundEvent sound;
    private SoundCategory category;
    private int x;
    private int y;
    private int z;
    private float volume;
    private float pitch;

    public SoundEventS2CPacket() {
    }

    public SoundEventS2CPacket(SoundEvent soundEvent, SoundCategory soundCategory, double d, double e, double f, float g, float h) {
        Validate.notNull(soundEvent, "sound");
        this.sound = soundEvent;
        this.category = soundCategory;
        this.x = (int)(d * 8.0);
        this.y = (int)(e * 8.0);
        this.z = (int)(f * 8.0);
        this.volume = g;
        this.pitch = h;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.category = packetByteBuf.readEnum(SoundCategory.class);
        int i = packetByteBuf.readVarInt();
        String string = packetByteBuf.readString(256);
        this.sound = string.isEmpty() ? SoundEvent.REGISTRY.get(i) : new C_33560435(this.sound.getLocation(), new Identifier(string), i);
        this.x = packetByteBuf.readInt();
        this.y = packetByteBuf.readInt();
        this.z = packetByteBuf.readInt();
        this.volume = packetByteBuf.readFloat();
        this.pitch = packetByteBuf.readFloat();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeEnum(this.category);
        if (this.sound instanceof C_33560435) {
            C_33560435 c_33560435 = (C_33560435)this.sound;
            packetByteBuf.writeVarInt(c_33560435.m_33984840());
            packetByteBuf.writeString(c_33560435.m_79742190().toString());
        } else {
            packetByteBuf.writeVarInt(SoundEvent.REGISTRY.getId(this.sound));
            packetByteBuf.writeString("");
        }

        packetByteBuf.writeInt(this.x);
        packetByteBuf.writeInt(this.y);
        packetByteBuf.writeInt(this.z);
        packetByteBuf.writeFloat(this.volume);
        packetByteBuf.writeFloat(this.pitch);
    }

    @Environment(EnvType.CLIENT)
    public SoundEvent getSound() {
        return this.sound;
    }

    @Environment(EnvType.CLIENT)
    public SoundCategory getCategory() {
        return this.category;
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

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleSoundEvent(this);
    }
}

