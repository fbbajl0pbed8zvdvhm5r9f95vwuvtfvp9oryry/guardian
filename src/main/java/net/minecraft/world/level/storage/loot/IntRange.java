package net.minecraft.world.level.storage.loot;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.ImmutableSet.Builder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import java.util.Objects;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

/**
 * A possibly unbounded range of integers based on {@link LootContext}. Minimum and maximum are given in the form of {@link NumberProvider}s.
 * Minimum and maximum are both optional. If given, they are both inclusive.
 */
public class IntRange {
    @Nullable
    final NumberProvider min;
    @Nullable
    final NumberProvider max;
    private final IntRange.IntLimiter limiter;
    private final IntRange.IntChecker predicate;

    /**
     * The LootContextParams required for this IntRange.
     */
    public Set<LootContextParam<?>> getReferencedContextParams() {
        Builder<LootContextParam<?>> builder = ImmutableSet.builder();
        if (this.min != null) {
            builder.addAll(this.min.getReferencedContextParams());
        }

        if (this.max != null) {
            builder.addAll(this.max.getReferencedContextParams());
        }

        return builder.build();
    }

    IntRange(@Nullable NumberProvider min, @Nullable NumberProvider max) {
        this.min = min;
        this.max = max;
        if (min == null) {
            if (max == null) {
                this.limiter = (lootContext, i) -> i;
                this.predicate = (lootContext, i) -> true;
            } else {
                this.limiter = (lootContext, i) -> Math.min(max.getInt(lootContext), i);
                this.predicate = (lootContext, i) -> i <= max.getInt(lootContext);
            }
        } else if (max == null) {
            this.limiter = (lootContext, i) -> Math.max(min.getInt(lootContext), i);
            this.predicate = (lootContext, i) -> i >= min.getInt(lootContext);
        } else {
            this.limiter = (lootContext, i) -> Mth.clamp(i, min.getInt(lootContext), max.getInt(lootContext));
            this.predicate = (lootContext, i) -> i >= min.getInt(lootContext) && i <= max.getInt(lootContext);
        }
    }

    /**
     * Create an IntRange that contains only exactly the given value.
     */
    public static IntRange exact(int exactValue) {
        ConstantValue constantValue = ConstantValue.exactly(exactValue);
        return new IntRange(constantValue, constantValue);
    }

    /**
     * Create an IntRange that ranges from {@code min} to {@code max}, both inclusive.
     */
    public static IntRange range(int min, int max) {
        return new IntRange(ConstantValue.exactly(min), ConstantValue.exactly(max));
    }

    /**
     * Create an IntRange with the given minimum (inclusive) and no upper bound.
     */
    public static IntRange lowerBound(int min) {
        return new IntRange(ConstantValue.exactly(min), null);
    }

    /**
     * Create an IntRange with the given maximum (inclusive) and no lower bound.
     */
    public static IntRange upperBound(int max) {
        return new IntRange(null, ConstantValue.exactly(max));
    }

    /**
     * Clamp the given value so that it falls within this IntRange.
     */
    public int clamp(LootContext lootContext, int value) {
        return this.limiter.apply(lootContext, value);
    }

    /**
     * Check whether the given value falls within this IntRange.
     */
    public boolean test(LootContext lootContext, int value) {
        return this.predicate.test(lootContext, value);
    }

    @FunctionalInterface
    interface IntChecker {
        boolean test(LootContext lootContext, int value);
    }

    @FunctionalInterface
    interface IntLimiter {
        int apply(LootContext lootContext, int value);
    }

    public static class Serializer implements JsonDeserializer<IntRange>, JsonSerializer<IntRange> {
        public IntRange deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) {
            if (jsonElement.isJsonPrimitive()) {
                return IntRange.exact(jsonElement.getAsInt());
            }

            JsonObject jsonObject = GsonHelper.convertToJsonObject(jsonElement, "value");
            NumberProvider numberProvider = jsonObject.has("min")
                ? GsonHelper.getAsObject(jsonObject, "min", jsonDeserializationContext, NumberProvider.class)
                : null;
            NumberProvider numberProvider2 = jsonObject.has("max")
                ? GsonHelper.getAsObject(jsonObject, "max", jsonDeserializationContext, NumberProvider.class)
                : null;
            return new IntRange(numberProvider, numberProvider2);
        }

        public JsonElement serialize(IntRange intRange, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            if (Objects.equals(intRange.max, intRange.min)) {
                return jsonSerializationContext.serialize(intRange.min);
            }

            if (intRange.max != null) {
                jsonObject.add("max", jsonSerializationContext.serialize(intRange.max));
            }

            if (intRange.min != null) {
                jsonObject.add("min", jsonSerializationContext.serialize(intRange.min));
            }

            return jsonObject;
        }
    }
}

