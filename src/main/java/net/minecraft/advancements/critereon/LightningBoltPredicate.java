package net.minecraft.advancements.critereon;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.BiFunction;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.phys.Vec3;

public record LightningBoltPredicate(MinMaxBounds.Ints blocksSetOnFire, Optional<EntityPredicate> entityStruck) implements EntitySubPredicate {
    public static final MapCodec<LightningBoltPredicate> CODEC = RecordCodecBuilder.mapCodec((instance) -> {
        return instance.group(ExtraCodecs.strictOptionalField(MinMaxBounds.Ints.CODEC, "blocks_set_on_fire", MinMaxBounds.Ints.ANY).forGetter(LightningBoltPredicate::blocksSetOnFire), ExtraCodecs.strictOptionalField(EntityPredicate.CODEC, "entity_struck").forGetter(LightningBoltPredicate::entityStruck)).apply(instance, (BiFunction)(LightningBoltPredicate::new));
    });

    public LightningBoltPredicate(MinMaxBounds.Ints ints, Optional<EntityPredicate> optional) {
        this.blocksSetOnFire = ints;
        this.entityStruck = optional;
    }

    public static LightningBoltPredicate blockSetOnFire(MinMaxBounds.Ints ints) {
        return new LightningBoltPredicate(ints, Optional.empty());
    }

    public EntitySubPredicate.Type type() {
        return EntitySubPredicate.Types.LIGHTNING;
    }

    public boolean matches(Entity entity, ServerLevel serverLevel, @Nullable Vec3 vec3) {
        if (!(entity instanceof LightningBolt lightningBolt2)) {
            return false;
        } else {
            return this.blocksSetOnFire.matches(lightningBolt2.getBlocksSetOnFire()) && (this.entityStruck.isEmpty() || lightningBolt2.getHitEntities().anyMatch((entityx) -> {
                return ((EntityPredicate)this.entityStruck.get()).matches(serverLevel, vec3, entityx);
            }));
        }
    }

    public MinMaxBounds.Ints blocksSetOnFire() {
        return this.blocksSetOnFire;
    }

    public Optional<EntityPredicate> entityStruck() {
        return this.entityStruck;
    }
}

