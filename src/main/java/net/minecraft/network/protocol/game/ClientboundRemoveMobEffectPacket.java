package net.minecraft.network.protocol.game;

import java.io.IOException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public class ClientboundRemoveMobEffectPacket implements Packet<ClientGamePacketListener> {
    private int entityId;
    private MobEffect effect;

    public ClientboundRemoveMobEffectPacket() {
    }

    public ClientboundRemoveMobEffectPacket(int entityId, MobEffect effect) {
        this.entityId = entityId;
        this.effect = effect;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.entityId = friendlyByteBuf.readVarInt();
        this.effect = MobEffect.byId(friendlyByteBuf.readUnsignedByte());
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeVarInt(this.entityId);
        buffer.writeByte(MobEffect.getId(this.effect));
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleRemoveMobEffect(this);
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public Entity getEntity(Level level) {
        return level.getEntity(this.entityId);
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public MobEffect getEffect() {
        return this.effect;
    }
}

