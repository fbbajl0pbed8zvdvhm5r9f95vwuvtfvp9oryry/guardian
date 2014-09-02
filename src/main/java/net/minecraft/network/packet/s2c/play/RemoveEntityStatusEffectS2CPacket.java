package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class RemoveEntityStatusEffectS2CPacket implements Packet {
    private int entityId;
    private int effectId;

    public RemoveEntityStatusEffectS2CPacket() {
    }

    public RemoveEntityStatusEffectS2CPacket(int var1, StatusEffectInstance var2) {
        this.entityId = var1;
        this.effectId = var2.getEffectId();
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.entityId = var1.readVarInt();
        this.effectId = var1.readUnsignedByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.entityId);
        var1.writeByte(this.effectId);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onRemoveEntityEffect(this);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.entityId;
    }

    @Environment(EnvType.CLIENT)
    public int getEffectType() {
        return this.effectId;
    }
}

