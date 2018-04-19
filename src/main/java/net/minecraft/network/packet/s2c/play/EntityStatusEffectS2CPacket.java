package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class EntityStatusEffectS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int id;
    private byte effect;
    private byte amplifier;
    private int duration;
    private byte flags;

    public EntityStatusEffectS2CPacket() {
    }

    public EntityStatusEffectS2CPacket(int i, StatusEffectInstance statusEffectInstance) {
        this.id = i;
        this.effect = (byte)(StatusEffect.getId(statusEffectInstance.getEffect()) & 0xFF);
        this.amplifier = (byte)(statusEffectInstance.getAmplifier() & 0xFF);
        if (statusEffectInstance.getDuration() > 32767) {
            this.duration = 32767;
        } else {
            this.duration = statusEffectInstance.getDuration();
        }

        this.flags = 0;
        if (statusEffectInstance.isAmbient()) {
            this.flags = (byte)(this.flags | 1);
        }

        if (statusEffectInstance.hasParticles()) {
            this.flags = (byte)(this.flags | 2);
        }

        if (statusEffectInstance.hasIcon()) {
            this.flags = (byte)(this.flags | 4);
        }
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readVarInt();
        this.effect = packetByteBuf.readByte();
        this.amplifier = packetByteBuf.readByte();
        this.duration = packetByteBuf.readVarInt();
        this.flags = packetByteBuf.readByte();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.id);
        packetByteBuf.writeByte(this.effect);
        packetByteBuf.writeByte(this.amplifier);
        packetByteBuf.writeVarInt(this.duration);
        packetByteBuf.writeByte(this.flags);
    }

    @Environment(EnvType.CLIENT)
    public boolean isPermanent() {
        return this.duration == 32767;
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleEntityStatusEffect(this);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public byte getEffect() {
        return this.effect;
    }

    @Environment(EnvType.CLIENT)
    public byte getAmplifier() {
        return this.amplifier;
    }

    @Environment(EnvType.CLIENT)
    public int getDuration() {
        return this.duration;
    }

    @Environment(EnvType.CLIENT)
    public boolean getParticles() {
        return (this.flags & 2) == 2;
    }

    @Environment(EnvType.CLIENT)
    public boolean getAmbient() {
        return (this.flags & 1) == 1;
    }

    @Environment(EnvType.CLIENT)
    public boolean getIcon() {
        return (this.flags & 4) == 4;
    }
}

