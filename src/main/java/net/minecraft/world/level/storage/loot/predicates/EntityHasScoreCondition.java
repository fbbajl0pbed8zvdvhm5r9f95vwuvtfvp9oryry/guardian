package net.minecraft.world.level.storage.loot.predicates;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.IntRange;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;

public class EntityHasScoreCondition implements LootItemCondition {
    private final Map<String, IntRange> scores;
    private final LootContext.EntityTarget entityTarget;

    private EntityHasScoreCondition(Map<String, IntRange> map, LootContext.EntityTarget entityTarget) {
        this.scores = ImmutableMap.copyOf(map);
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
            Scoreboard scoreboard = entity.level.getScoreboard();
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

    public static class Serializer implements net.minecraft.world.level.storage.loot.Serializer<EntityHasScoreCondition> {
        public void serialize(JsonObject jsonObject, EntityHasScoreCondition entityHasScoreCondition, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject2 = new JsonObject();
            Iterator var5 = entityHasScoreCondition.scores.entrySet().iterator();

            while(var5.hasNext()) {
                Map.Entry<String, IntRange> entry = (Map.Entry)var5.next();
                jsonObject2.add((String)entry.getKey(), jsonSerializationContext.serialize(entry.getValue()));
            }

            jsonObject.add("scores", jsonObject2);
            jsonObject.add("entity", jsonSerializationContext.serialize(entityHasScoreCondition.entityTarget));
        }

        public EntityHasScoreCondition deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            Set<Map.Entry<String, JsonElement>> set = GsonHelper.getAsJsonObject(jsonObject, "scores").entrySet();
            Map<String, IntRange> map = Maps.newLinkedHashMap();
            Iterator var5 = set.iterator();

            while(var5.hasNext()) {
                Map.Entry<String, JsonElement> entry = (Map.Entry)var5.next();
                map.put(entry.getKey(), GsonHelper.convertToObject((JsonElement)entry.getValue(), "score", jsonDeserializationContext, IntRange.class));
            }

            return new EntityHasScoreCondition(map, (LootContext.EntityTarget)GsonHelper.getAsObject(jsonObject, "entity", jsonDeserializationContext, LootContext.EntityTarget.class));
        }
    }

    public static class Builder implements LootItemCondition.Builder {
        private final Map<String, IntRange> scores = Maps.newHashMap();
        private final LootContext.EntityTarget entityTarget;

        public Builder(LootContext.EntityTarget entityTarget) {
            this.entityTarget = entityTarget;
        }

        public Builder withScore(String string, IntRange intRange) {
            this.scores.put(string, intRange);
            return this;
        }

        public LootItemCondition build() {
            return new EntityHasScoreCondition(this.scores, this.entityTarget);
        }
    }
}

