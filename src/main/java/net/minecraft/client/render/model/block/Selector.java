package net.minecraft.client.render.model.block;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Streams;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.state.StateDefinition;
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

    public Predicate<BlockState> getPredicate(StateDefinition<Block, BlockState> stateDefinition) {
        return this.condition.getPredicate(stateDefinition);
    }

    @Override
    public boolean equals(Object object) {
        return this == object;
    }

    @Override
    public int hashCode() {
        return System.identityHashCode(this);
    }

    @Environment(EnvType.CLIENT)
    public static class Serializer implements JsonDeserializer<Selector> {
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
                    List<Condition> list = Streams.stream(JsonUtils.getJsonArray(jsonObject, "OR"))
                        .map(jsonElement -> deserializeConditionOrThrow(jsonElement.getAsJsonObject()))
                        .collect(Collectors.toList());
                    return new OrChainedCondition(list);
                } else if (jsonObject.has("AND")) {
                    List<Condition> list2 = Streams.stream(JsonUtils.getJsonArray(jsonObject, "AND"))
                        .map(jsonElement -> deserializeConditionOrThrow(jsonElement.getAsJsonObject()))
                        .collect(Collectors.toList());
                    return new AndChainedCondition(list2);
                } else {
                    return createCondition(set.iterator().next());
                }
            } else {
                return new AndChainedCondition(set.stream().map(entry -> createCondition((Entry<String, JsonElement>)entry)).collect(Collectors.toList()));
            }
        }

        private static Condition createCondition(Entry<String, JsonElement> entry) {
            return new SinglePropertyCondition(entry.getKey(), entry.getValue().getAsString());
        }
    }
}

