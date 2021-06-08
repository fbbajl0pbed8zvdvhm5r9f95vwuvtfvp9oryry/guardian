package net.minecraft.advancements.critereon;

import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.util.Collections;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class MobEffectsPredicate {
    public static final MobEffectsPredicate ANY = new MobEffectsPredicate(Collections.emptyMap());
    private final Map<MobEffect, MobEffectsPredicate.MobEffectInstancePredicate> effects;

    public MobEffectsPredicate(Map<MobEffect, MobEffectsPredicate.MobEffectInstancePredicate> map) {
        this.effects = map;
    }

    public static MobEffectsPredicate effects() {
        return new MobEffectsPredicate(Maps.newLinkedHashMap());
    }

    public MobEffectsPredicate and(MobEffect effect) {
        this.effects.put(effect, new MobEffectsPredicate.MobEffectInstancePredicate());
        return this;
    }

    public MobEffectsPredicate and(MobEffect mobEffect, MobEffectsPredicate.MobEffectInstancePredicate mobEffectInstancePredicate) {
        this.effects.put(mobEffect, mobEffectInstancePredicate);
        return this;
    }

    public boolean matches(Entity entity) {
        if (this == ANY) {
            return true;
        } else {
            return entity instanceof LivingEntity ? this.matches(((LivingEntity)entity).getActiveEffectsMap()) : false;
        }
    }

    public boolean matches(LivingEntity entity) {
        return this == ANY ? true : this.matches(entity.getActiveEffectsMap());
    }

    public boolean matches(Map<MobEffect, MobEffectInstance> potions) {
        if (this == ANY) {
            return true;
        }

        for (Entry<MobEffect, MobEffectsPredicate.MobEffectInstancePredicate> entry : this.effects.entrySet()) {
            MobEffectInstance mobEffectInstance = potions.get(entry.getKey());
            if (!entry.getValue().matches(mobEffectInstance)) {
                return false;
            }
        }

        return true;
    }

    public static MobEffectsPredicate fromJson(@Nullable JsonElement element) {
        if (element != null && !element.isJsonNull()) {
            JsonObject jsonObject = GsonHelper.convertToJsonObject(element, "effects");
            Map<MobEffect, MobEffectsPredicate.MobEffectInstancePredicate> map = Maps.newLinkedHashMap();

            for (Entry<String, JsonElement> entry : jsonObject.entrySet()) {
                ResourceLocation resourceLocation = new ResourceLocation(entry.getKey());
                MobEffect mobEffect = Registry.MOB_EFFECT
                    .getOptional(resourceLocation)
                    .orElseThrow(() -> new JsonSyntaxException("Unknown effect '" + resourceLocation + "'"));
                MobEffectsPredicate.MobEffectInstancePredicate mobEffectInstancePredicate = MobEffectsPredicate.MobEffectInstancePredicate.fromJson(
                    GsonHelper.convertToJsonObject(entry.getValue(), entry.getKey())
                );
                map.put(mobEffect, mobEffectInstancePredicate);
            }

            return new MobEffectsPredicate(map);
        } else {
            return ANY;
        }
    }

    public JsonElement serializeToJson() {
        if (this == ANY) {
            return JsonNull.INSTANCE;
        }

        JsonObject jsonObject = new JsonObject();

        for (Entry<MobEffect, MobEffectsPredicate.MobEffectInstancePredicate> entry : this.effects.entrySet()) {
            jsonObject.add(Registry.MOB_EFFECT.getKey(entry.getKey()).toString(), entry.getValue().serializeToJson());
        }

        return jsonObject;
    }

    public static class MobEffectInstancePredicate {
        private final MinMaxBounds.Ints amplifier;
        private final MinMaxBounds.Ints duration;
        @Nullable
        private final Boolean ambient;
        @Nullable
        private final Boolean visible;

        public MobEffectInstancePredicate(MinMaxBounds.Ints ints, MinMaxBounds.Ints ints2, @Nullable Boolean boolean_, @Nullable Boolean boolean_2) {
            this.amplifier = ints;
            this.duration = ints2;
            this.ambient = boolean_;
            this.visible = boolean_2;
        }

        public MobEffectInstancePredicate() {
            this(MinMaxBounds.Ints.ANY, MinMaxBounds.Ints.ANY, null, null);
        }

        public boolean matches(@Nullable MobEffectInstance effect) {
            if (effect == null) {
                return false;
            } else if (!this.amplifier.matches(effect.getAmplifier())) {
                return false;
            } else if (!this.duration.matches(effect.getDuration())) {
                return false;
            } else {
                return this.ambient != null && this.ambient != effect.isAmbient() ? false : this.visible == null || this.visible == effect.isVisible();
            }
        }

        public JsonElement serializeToJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("amplifier", this.amplifier.serializeToJson());
            jsonObject.add("duration", this.duration.serializeToJson());
            jsonObject.addProperty("ambient", this.ambient);
            jsonObject.addProperty("visible", this.visible);
            return jsonObject;
        }

        public static MobEffectsPredicate.MobEffectInstancePredicate fromJson(JsonObject object) {
            MinMaxBounds.Ints ints = MinMaxBounds.Ints.fromJson(object.get("amplifier"));
            MinMaxBounds.Ints ints2 = MinMaxBounds.Ints.fromJson(object.get("duration"));
            Boolean boolean_ = object.has("ambient") ? GsonHelper.getAsBoolean(object, "ambient") : null;
            Boolean boolean_2 = object.has("visible") ? GsonHelper.getAsBoolean(object, "visible") : null;
            return new MobEffectsPredicate.MobEffectInstancePredicate(ints, ints2, boolean_, boolean_2);
        }
    }
}

