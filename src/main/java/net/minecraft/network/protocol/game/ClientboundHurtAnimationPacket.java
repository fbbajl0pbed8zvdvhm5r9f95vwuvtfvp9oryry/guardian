package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.LivingEntity;

public record ClientboundHurtAnimationPacket(int id, float yaw) implements Packet<ClientGamePacketListener> {
    public ClientboundHurtAnimationPacket(LivingEntity livingEntity) {
        this(livingEntity.getId(), livingEntity.getHurtDir());
    }

    public ClientboundHurtAnimationPacket(FriendlyByteBuf friendlyByteBuf) {
        this(friendlyByteBuf.readVarInt(), friendlyByteBuf.readFloat());
    }

    public ClientboundHurtAnimationPacket(int i, float f) {
        this.id = i;
        this.yaw = f;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeVarInt(this.id);
        friendlyByteBuf.writeFloat(this.yaw);
    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handleHurtAnimation(this);
    }

    public int id() {
        return this.id;
    }

    public float yaw() {
        return this.yaw;
    }
}

