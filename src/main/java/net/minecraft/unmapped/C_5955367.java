package net.minecraft.unmapped;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.registry.Registry;
import org.apache.commons.lang3.Validate;

public class C_5955367 implements Packet<ClientPlayPacketHandler> {
    private SoundEvent f_6070118;
    private SoundCategory f_2292731;
    private int f_8491528;
    private float f_1566372;
    private float f_6099088;

    public C_5955367() {
    }

    public C_5955367(SoundEvent soundEvent, SoundCategory soundCategory, Entity entity, float f, float g) {
        Validate.notNull(soundEvent, "sound");
        this.f_6070118 = soundEvent;
        this.f_2292731 = soundCategory;
        this.f_8491528 = entity.getNetworkId();
        this.f_1566372 = f;
        this.f_6099088 = g;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.f_6070118 = Registry.SOUND_EVENT.get(packetByteBuf.readVarInt());
        this.f_2292731 = packetByteBuf.readEnum(SoundCategory.class);
        this.f_8491528 = packetByteBuf.readVarInt();
        this.f_1566372 = packetByteBuf.readFloat();
        this.f_6099088 = packetByteBuf.readFloat();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(Registry.SOUND_EVENT.getId(this.f_6070118));
        packetByteBuf.writeEnum(this.f_2292731);
        packetByteBuf.writeVarInt(this.f_8491528);
        packetByteBuf.writeFloat(this.f_1566372);
        packetByteBuf.writeFloat(this.f_6099088);
    }

    @Environment(EnvType.CLIENT)
    public SoundEvent m_1650189() {
        return this.f_6070118;
    }

    @Environment(EnvType.CLIENT)
    public SoundCategory m_9324395() {
        return this.f_2292731;
    }

    @Environment(EnvType.CLIENT)
    public int m_4841797() {
        return this.f_8491528;
    }

    @Environment(EnvType.CLIENT)
    public float m_1021761() {
        return this.f_1566372;
    }

    @Environment(EnvType.CLIENT)
    public float m_0597940() {
        return this.f_6099088;
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.m_2520234(this);
    }
}

