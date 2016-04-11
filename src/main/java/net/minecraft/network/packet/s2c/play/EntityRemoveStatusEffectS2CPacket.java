package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.World;

public class EntityRemoveStatusEffectS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int id;
    private StatusEffect effect;

    public EntityRemoveStatusEffectS2CPacket() {
    }

    public EntityRemoveStatusEffectS2CPacket(int i, StatusEffect statusEffect) {
        this.id = i;
        this.effect = statusEffect;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readVarInt();
        this.effect = StatusEffect.byId(packetByteBuf.readUnsignedByte());
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.id);
        packetByteBuf.writeByte(StatusEffect.getId(this.effect));
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleEntityRemoveStatusEffect(this);
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public Entity getEntity(World world) {
        return world.getEntity(this.id);
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public StatusEffect getEffect() {
        return this.effect;
    }
}

