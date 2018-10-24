package net.minecraft.world.gen.loot.conditions;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.entity.Entity;
import net.minecraft.resource.Identifier;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameter;
import net.minecraft.world.gen.loot.RandomNumberBounds;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class EntityScoresCondition implements LootEntityProperty {
    private final Map<String, RandomNumberBounds> scores;
    private final LootContext.EntityTarget entity;

    private EntityScoresCondition(Map<String, RandomNumberBounds> map, LootContext.EntityTarget entityTarget) {
        this.scores = ImmutableMap.copyOf(map);
        this.entity = entityTarget;
    }

    @Override
    public Set<LootContextParameter<?>> m_82123560() {
        return ImmutableSet.of(this.entity.m_08857173());
    }

    public boolean test(LootContext lootContext) {
        Entity entity = lootContext.m_16290666(this.entity.m_08857173());
        if (entity == null) {
            return false;
        }

        Scoreboard scoreboard = entity.world.getScoreboard();

        for (Entry<String, RandomNumberBounds> entry : this.scores.entrySet()) {
            if (!this.hasScore(entity, scoreboard, entry.getKey(), entry.getValue())) {
                return false;
            }
        }

        return true;
    }

    protected boolean hasScore(Entity entity, Scoreboard scoreboard, String string, RandomNumberBounds randomNumberBounds) {
        ScoreboardObjective scoreboardObjective = scoreboard.getObjective(string);
        if (scoreboardObjective == null) {
            return false;
        }

        String string2 = entity.getScoreboardName();
        return !scoreboard.hasScore(string2, scoreboardObjective)
            ? false
            : randomNumberBounds.contains(scoreboard.getScore(string2, scoreboardObjective).get());
    }

    public static class Serializer extends LootEntityProperty.C_76358819<EntityScoresCondition> {
        protected Serializer() {
            super(new Identifier("entity_scores"), EntityScoresCondition.class);
        }

        public void m_38359377(JsonObject jsonObject, EntityScoresCondition entityScoresCondition, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject2 = new JsonObject();

            for (Entry<String, RandomNumberBounds> entry : entityScoresCondition.scores.entrySet()) {
                jsonObject2.add(entry.getKey(), jsonSerializationContext.serialize(entry.getValue()));
            }

            jsonObject.add("scores", jsonObject2);
            jsonObject.add("entity", jsonSerializationContext.serialize(entityScoresCondition.entity));
        }

        public EntityScoresCondition m_49861760(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            Set<Entry<String, JsonElement>> set = JsonUtils.getJsonObject(jsonObject, "scores").entrySet();
            Map<String, RandomNumberBounds> map = Maps.newLinkedHashMap();

            for (Entry<String, JsonElement> entry : set) {
                map.put(entry.getKey(), JsonUtils.deserialize(entry.getValue(), "score", jsonDeserializationContext, RandomNumberBounds.class));
            }

            return new EntityScoresCondition(map, JsonUtils.deserialize(jsonObject, "entity", jsonDeserializationContext, LootContext.EntityTarget.class));
        }
    }
}

