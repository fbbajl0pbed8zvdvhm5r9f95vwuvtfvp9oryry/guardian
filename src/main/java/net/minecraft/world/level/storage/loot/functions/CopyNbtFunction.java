package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.nbt.ContextNbtProvider;
import net.minecraft.world.level.storage.loot.providers.nbt.NbtProvider;

/**
 * LootItemFunction that takes the NBT from  an {@link NbtProvider} and applies a set of copy operations that copy from that source NBT into the stack's NBT.
 */
public class CopyNbtFunction extends LootItemConditionalFunction {
    final NbtProvider source;
    final List<CopyNbtFunction.CopyOperation> operations;

    CopyNbtFunction(LootItemCondition[] conditions, NbtProvider nbtSource, List<CopyNbtFunction.CopyOperation> nbtOperations) {
        super(conditions);
        this.source = nbtSource;
        this.operations = ImmutableList.copyOf(nbtOperations);
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.COPY_NBT;
    }

    static NbtPathArgument.NbtPath compileNbtPath(String nbtPath) {
        try {
            return new NbtPathArgument().parse(new StringReader(nbtPath));
        } catch (CommandSyntaxException commandSyntaxException) {
            throw new IllegalArgumentException("Failed to parse path " + nbtPath, commandSyntaxException);
        }
    }

    /**
     * Get the parameters used by this object.
     */
    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return this.source.getReferencedContextParams();
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        Tag tag = this.source.get(context);
        if (tag != null) {
            this.operations.forEach(operation -> operation.apply(stack::getOrCreateTag, tag));
        }

        return stack;
    }

    /**
     * Create a builder that copies data from the given NbtProvider.
     */
    public static CopyNbtFunction.Builder copyData(NbtProvider nbtSource) {
        return new CopyNbtFunction.Builder(nbtSource);
    }

    /**
     * Create a builder that copies the NBT data of the given EntityTarget.
     */
    public static CopyNbtFunction.Builder copyData(LootContext.EntityTarget entitySource) {
        return new CopyNbtFunction.Builder(ContextNbtProvider.forContextEntity(entitySource));
    }

    public static class Builder extends LootItemConditionalFunction.Builder<CopyNbtFunction.Builder> {
        private final NbtProvider source;
        private final List<CopyNbtFunction.CopyOperation> ops = Lists.newArrayList();

        Builder(NbtProvider nbtSource) {
            this.source = nbtSource;
        }

        public CopyNbtFunction.Builder copy(String sourcePath, String targetPath, CopyNbtFunction.MergeStrategy copyAction) {
            this.ops.add(new CopyNbtFunction.CopyOperation(sourcePath, targetPath, copyAction));
            return this;
        }

        public CopyNbtFunction.Builder copy(String sourcePath, String targetPath) {
            return this.copy(sourcePath, targetPath, CopyNbtFunction.MergeStrategy.REPLACE);
        }

        protected CopyNbtFunction.Builder getThis() {
            return this;
        }

        @Override
        public LootItemFunction build() {
            return new CopyNbtFunction(this.getConditions(), this.source, this.ops);
        }
    }

    static class CopyOperation {
        private final String sourcePathText;
        private final NbtPathArgument.NbtPath sourcePath;
        private final String targetPathText;
        private final NbtPathArgument.NbtPath targetPath;
        private final CopyNbtFunction.MergeStrategy op;

        CopyOperation(String sourcePathText, String targetPathText, CopyNbtFunction.MergeStrategy mergeStrategy) {
            this.sourcePathText = sourcePathText;
            this.sourcePath = CopyNbtFunction.compileNbtPath(sourcePathText);
            this.targetPathText = targetPathText;
            this.targetPath = CopyNbtFunction.compileNbtPath(targetPathText);
            this.op = mergeStrategy;
        }

        public void apply(Supplier<Tag> targetTag, Tag sourceTag) {
            try {
                List<Tag> list = this.sourcePath.get(sourceTag);
                if (!list.isEmpty()) {
                    this.op.merge(targetTag.get(), this.targetPath, list);
                }
            } catch (CommandSyntaxException var4) {
            }
        }

        public JsonObject toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("source", this.sourcePathText);
            jsonObject.addProperty("target", this.targetPathText);
            jsonObject.addProperty("op", this.op.name);
            return jsonObject;
        }

        public static CopyNbtFunction.CopyOperation fromJson(JsonObject json) {
            String string = GsonHelper.getAsString(json, "source");
            String string2 = GsonHelper.getAsString(json, "target");
            CopyNbtFunction.MergeStrategy mergeStrategy = CopyNbtFunction.MergeStrategy.getByName(GsonHelper.getAsString(json, "op"));
            return new CopyNbtFunction.CopyOperation(string, string2, mergeStrategy);
        }
    }

    public enum MergeStrategy {
        REPLACE("replace") {
            @Override
            public void merge(Tag targetNbt, NbtPathArgument.NbtPath nbtPath, List<Tag> sourceNbt) throws CommandSyntaxException {
                nbtPath.set(targetNbt, Iterables.getLast(sourceNbt));
            }
        },
        APPEND("append") {
            @Override
            public void merge(Tag targetNbt, NbtPathArgument.NbtPath nbtPath, List<Tag> sourceNbt) throws CommandSyntaxException {
                List<Tag> list = nbtPath.getOrCreate(targetNbt, ListTag::new);
                list.forEach(listTag -> {
                    if (listTag instanceof ListTag) {
                        sourceNbt.forEach(tag -> ((ListTag)listTag).add(tag.copy()));
                    }
                });
            }
        },
        MERGE("merge") {
            @Override
            public void merge(Tag targetNbt, NbtPathArgument.NbtPath nbtPath, List<Tag> sourceNbt) throws CommandSyntaxException {
                List<Tag> list = nbtPath.getOrCreate(targetNbt, CompoundTag::new);
                list.forEach(compoundTag -> {
                    if (compoundTag instanceof CompoundTag) {
                        sourceNbt.forEach(tag -> {
                            if (tag instanceof CompoundTag) {
                                ((CompoundTag)compoundTag).merge((CompoundTag)tag);
                            }
                        });
                    }
                });
            }
        };

        final String name;

        public abstract void merge(Tag targetNbt, NbtPathArgument.NbtPath nbtPath, List<Tag> sourceNbt) throws CommandSyntaxException;

        MergeStrategy(String name) {
            this.name = name;
        }

        public static CopyNbtFunction.MergeStrategy getByName(String name) {
            for (CopyNbtFunction.MergeStrategy mergeStrategy : values()) {
                if (mergeStrategy.name.equals(name)) {
                    return mergeStrategy;
                }
            }

            throw new IllegalArgumentException("Invalid merge strategy" + name);
        }
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<CopyNbtFunction> {
        /**
         * Serialize the {@link CopyNbtFunction} by putting its data into the JsonObject.
         */
        public void serialize(JsonObject json, CopyNbtFunction copyNbtFunction, JsonSerializationContext serializationContext) {
            super.serialize(json, copyNbtFunction, serializationContext);
            json.add("source", serializationContext.serialize(copyNbtFunction.source));
            JsonArray jsonArray = new JsonArray();
            copyNbtFunction.operations.stream().map(CopyNbtFunction.CopyOperation::toJson).forEach(jsonArray::add);
            json.add("ops", jsonArray);
        }

        public CopyNbtFunction deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            NbtProvider nbtProvider = GsonHelper.getAsObject(object, "source", deserializationContext, NbtProvider.class);
            List<CopyNbtFunction.CopyOperation> list = Lists.newArrayList();

            for (JsonElement jsonElement : GsonHelper.getAsJsonArray(object, "ops")) {
                JsonObject jsonObject = GsonHelper.convertToJsonObject(jsonElement, "op");
                list.add(CopyNbtFunction.CopyOperation.fromJson(jsonObject));
            }

            return new CopyNbtFunction(conditions, nbtProvider, list);
        }
    }
}

