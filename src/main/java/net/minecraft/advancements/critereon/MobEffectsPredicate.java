package net.minecraft.advancements.critereon;

import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class MobEffectsPredicate {
    public static final MobEffectsPredicate ANY = new MobEffectsPredicate(Collections.emptyMap());
    private final Map<MobEffect, MobEffectInstancePredicate> effects;

    public MobEffectsPredicate(Map<MobEffect, MobEffectInstancePredicate> map) {
        this.effects = map;
    }

    public static MobEffectsPredicate effects() {
        return new MobEffectsPredicate(Maps.newLinkedHashMap());
    }

    public MobEffectsPredicate and(MobEffect mobEffect) {
        this.effects.put(mobEffect, new MobEffectInstancePredicate());
        return this;
    }

    public MobEffectsPredicate and(MobEffect mobEffect, MobEffectInstancePredicate mobEffectInstancePredicate) {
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

    public boolean matches(LivingEntity livingEntity) {
        return this == ANY ? true : this.matches(livingEntity.getActiveEffectsMap());
    }

    public boolean matches(Map<MobEffect, MobEffectInstance> map) {
        if (this == ANY) {
            return true;
        } else {
            Iterator var2 = this.effects.entrySet().iterator();

            Map.Entry entry;
            MobEffectInstance mobEffectInstance;
            do {
                if (!var2.hasNext()) {
                    return true;
                }

                entry = (Map.Entry)var2.next();
                mobEffectInstance = (MobEffectInstance)map.get(entry.getKey());
            } while(((MobEffectInstancePredicate)entry.getValue()).matches(mobEffectInstance));

            return false;
        }
    }

    public static MobEffectsPredicate fromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            JsonObject jsonObject = GsonHelper.convertToJsonObject(jsonElement, "effects");
            Map<MobEffect, MobEffectInstancePredicate> map = Maps.newLinkedHashMap();
            Iterator var3 = jsonObject.entrySet().iterator();

            while(var3.hasNext()) {
                Map.Entry<String, JsonElement> entry = (Map.Entry)var3.next();
                ResourceLocation resourceLocation = new ResourceLocation((String)entry.getKey());
                MobEffect mobEffect = (MobEffect)BuiltInRegistries.MOB_EFFECT.getOptional(resourceLocation).orElseThrow(() -> {
                    return new JsonSyntaxException("Unknown effect '" + resourceLocation + "'");
                });
                MobEffectInstancePredicate mobEffectInstancePredicate = MobEffectsPredicate.MobEffectInstancePredicate.fromJson(GsonHelper.convertToJsonObject((JsonElement)entry.getValue(), (String)entry.getKey()));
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
        } else {
            JsonObject jsonObject = new JsonObject();
            Iterator var2 = this.effects.entrySet().iterator();

            while(var2.hasNext()) {
                Map.Entry<MobEffect, MobEffectInstancePredicate> entry = (Map.Entry)var2.next();
                jsonObject.add(BuiltInRegistries.MOB_EFFECT.getKey((MobEffect)entry.getKey()).toString(), ((MobEffectInstancePredicate)entry.getValue()).serializeToJson());
            }

            return jsonObject;
        }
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
            this(MinMaxBounds.Ints.ANY, MinMaxBounds.Ints.ANY, (Boolean)null, (Boolean)null);
        }

        public boolean matches(@Nullable MobEffectInstance mobEffectInstance) {
            if (mobEffectInstance == null) {
                return false;
            } else if (!this.amplifier.matches(mobEffectInstance.getAmplifier())) {
                return false;
            } else if (!this.duration.matches(mobEffectInstance.getDuration())) {
                return false;
            } else if (this.ambient != null && this.ambient != mobEffectInstance.isAmbient()) {
                return false;
            } else {
                return this.visible == null || this.visible == mobEffectInstance.isVisible();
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

        public static MobEffectInstancePredicate fromJson(JsonObject jsonObject) {
            MinMaxBounds.Ints ints = MinMaxBounds.Ints.fromJson(jsonObject.get("amplifier"));
            MinMaxBounds.Ints ints2 = MinMaxBounds.Ints.fromJson(jsonObject.get("duration"));
            Boolean boolean_ = jsonObject.has("ambient") ? GsonHelper.getAsBoolean(jsonObject, "ambient") : null;
            Boolean boolean_2 = jsonObject.has("visible") ? GsonHelper.getAsBoolean(jsonObject, "visible") : null;
            return new MobEffectInstancePredicate(ints, ints2, boolean_, boolean_2);
        }
    }
}

