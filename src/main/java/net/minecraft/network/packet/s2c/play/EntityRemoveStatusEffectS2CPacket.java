package net.minecraft.network.packet.s2c.play;

import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class EntityRemoveStatusEffectS2CPacket extends Packet {
    public int id;
    public byte effect;

    public EntityRemoveStatusEffectS2CPacket() {
    }

    public EntityRemoveStatusEffectS2CPacket(int var1, StatusEffectInstance var2) {
        this.id = var1;
        this.effect = (byte)(var2.getId() & 0xFF);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readInt();
        this.effect = var1.readByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.id);
        var1.writeByte(this.effect);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleEntityRemoveStatusEffect(this);
    }
}

