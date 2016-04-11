package net.minecraft.client.render.model.block;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Function;
import com.google.common.base.Predicate;
import com.google.common.collect.Iterables;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.Set;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.util.JsonUtils;

@Environment(EnvType.CLIENT)
public class Selector {
    private final Condition condition;
    private final MultiVariant variant;

    public Selector(Condition condition, MultiVariant multiVariant) {
        if (condition == null) {
            throw new IllegalArgumentException("Missing condition for selector");
        }

        if (multiVariant == null) {
            throw new IllegalArgumentException("Missing variant for selector");
        }

        this.condition = condition;
        this.variant = multiVariant;
    }

    public MultiVariant getVariant() {
        return this.variant;
    }

    public Predicate<BlockState> getPredicate(StateDefinition stateDefinition) {
        return this.condition.getPredicate(stateDefinition);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object instanceof Selector) {
            Selector selector = (Selector)object;
            if (this.condition.equals(selector.condition)) {
                return this.variant.equals(selector.variant);
            }
        }

        return false;
    }

    @Override
    public int hashCode() {
        return 31 * this.condition.hashCode() + this.variant.hashCode();
    }

    @Environment(EnvType.CLIENT)
    public static class Serializer implements JsonDeserializer<Selector> {
        private static final Function<JsonElement, Condition> OR_CONDITION_SERIALIZER = new Function<JsonElement, Condition>() {
            @Nullable
            public Condition apply(@Nullable JsonElement jsonElement) {
                return jsonElement == null ? null : Selector.Serializer.deserializeConditionOrThrow(jsonElement.getAsJsonObject());
            }
        };
        private static final Function<Entry<String, JsonElement>, Condition> AND_CONDITION_SERIALIZER = new Function<Entry<String, JsonElement>, Condition>() {
            @Nullable
            public Condition apply(@Nullable Entry<String, JsonElement> entry) {
                return entry == null ? null : Selector.Serializer.createCondition(entry);
            }
        };

        public Selector deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = jsonElement.getAsJsonObject();
            return new Selector(this.deserializeCondition(jsonObject), jsonDeserializationContext.deserialize(jsonObject.get("apply"), MultiVariant.class));
        }

        private Condition deserializeCondition(JsonObject jsonObject) {
            return jsonObject.has("when") ? deserializeConditionOrThrow(JsonUtils.getJsonObject(jsonObject, "when")) : Condition.TRUE;
        }

        @VisibleForTesting
        static Condition deserializeConditionOrThrow(JsonObject jsonObject) {
            Set<Entry<String, JsonElement>> set = jsonObject.entrySet();
            if (set.isEmpty()) {
                throw new JsonParseException("No elements found in selector");
            }

            if (set.size() == 1) {
                if (jsonObject.has("OR")) {
                    return new OrChainedCondition(Iterables.transform(JsonUtils.getJsonArray(jsonObject, "OR"), OR_CONDITION_SERIALIZER));
                } else {
                    return jsonObject.has("AND")
                        ? new AndChainedCondition(Iterables.transform(JsonUtils.getJsonArray(jsonObject, "AND"), OR_CONDITION_SERIALIZER))
                        : createCondition(set.iterator().next());
                }
            } else {
                return new AndChainedCondition(Iterables.transform(set, AND_CONDITION_SERIALIZER));
            }
        }

        private static SinglePropertyCondition createCondition(Entry<String, JsonElement> entry) {
            return new SinglePropertyCondition(entry.getKey(), entry.getValue().getAsString());
        }
    }
}

