package net.minecraft.client.render.model.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.state.StateDefinition;

@Environment(EnvType.CLIENT)
public class MultiPart {
    private final List<Selector> selectors;
    private StateDefinition<Block, BlockState> definition;

    public MultiPart(List<Selector> list) {
        this.selectors = list;
    }

    public List<Selector> getSelectors() {
        return this.selectors;
    }

    public Set<MultiVariant> getMultiVariants() {
        Set<MultiVariant> set = Sets.newHashSet();

        for (Selector selector : this.selectors) {
            set.add(selector.getVariant());
        }

        return set;
    }

    public void setDefinition(StateDefinition<Block, BlockState> stateDefinition) {
        this.definition = stateDefinition;
    }

    public StateDefinition<Block, BlockState> getDefinition() {
        return this.definition;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object instanceof MultiPart) {
            MultiPart multiPart = (MultiPart)object;
            if (this.selectors.equals(multiPart.selectors)) {
                if (this.definition == null) {
                    return multiPart.definition == null;
                }

                return this.definition.equals(multiPart.definition);
            }
        }

        return false;
    }

    @Override
    public int hashCode() {
        return 31 * this.selectors.hashCode() + (this.definition == null ? 0 : this.definition.hashCode());
    }

    @Environment(EnvType.CLIENT)
    public static class Serializer implements JsonDeserializer<MultiPart> {
        public MultiPart deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            return new MultiPart(this.deserializeSelectors(jsonDeserializationContext, jsonElement.getAsJsonArray()));
        }

        private List<Selector> deserializeSelectors(JsonDeserializationContext jsonDeserializationContext, JsonArray jsonArray) {
            List<Selector> list = Lists.newArrayList();

            for (JsonElement jsonElement : jsonArray) {
                list.add(jsonDeserializationContext.deserialize(jsonElement, Selector.class));
            }

            return list;
        }
    }
}

