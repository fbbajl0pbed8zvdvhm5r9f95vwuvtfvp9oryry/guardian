package net.minecraft.world.level.storage.loot.predicates;

import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

public record LootItemEntityPropertyCondition(Optional<EntityPredicate> predicate, LootContext.EntityTarget entityTarget) implements LootItemCondition {
    public static final Codec<LootItemEntityPropertyCondition> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(ExtraCodecs.strictOptionalField(EntityPredicate.CODEC, "predicate").forGetter(LootItemEntityPropertyCondition::predicate), LootContext.EntityTarget.CODEC.fieldOf("entity").forGetter(LootItemEntityPropertyCondition::entityTarget)).apply(instance, (BiFunction)(LootItemEntityPropertyCondition::new));
    });

    public LootItemEntityPropertyCondition(Optional<EntityPredicate> optional, LootContext.EntityTarget entityTarget) {
        this.predicate = optional;
        this.entityTarget = entityTarget;
    }

    public LootItemConditionType getType() {
        return LootItemConditions.ENTITY_PROPERTIES;
    }

    public Set<LootContextParam<?>> getReferencedContextParams() {
        return ImmutableSet.of(LootContextParams.ORIGIN, this.entityTarget.getParam());
    }

    public boolean test(LootContext lootContext) {
        Entity entity = (Entity)lootContext.getParamOrNull(this.entityTarget.getParam());
        Vec3 vec3 = (Vec3)lootContext.getParamOrNull(LootContextParams.ORIGIN);
        return this.predicate.isEmpty() || ((EntityPredicate)this.predicate.get()).matches(lootContext.getLevel(), vec3, entity);
    }

    public static LootItemCondition.Builder entityPresent(LootContext.EntityTarget entityTarget) {
        return hasProperties(entityTarget, EntityPredicate.Builder.entity());
    }

    public static LootItemCondition.Builder hasProperties(LootContext.EntityTarget entityTarget, EntityPredicate.Builder builder) {
        return () -> {
            return new LootItemEntityPropertyCondition(Optional.of(builder.build()), entityTarget);
        };
    }

    public static LootItemCondition.Builder hasProperties(LootContext.EntityTarget entityTarget, EntityPredicate entityPredicate) {
        return () -> {
            return new LootItemEntityPropertyCondition(Optional.of(entityPredicate), entityTarget);
        };
    }

    public Optional<EntityPredicate> predicate() {
        return this.predicate;
    }

    public LootContext.EntityTarget entityTarget() {
        return this.entityTarget;
    }
}

