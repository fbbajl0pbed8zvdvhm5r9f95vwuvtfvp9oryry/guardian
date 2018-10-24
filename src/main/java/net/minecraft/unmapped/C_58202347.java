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

public class C_58202347 implements Packet<ClientPlayPacketHandler> {
    private SoundEvent f_76116567;
    private SoundCategory f_65340315;
    private int f_69835840;
    private float f_68796671;
    private float f_52642823;

    public C_58202347() {
    }

    public C_58202347(SoundEvent soundEvent, SoundCategory soundCategory, Entity entity, float f, float g) {
        Validate.notNull(soundEvent, "sound");
        this.f_76116567 = soundEvent;
        this.f_65340315 = soundCategory;
        this.f_69835840 = entity.getNetworkId();
        this.f_68796671 = f;
        this.f_52642823 = g;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.f_76116567 = Registry.SOUND_EVENT.get(packetByteBuf.readVarInt());
        this.f_65340315 = packetByteBuf.readEnum(SoundCategory.class);
        this.f_69835840 = packetByteBuf.readVarInt();
        this.f_68796671 = packetByteBuf.readFloat();
        this.f_52642823 = packetByteBuf.readFloat();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(Registry.SOUND_EVENT.getId(this.f_76116567));
        packetByteBuf.writeEnum(this.f_65340315);
        packetByteBuf.writeVarInt(this.f_69835840);
        packetByteBuf.writeFloat(this.f_68796671);
        packetByteBuf.writeFloat(this.f_52642823);
    }

    @Environment(EnvType.CLIENT)
    public SoundEvent m_16323550() {
        return this.f_76116567;
    }

    @Environment(EnvType.CLIENT)
    public SoundCategory m_98454049() {
        return this.f_65340315;
    }

    @Environment(EnvType.CLIENT)
    public int m_13192966() {
        return this.f_69835840;
    }

    @Environment(EnvType.CLIENT)
    public float m_42107257() {
        return this.f_68796671;
    }

    @Environment(EnvType.CLIENT)
    public float m_93592269() {
        return this.f_52642823;
    }

    public void m_16023465(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.m_64173721(this);
    }
}

