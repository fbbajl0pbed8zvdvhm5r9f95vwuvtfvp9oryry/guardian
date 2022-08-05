package net.minecraft.network.protocol.game;

import javax.annotation.Nullable;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

public class ClientboundUpdateMobEffectPacket implements Packet<ClientGamePacketListener> {
    private static final short LONG_DURATION_THRESHOLD = 32767;
    private static final int FLAG_AMBIENT = 1;
    private static final int FLAG_VISIBLE = 2;
    private static final int FLAG_SHOW_ICON = 4;
    private final int entityId;
    private final MobEffect effect;
    private final byte effectAmplifier;
    private final int effectDurationTicks;
    private final byte flags;
    @Nullable
    private final MobEffectInstance.FactorData factorData;

    public ClientboundUpdateMobEffectPacket(int entityId, MobEffectInstance effectInstance) {
        this.entityId = entityId;
        this.effect = effectInstance.getEffect();
        this.effectAmplifier = (byte)(effectInstance.getAmplifier() & 0xFF);
        this.effectDurationTicks = effectInstance.getDuration();
        byte b = 0;
        if (effectInstance.isAmbient()) {
            b = (byte)(b | 1);
        }

        if (effectInstance.isVisible()) {
            b = (byte)(b | 2);
        }

        if (effectInstance.showIcon()) {
            b = (byte)(b | 4);
        }

        this.flags = b;
        this.factorData = effectInstance.getFactorData().orElse(null);
    }

    public ClientboundUpdateMobEffectPacket(FriendlyByteBuf buffer) {
        this.entityId = buffer.readVarInt();
        this.effect = buffer.readById(Registry.MOB_EFFECT);
        this.effectAmplifier = buffer.readByte();
        this.effectDurationTicks = buffer.readVarInt();
        this.flags = buffer.readByte();
        this.factorData = buffer.readNullable(friendlyByteBuf -> friendlyByteBuf.readWithCodec(MobEffectInstance.FactorData.CODEC));
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.entityId);
        buffer.writeId(Registry.MOB_EFFECT, this.effect);
        buffer.writeByte(this.effectAmplifier);
        buffer.writeVarInt(this.effectDurationTicks);
        buffer.writeByte(this.flags);
        buffer.writeNullable(this.factorData, (friendlyByteBuf, factorData) -> friendlyByteBuf.writeWithCodec(MobEffectInstance.FactorData.CODEC, factorData));
    }

    public boolean isSuperLongDuration() {
        return this.effectDurationTicks >= 32767;
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleUpdateMobEffect(this);
    }

    public int getEntityId() {
        return this.entityId;
    }

    public MobEffect getEffect() {
        return this.effect;
    }

    public byte getEffectAmplifier() {
        return this.effectAmplifier;
    }

    public int getEffectDurationTicks() {
        return this.effectDurationTicks;
    }

    public boolean isEffectVisible() {
        return (this.flags & 2) == 2;
    }

    public boolean isEffectAmbient() {
        return (this.flags & 1) == 1;
    }

    public boolean effectShowsIcon() {
        return (this.flags & 4) == 4;
    }

    @Nullable
    public MobEffectInstance.FactorData getFactorData() {
        return this.factorData;
    }
}

