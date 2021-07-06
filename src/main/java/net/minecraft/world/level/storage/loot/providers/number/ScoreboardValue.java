package net.minecraft.world.level.storage.loot.providers.number;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Set;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.providers.score.ContextScoreboardNameProvider;
import net.minecraft.world.level.storage.loot.providers.score.ScoreboardNameProvider;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;

/**
 * Provides a number by reading the score of a scoreboard member whose name is provided by a {@link ScoreboardNameProvider}.
 * Additionally a scale can be provided, which will be multiplied with the score.
 */
public class ScoreboardValue implements NumberProvider {
    final ScoreboardNameProvider target;
    final String score;
    final float scale;

    ScoreboardValue(ScoreboardNameProvider target, String score, float scale) {
        this.target = target;
        this.score = score;
        this.scale = scale;
    }

    @Override
    public LootNumberProviderType getType() {
        return NumberProviders.SCORE;
    }

    /**
     * Get the parameters used by this object.
     */
    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return this.target.getReferencedContextParams();
    }

    public static ScoreboardValue fromScoreboard(LootContext.EntityTarget entityTarget, String score) {
        return fromScoreboard(entityTarget, score, 1.0F);
    }

    public static ScoreboardValue fromScoreboard(LootContext.EntityTarget entityTarget, String score, float scale) {
        return new ScoreboardValue(ContextScoreboardNameProvider.forTarget(entityTarget), score, scale);
    }

    @Override
    public float getFloat(LootContext lootContext) {
        String string = this.target.getScoreboardName(lootContext);
        if (string == null) {
            return 0.0F;
        } else {
            Scoreboard scoreboard = lootContext.getLevel().getScoreboard();
            Objective objective = scoreboard.getObjective(this.score);
            if (objective == null) {
                return 0.0F;
            } else {
                return !scoreboard.hasPlayerScore(string, objective) ? 0.0F : scoreboard.getOrCreatePlayerScore(string, objective).getScore() * this.scale;
            }
        }
    }

    public static class Serializer implements net.minecraft.world.level.storage.loot.Serializer<ScoreboardValue> {
        public ScoreboardValue deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            String string = GsonHelper.getAsString(jsonObject, "score");
            float f = GsonHelper.getAsFloat(jsonObject, "scale", 1.0F);
            ScoreboardNameProvider scoreboardNameProvider = GsonHelper.getAsObject(
                jsonObject, "target", jsonDeserializationContext, ScoreboardNameProvider.class
            );
            return new ScoreboardValue(scoreboardNameProvider, string, f);
        }

        public void serialize(JsonObject jsonObject, ScoreboardValue scoreboardValue, JsonSerializationContext jsonSerializationContext) {
            jsonObject.addProperty("score", scoreboardValue.score);
            jsonObject.add("target", jsonSerializationContext.serialize(scoreboardValue.target));
            jsonObject.addProperty("scale", scoreboardValue.scale);
        }
    }
}

