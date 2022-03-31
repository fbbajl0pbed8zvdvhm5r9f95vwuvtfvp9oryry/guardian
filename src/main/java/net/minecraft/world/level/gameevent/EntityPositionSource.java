package net.minecraft.world.level.gameevent;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class EntityPositionSource implements PositionSource {
    public static final Codec<EntityPositionSource> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(ExtraCodecs.UUID.fieldOf("source_entity").forGetter(EntityPositionSource::getUuid), Codec.FLOAT.fieldOf("y_offset").orElse(0.0F).forGetter((entityPositionSource) -> {
            return entityPositionSource.yOffset;
        })).apply(instance, (BiFunction)((uUID, float_) -> {
            return new EntityPositionSource(Either.right(Either.left(uUID)), float_);
        }));
    });
    private Either<Entity, Either<UUID, Integer>> entityOrUuidOrId;
    final float yOffset;

    public EntityPositionSource(Entity entity, float f) {
        this(Either.left(entity), f);
    }

    EntityPositionSource(Either<Entity, Either<UUID, Integer>> either, float f) {
        this.entityOrUuidOrId = either;
        this.yOffset = f;
    }

    public Optional<Vec3> getPosition(Level level) {
        if (this.entityOrUuidOrId.left().isEmpty()) {
            this.resolveEntity(level);
        }

        return this.entityOrUuidOrId.left().map((entity) -> {
            return entity.position().add(0.0, (double)this.yOffset, 0.0);
        });
    }

    private void resolveEntity(Level level) {
        ((Optional)this.entityOrUuidOrId.map(Optional::of, (either) -> {
            Function var10001 = (uUID) -> {
                Entity var10000;
                if (level instanceof ServerLevel serverLevel) {
                    var10000 = serverLevel.getEntity(uUID);
                } else {
                    var10000 = null;
                }

                return var10000;
            };
            Objects.requireNonNull(level);
            return Optional.ofNullable((Entity)either.map(var10001, level::getEntity));
        })).ifPresent((entity) -> {
            this.entityOrUuidOrId = Either.left(entity);
        });
    }

    private UUID getUuid() {
        return (UUID)this.entityOrUuidOrId.map(Entity::getUUID, (either) -> {
            return (UUID)either.map(Function.identity(), (integer) -> {
                throw new RuntimeException("Unable to get entityId from uuid");
            });
        });
    }

    int getId() {
        return (Integer)this.entityOrUuidOrId.map(Entity::getId, (either) -> {
            return (Integer)either.map((uUID) -> {
                throw new IllegalStateException("Unable to get entityId from uuid");
            }, Function.identity());
        });
    }

    public PositionSourceType<?> getType() {
        return PositionSourceType.ENTITY;
    }

    public static class Type implements PositionSourceType<EntityPositionSource> {
        public EntityPositionSource read(FriendlyByteBuf friendlyByteBuf) {
            return new EntityPositionSource(Either.right(Either.right(friendlyByteBuf.readVarInt())), friendlyByteBuf.readFloat());
        }

        public void write(FriendlyByteBuf friendlyByteBuf, EntityPositionSource entityPositionSource) {
            friendlyByteBuf.writeVarInt(entityPositionSource.getId());
            friendlyByteBuf.writeFloat(entityPositionSource.yOffset);
        }

        public Codec<EntityPositionSource> codec() {
            return EntityPositionSource.CODEC;
        }
    }
}

