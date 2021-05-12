package net.minecraft.data.models.blockstates;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

public class MultiPartGenerator implements BlockStateGenerator {
    private final Block block;
    private final List<Entry> parts = Lists.newArrayList();

    private MultiPartGenerator(Block block) {
        this.block = block;
    }

    public Block getBlock() {
        return this.block;
    }

    public static MultiPartGenerator multiPart(Block block) {
        return new MultiPartGenerator(block);
    }

    public MultiPartGenerator with(List<Variant> list) {
        this.parts.add(new Entry(list));
        return this;
    }

    public MultiPartGenerator with(Variant variant) {
        return this.with((List)ImmutableList.of(variant));
    }

    public MultiPartGenerator with(Condition condition, List<Variant> list) {
        this.parts.add(new ConditionalEntry(condition, list));
        return this;
    }

    public MultiPartGenerator with(Condition condition, Variant... variants) {
        return this.with(condition, (List)ImmutableList.copyOf((Object[])variants));
    }

    public MultiPartGenerator with(Condition condition, Variant variant) {
        return this.with(condition, (List)ImmutableList.of(variant));
    }

    public JsonElement get() {
        StateDefinition<Block, BlockState> stateDefinition = this.block.getStateDefinition();
        this.parts.forEach((entry) -> {
            entry.validate(stateDefinition);
        });
        JsonArray jsonArray = new JsonArray();
        Stream var10000 = this.parts.stream().map(Entry::get);
        Objects.requireNonNull(jsonArray);
        var10000.forEach(jsonArray::add);
        JsonObject jsonObject = new JsonObject();
        jsonObject.add("multipart", jsonArray);
        return jsonObject;
    }

    private static class Entry implements Supplier<JsonElement> {
        private final List<Variant> variants;

        Entry(List<Variant> list) {
            this.variants = list;
        }

        public void validate(StateDefinition<?, ?> stateDefinition) {
        }

        public void decorate(JsonObject jsonObject) {
        }

        public JsonElement get() {
            JsonObject jsonObject = new JsonObject();
            this.decorate(jsonObject);
            jsonObject.add("apply", Variant.convertList(this.variants));
            return jsonObject;
        }
    }

    private static class ConditionalEntry extends Entry {
        private final Condition condition;

        ConditionalEntry(Condition condition, List<Variant> list) {
            super(list);
            this.condition = condition;
        }

        public void validate(StateDefinition<?, ?> stateDefinition) {
            this.condition.validate(stateDefinition);
        }

        public void decorate(JsonObject jsonObject) {
            jsonObject.add("when", (JsonElement)this.condition.get());
        }
    }
}

