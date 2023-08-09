package net.minecraft.world.level.storage.loot.predicates;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.stream.Stream;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.IntRange;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;

public record EntityHasScoreCondition(Map<String, IntRange> scores, LootContext.EntityTarget entityTarget) implements LootItemCondition {
    public static final Codec<EntityHasScoreCondition> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.unboundedMap(Codec.STRING, IntRange.CODEC).fieldOf("scores").forGetter(EntityHasScoreCondition::scores), LootContext.EntityTarget.CODEC.fieldOf("entity").forGetter(EntityHasScoreCondition::entityTarget)).apply(instance, (BiFunction)(EntityHasScoreCondition::new));
    });

    public EntityHasScoreCondition(Map<String, IntRange> map, LootContext.EntityTarget entityTarget) {
        this.scores = map;
        this.entityTarget = entityTarget;
    }

    public LootItemConditionType getType() {
        return LootItemConditions.ENTITY_SCORES;
    }

    public Set<LootContextParam<?>> getReferencedContextParams() {
        return (Set)Stream.concat(Stream.of(this.entityTarget.getParam()), this.scores.values().stream().flatMap((intRange) -> {
            return intRange.getReferencedContextParams().stream();
        })).collect(ImmutableSet.toImmutableSet());
    }

    public boolean test(LootContext lootContext) {
        Entity entity = (Entity)lootContext.getParamOrNull(this.entityTarget.getParam());
        if (entity == null) {
            return false;
        } else {
            Scoreboard scoreboard = entity.level().getScoreboard();
            Iterator var4 = this.scores.entrySet().iterator();

            Map.Entry entry;
            do {
                if (!var4.hasNext()) {
                    return true;
                }

                entry = (Map.Entry)var4.next();
            } while(this.hasScore(lootContext, entity, scoreboard, (String)entry.getKey(), (IntRange)entry.getValue()));

            return false;
        }
    }

    protected boolean hasScore(LootContext lootContext, Entity entity, Scoreboard scoreboard, String string, IntRange intRange) {
        Objective objective = scoreboard.getObjective(string);
        if (objective == null) {
            return false;
        } else {
            String string2 = entity.getScoreboardName();
            return !scoreboard.hasPlayerScore(string2, objective) ? false : intRange.test(lootContext, scoreboard.getOrCreatePlayerScore(string2, objective).getScore());
        }
    }

    public static Builder hasScores(LootContext.EntityTarget entityTarget) {
        return new Builder(entityTarget);
    }

    public Map<String, IntRange> scores() {
        return this.scores;
    }

    public LootContext.EntityTarget entityTarget() {
        return this.entityTarget;
    }

    public static class Builder implements LootItemCondition.Builder {
        private final ImmutableMap.Builder<String, IntRange> scores = ImmutableMap.builder();
        private final LootContext.EntityTarget entityTarget;

        public Builder(LootContext.EntityTarget entityTarget) {
            this.entityTarget = entityTarget;
        }

        public Builder withScore(String string, IntRange intRange) {
            this.scores.put(string, intRange);
            return this;
        }

        public LootItemCondition build() {
            return new EntityHasScoreCondition(this.scores.build(), this.entityTarget);
        }
    }
}

