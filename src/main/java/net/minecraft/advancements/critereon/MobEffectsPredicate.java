package net.minecraft.advancements.critereon;

import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.datafixers.util.Function4;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public record MobEffectsPredicate(Map<Holder<MobEffect>, MobEffectInstancePredicate> effectMap) {
    public static final Codec<MobEffectsPredicate> CODEC;

    public MobEffectsPredicate(Map<Holder<MobEffect>, MobEffectInstancePredicate> map) {
        this.effectMap = map;
    }

    public boolean matches(Entity entity) {
        boolean var10000;
        if (entity instanceof LivingEntity livingEntity) {
            if (this.matches(livingEntity.getActiveEffectsMap())) {
                var10000 = true;
                return var10000;
            }
        }

        var10000 = false;
        return var10000;
    }

    public boolean matches(LivingEntity livingEntity) {
        return this.matches(livingEntity.getActiveEffectsMap());
    }

    public boolean matches(Map<MobEffect, MobEffectInstance> map) {
        Iterator var2 = this.effectMap.entrySet().iterator();

        Map.Entry entry;
        MobEffectInstance mobEffectInstance;
        do {
            if (!var2.hasNext()) {
                return true;
            }

            entry = (Map.Entry)var2.next();
            mobEffectInstance = (MobEffectInstance)map.get(((Holder)entry.getKey()).value());
        } while(((MobEffectInstancePredicate)entry.getValue()).matches(mobEffectInstance));

        return false;
    }

    public static Optional<MobEffectsPredicate> fromJson(@Nullable JsonElement jsonElement) {
        return jsonElement != null && !jsonElement.isJsonNull() ? Optional.of((MobEffectsPredicate)Util.getOrThrow(CODEC.parse(JsonOps.INSTANCE, jsonElement), JsonParseException::new)) : Optional.empty();
    }

    public JsonElement serializeToJson() {
        return (JsonElement)Util.getOrThrow(CODEC.encodeStart(JsonOps.INSTANCE, this), IllegalStateException::new);
    }

    public Map<Holder<MobEffect>, MobEffectInstancePredicate> effectMap() {
        return this.effectMap;
    }

    static {
        CODEC = Codec.unboundedMap(BuiltInRegistries.MOB_EFFECT.holderByNameCodec(), MobEffectsPredicate.MobEffectInstancePredicate.CODEC).xmap(MobEffectsPredicate::new, MobEffectsPredicate::effectMap);
    }

    public static record MobEffectInstancePredicate(MinMaxBounds.Ints amplifier, MinMaxBounds.Ints duration, Optional<Boolean> ambient, Optional<Boolean> visible) {
        public static final Codec<MobEffectInstancePredicate> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(ExtraCodecs.strictOptionalField(MinMaxBounds.Ints.CODEC, "amplifier", MinMaxBounds.Ints.ANY).forGetter(MobEffectInstancePredicate::amplifier), ExtraCodecs.strictOptionalField(MinMaxBounds.Ints.CODEC, "duration", MinMaxBounds.Ints.ANY).forGetter(MobEffectInstancePredicate::duration), ExtraCodecs.strictOptionalField(Codec.BOOL, "ambient").forGetter(MobEffectInstancePredicate::ambient), ExtraCodecs.strictOptionalField(Codec.BOOL, "visible").forGetter(MobEffectInstancePredicate::visible)).apply(instance, (Function4)(MobEffectInstancePredicate::new));
        });

        public MobEffectInstancePredicate() {
            this(MinMaxBounds.Ints.ANY, MinMaxBounds.Ints.ANY, Optional.empty(), Optional.empty());
        }

        public MobEffectInstancePredicate(MinMaxBounds.Ints ints, MinMaxBounds.Ints ints2, Optional<Boolean> optional, Optional<Boolean> optional2) {
            this.amplifier = ints;
            this.duration = ints2;
            this.ambient = optional;
            this.visible = optional2;
        }

        public boolean matches(@Nullable MobEffectInstance mobEffectInstance) {
            if (mobEffectInstance == null) {
                return false;
            } else if (!this.amplifier.matches(mobEffectInstance.getAmplifier())) {
                return false;
            } else if (!this.duration.matches(mobEffectInstance.getDuration())) {
                return false;
            } else if (this.ambient.isPresent() && (Boolean)this.ambient.get() != mobEffectInstance.isAmbient()) {
                return false;
            } else {
                return !this.visible.isPresent() || (Boolean)this.visible.get() == mobEffectInstance.isVisible();
            }
        }

        public MinMaxBounds.Ints amplifier() {
            return this.amplifier;
        }

        public MinMaxBounds.Ints duration() {
            return this.duration;
        }

        public Optional<Boolean> ambient() {
            return this.ambient;
        }

        public Optional<Boolean> visible() {
            return this.visible;
        }
    }

    public static class Builder {
        private final ImmutableMap.Builder<Holder<MobEffect>, MobEffectInstancePredicate> effectMap = ImmutableMap.builder();

        public static Builder effects() {
            return new Builder();
        }

        public Builder and(MobEffect mobEffect) {
            this.effectMap.put(mobEffect.builtInRegistryHolder(), new MobEffectInstancePredicate());
            return this;
        }

        public Builder and(MobEffect mobEffect, MobEffectInstancePredicate mobEffectInstancePredicate) {
            this.effectMap.put(mobEffect.builtInRegistryHolder(), mobEffectInstancePredicate);
            return this;
        }

        public Optional<MobEffectsPredicate> build() {
            ImmutableMap<Holder<MobEffect>, MobEffectInstancePredicate> immutableMap = this.effectMap.build();
            return immutableMap.isEmpty() ? Optional.empty() : Optional.of(new MobEffectsPredicate(immutableMap));
        }
    }
}

