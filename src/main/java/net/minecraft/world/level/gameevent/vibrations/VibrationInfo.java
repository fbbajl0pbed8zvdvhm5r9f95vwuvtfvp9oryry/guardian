package net.minecraft.world.level.gameevent.vibrations;

import com.mojang.datafixers.util.Function5;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

public record VibrationInfo(GameEvent gameEvent, float distance, Vec3 pos, @Nullable UUID uuid, @Nullable UUID projectileOwnerUuid, @Nullable Entity entity) {
    public static final Codec<VibrationInfo> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(BuiltInRegistries.GAME_EVENT.byNameCodec().fieldOf("game_event").forGetter(VibrationInfo::gameEvent), Codec.floatRange(0.0F, Float.MAX_VALUE).fieldOf("distance").forGetter(VibrationInfo::distance), Vec3.CODEC.fieldOf("pos").forGetter(VibrationInfo::pos), UUIDUtil.CODEC.optionalFieldOf("source").forGetter((vibrationInfo) -> {
            return Optional.ofNullable(vibrationInfo.uuid());
        }), UUIDUtil.CODEC.optionalFieldOf("projectile_owner").forGetter((vibrationInfo) -> {
            return Optional.ofNullable(vibrationInfo.projectileOwnerUuid());
        })).apply(instance, (Function5)((gameEvent, float_, vec3, optional, optional2) -> {
            return new VibrationInfo(gameEvent, float_, vec3, (UUID)optional.orElse((Object)null), (UUID)optional2.orElse((Object)null));
        }));
    });

    public VibrationInfo(GameEvent gameEvent, float f, Vec3 vec3, @Nullable UUID uUID, @Nullable UUID uUID2) {
        this(gameEvent, f, vec3, uUID, uUID2, (Entity)null);
    }

    public VibrationInfo(GameEvent gameEvent, float f, Vec3 vec3, @Nullable Entity entity) {
        this(gameEvent, f, vec3, entity == null ? null : entity.getUUID(), getProjectileOwner(entity), entity);
    }

    public VibrationInfo(GameEvent gameEvent, float f, Vec3 vec3, @Nullable UUID uUID, @Nullable UUID uUID2, @Nullable Entity entity) {
        this.gameEvent = gameEvent;
        this.distance = f;
        this.pos = vec3;
        this.uuid = uUID;
        this.projectileOwnerUuid = uUID2;
        this.entity = entity;
    }

    @Nullable
    private static UUID getProjectileOwner(@Nullable Entity entity) {
        if (entity instanceof Projectile projectile) {
            if (projectile.getOwner() != null) {
                return projectile.getOwner().getUUID();
            }
        }

        return null;
    }

    public Optional<Entity> getEntity(ServerLevel serverLevel) {
        return Optional.ofNullable(this.entity).or(() -> {
            Optional var10000 = Optional.ofNullable(this.uuid);
            Objects.requireNonNull(serverLevel);
            return var10000.map(serverLevel::getEntity);
        });
    }

    public Optional<Entity> getProjectileOwner(ServerLevel serverLevel) {
        return this.getEntity(serverLevel).filter((entity) -> {
            return entity instanceof Projectile;
        }).map((entity) -> {
            return (Projectile)entity;
        }).map(Projectile::getOwner).or(() -> {
            Optional var10000 = Optional.ofNullable(this.projectileOwnerUuid);
            Objects.requireNonNull(serverLevel);
            return var10000.map(serverLevel::getEntity);
        });
    }

    public GameEvent gameEvent() {
        return this.gameEvent;
    }

    public float distance() {
        return this.distance;
    }

    public Vec3 pos() {
        return this.pos;
    }

    @Nullable
    public UUID uuid() {
        return this.uuid;
    }

    @Nullable
    public UUID projectileOwnerUuid() {
        return this.projectileOwnerUuid;
    }

    @Nullable
    public Entity entity() {
        return this.entity;
    }
}

