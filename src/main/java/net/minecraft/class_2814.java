package net.minecraft;

import com.google.common.collect.Maps;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;

public class class_2814 implements class_2816 {
    private final Map<String, class_2789> field_13239;
    private final class_2782.class_2784 field_13240;

    public class_2814(Map<String, class_2789> map, class_2782.class_2784 enum_) {
        this.field_13239 = map;
        this.field_13240 = enum_;
    }

    @Override
    public boolean method_12074(Random random, class_2782 lvt2) {
        Entity entity = lvt2.method_11988(this.field_13240);
        if (entity == null) {
            return false;
        }

        Scoreboard scoreboard = entity.world.getScoreboard();

        for (Entry<String, class_2789> entry : this.field_13239.entrySet()) {
            if (!this.method_12070(entity, scoreboard, entry.getKey(), entry.getValue())) {
                return false;
            }
        }

        return true;
    }

    protected boolean method_12070(Entity entity, Scoreboard scoreboard, String string, class_2789 lvt4) {
        ScoreboardObjective scoreboardObjective = scoreboard.getNullableObjective(string);
        if (scoreboardObjective == null) {
            return false;
        }

        String string2 = entity instanceof ServerPlayerEntity ? entity.getTranslationKey() : entity.getEntityName();
        return !scoreboard.playerHasObjective(string2, scoreboardObjective)
            ? false
            : lvt4.inRangeInclusive(scoreboard.getPlayerScore(string2, scoreboardObjective).getScore());
    }

    public static class class_2815 extends class_2816.class_2817<class_2814> {
        protected class_2815() {
            super(new Identifier("entity_scores"), class_2814.class);
        }

        public void method_12072(JsonObject jsonObject, class_2814 lvt2, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject2 = new JsonObject();

            for (Entry<String, class_2789> entry : lvt2.field_13239.entrySet()) {
                jsonObject2.add(entry.getKey(), jsonSerializationContext.serialize(entry.getValue()));
            }

            jsonObject.add("scores", jsonObject2);
            jsonObject.add("entity", jsonSerializationContext.serialize(lvt2.field_13240));
        }

        public class_2814 method_12073(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            Set<Entry<String, JsonElement>> set = JsonHelper.getObject(jsonObject, "scores").entrySet();
            Map<String, class_2789> map = Maps.newLinkedHashMap();

            for (Entry<String, JsonElement> entry : set) {
                map.put(entry.getKey(), JsonHelper.deserialize(entry.getValue(), "score", jsonDeserializationContext, class_2789.class));
            }

            return new class_2814(map, JsonHelper.deserialize(jsonObject, "entity", jsonDeserializationContext, class_2782.class_2784.class));
        }
    }
}

