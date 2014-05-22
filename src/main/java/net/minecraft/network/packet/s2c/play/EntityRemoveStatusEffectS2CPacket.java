package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class EntityRemoveStatusEffectS2CPacket implements Packet {
    private int id;
    private int effect;

    public EntityRemoveStatusEffectS2CPacket() {
    }

    public EntityRemoveStatusEffectS2CPacket(int var1, StatusEffectInstance var2) {
        this.id = var1;
        this.effect = var2.getId();
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readVarInt();
        this.effect = var1.readUnsignedByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
        var1.writeByte(this.effect);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleEntityRemoveStatusEffect(this);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public int getEffect() {
        return this.effect;
    }
}

