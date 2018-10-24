package net.minecraft.advancement.criterion;

import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.util.Collections;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.registry.Registry;

public class EffectsPredicate {
    public static final EffectsPredicate ANY = new EffectsPredicate(Collections.emptyMap());
    private final Map<StatusEffect, EffectsPredicate.EffectPredicate> effects;

    public EffectsPredicate(Map<StatusEffect, EffectsPredicate.EffectPredicate> map) {
        this.effects = map;
    }

    public static EffectsPredicate effects() {
        return new EffectsPredicate(Maps.newHashMap());
    }

    public EffectsPredicate and(StatusEffect statusEffect) {
        this.effects.put(statusEffect, new EffectsPredicate.EffectPredicate());
        return this;
    }

    public boolean matches(Entity entity) {
        if (this == ANY) {
            return true;
        } else {
            return entity instanceof LivingEntity ? this.matches(((LivingEntity)entity).getEffects()) : false;
        }
    }

    public boolean matches(LivingEntity livingEntity) {
        return this == ANY ? true : this.matches(livingEntity.getEffects());
    }

    public boolean matches(Map<StatusEffect, StatusEffectInstance> map) {
        if (this == ANY) {
            return true;
        }

        for (Entry<StatusEffect, EffectsPredicate.EffectPredicate> entry : this.effects.entrySet()) {
            StatusEffectInstance statusEffectInstance = map.get(entry.getKey());
            if (!entry.getValue().matches(statusEffectInstance)) {
                return false;
            }
        }

        return true;
    }

    public static EffectsPredicate fromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "effects");
            Map<StatusEffect, EffectsPredicate.EffectPredicate> map = Maps.newHashMap();

            for (Entry<String, JsonElement> entry : jsonObject.entrySet()) {
                Identifier identifier = new Identifier(entry.getKey());
                StatusEffect statusEffect = Registry.STATUS_EFFECT.getOrDefault(identifier);
                if (statusEffect == null) {
                    throw new JsonSyntaxException("Unknown effect '" + identifier + "'");
                }

                EffectsPredicate.EffectPredicate effectPredicate = EffectsPredicate.EffectPredicate.fromJson(
                    JsonUtils.asJsonObject(entry.getValue(), entry.getKey())
                );
                map.put(statusEffect, effectPredicate);
            }

            return new EffectsPredicate(map);
        } else {
            return ANY;
        }
    }

    public JsonElement toJson() {
        if (this == ANY) {
            return JsonNull.INSTANCE;
        }

        JsonObject jsonObject = new JsonObject();

        for (Entry<StatusEffect, EffectsPredicate.EffectPredicate> entry : this.effects.entrySet()) {
            jsonObject.add(Registry.STATUS_EFFECT.getKey(entry.getKey()).toString(), entry.getValue().toJson());
        }

        return jsonObject;
    }

    public static class EffectPredicate {
        private final NumberPredicate.Ints amplifier;
        private final NumberPredicate.Ints duration;
        @Nullable
        private final Boolean ambient;
        @Nullable
        private final Boolean visible;

        public EffectPredicate(NumberPredicate.Ints ints, NumberPredicate.Ints ints2, @Nullable Boolean boolean_, @Nullable Boolean boolean_2) {
            this.amplifier = ints;
            this.duration = ints2;
            this.ambient = boolean_;
            this.visible = boolean_2;
        }

        public EffectPredicate() {
            this(NumberPredicate.Ints.ANY, NumberPredicate.Ints.ANY, null, null);
        }

        public boolean matches(@Nullable StatusEffectInstance statusEffectInstance) {
            if (statusEffectInstance == null) {
                return false;
            } else if (!this.amplifier.test(statusEffectInstance.getAmplifier())) {
                return false;
            } else if (!this.duration.test(statusEffectInstance.getDuration())) {
                return false;
            } else {
                return this.ambient != null && this.ambient != statusEffectInstance.isAmbient()
                    ? false
                    : this.visible == null || this.visible == statusEffectInstance.hasParticles();
            }
        }

        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("amplifier", this.amplifier.toJson());
            jsonObject.add("duration", this.duration.toJson());
            jsonObject.addProperty("ambient", this.ambient);
            jsonObject.addProperty("visible", this.visible);
            return jsonObject;
        }

        public static EffectsPredicate.EffectPredicate fromJson(JsonObject jsonObject) {
            NumberPredicate.Ints ints = NumberPredicate.Ints.fromJson(jsonObject.get("amplifier"));
            NumberPredicate.Ints ints2 = NumberPredicate.Ints.fromJson(jsonObject.get("duration"));
            Boolean boolean_ = jsonObject.has("ambient") ? JsonUtils.getBoolean(jsonObject, "ambient") : null;
            Boolean boolean_2 = jsonObject.has("visible") ? JsonUtils.getBoolean(jsonObject, "visible") : null;
            return new EffectsPredicate.EffectPredicate(ints, ints2, boolean_, boolean_2);
        }
    }
}

