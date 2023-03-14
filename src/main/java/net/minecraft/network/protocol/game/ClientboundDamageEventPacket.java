package net.minecraft.network.protocol.game;

import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public record ClientboundDamageEventPacket(int entityId, int sourceTypeId, int sourceCauseId, int sourceDirectId, Optional<Vec3> sourcePosition)
    implements Packet<ClientGamePacketListener> {
    public ClientboundDamageEventPacket(Entity entity, DamageSource damageSource) {
        this(
            entity.getId(),
            entity.getLevel().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getId(damageSource.type()),
            damageSource.getEntity() != null ? damageSource.getEntity().getId() : -1,
            damageSource.getDirectEntity() != null ? damageSource.getDirectEntity().getId() : -1,
            Optional.ofNullable(damageSource.sourcePositionRaw())
        );
    }

    public ClientboundDamageEventPacket(FriendlyByteBuf buffer) {
        this(
            buffer.readVarInt(),
            buffer.readVarInt(),
            readOptionalEntityId(buffer),
            readOptionalEntityId(buffer),
            buffer.readOptional(friendlyByteBuf -> new Vec3(friendlyByteBuf.readDouble(), friendlyByteBuf.readDouble(), friendlyByteBuf.readDouble()))
        );
    }

    private static void writeOptionalEntityId(FriendlyByteBuf buffer, int optionalEntityId) {
        buffer.writeVarInt(optionalEntityId + 1);
    }

    private static int readOptionalEntityId(FriendlyByteBuf buffer) {
        return buffer.readVarInt() - 1;
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.entityId);
        buffer.writeVarInt(this.sourceTypeId);
        writeOptionalEntityId(buffer, this.sourceCauseId);
        writeOptionalEntityId(buffer, this.sourceDirectId);
        buffer.writeOptional(this.sourcePosition, (bufferx, vec3) -> {
            bufferx.writeDouble(vec3.x());
            bufferx.writeDouble(vec3.y());
            bufferx.writeDouble(vec3.z());
        });
    }

    /**
     * Passes this Packet on to the PacketListener for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleDamageEvent(this);
    }

    public DamageSource getSource(Level level) {
        Holder<DamageType> holder = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolder(this.sourceTypeId).get();
        if (this.sourcePosition.isPresent()) {
            return new DamageSource(holder, this.sourcePosition.get());
        }

        Entity entity = level.getEntity(this.sourceCauseId);
        Entity entity2 = level.getEntity(this.sourceDirectId);
        return new DamageSource(holder, entity2, entity);
    }
}

