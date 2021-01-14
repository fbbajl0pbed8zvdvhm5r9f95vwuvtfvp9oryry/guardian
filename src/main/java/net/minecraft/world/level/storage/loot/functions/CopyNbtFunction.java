package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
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
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.advancements.critereon.NbtPredicate;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * LootItemFunction that takes the NBT from  an {@link NbtProvider} and applies a set of copy operations that copy from that source NBT into the stack's NBT.
 */
public class CopyNbtFunction extends LootItemConditionalFunction {
    private final CopyNbtFunction.DataSource source;
    private final List<CopyNbtFunction.CopyOperation> operations;
    private static final Function<Entity, Tag> ENTITY_GETTER = NbtPredicate::getEntityTagToCompare;
    private static final Function<BlockEntity, Tag> BLOCK_ENTITY_GETTER = blockEntity -> blockEntity.save(new CompoundTag());

    private CopyNbtFunction(LootItemCondition[] lootItemConditions, CopyNbtFunction.DataSource dataSource, List<CopyNbtFunction.CopyOperation> list) {
        super(lootItemConditions);
        this.source = dataSource;
        this.operations = ImmutableList.copyOf(list);
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.COPY_NBT;
    }

    private static NbtPathArgument.NbtPath compileNbtPath(String nbtPath) {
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
        return ImmutableSet.of(this.source.param);
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        Tag tag = this.source.getter.apply(context);
        if (tag != null) {
            this.operations.forEach(copyOperation -> copyOperation.apply(stack::getOrCreateTag, tag));
        }

        return stack;
    }

    public static CopyNbtFunction.Builder copyData(CopyNbtFunction.DataSource dataSource) {
        return new CopyNbtFunction.Builder(dataSource);
    }

    public static class Builder extends LootItemConditionalFunction.Builder<CopyNbtFunction.Builder> {
        private final CopyNbtFunction.DataSource source;
        private final List<CopyNbtFunction.CopyOperation> ops = Lists.newArrayList();

        private Builder(CopyNbtFunction.DataSource dataSource) {
            this.source = dataSource;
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

        private CopyOperation(String sourcePathText, String targetPathText, CopyNbtFunction.MergeStrategy mergeStrategy) {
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

    public enum DataSource {
        THIS("this", LootContextParams.THIS_ENTITY, CopyNbtFunction.ENTITY_GETTER),
        KILLER("killer", LootContextParams.KILLER_ENTITY, CopyNbtFunction.ENTITY_GETTER),
        KILLER_PLAYER("killer_player", LootContextParams.LAST_DAMAGE_PLAYER, CopyNbtFunction.ENTITY_GETTER),
        BLOCK_ENTITY("block_entity", LootContextParams.BLOCK_ENTITY, CopyNbtFunction.BLOCK_ENTITY_GETTER);

        public final String name;
        public final LootContextParam<?> param;
        public final Function<LootContext, Tag> getter;

        <T> DataSource(String string, LootContextParam<T> lootContextParam, Function<? super T, Tag> function) {
            this.name = string;
            this.param = lootContextParam;
            this.getter = lootContext -> {
                T object = lootContext.getParamOrNull(lootContextParam);
                return object != null ? function.apply(object) : null;
            };
        }

        public static CopyNbtFunction.DataSource getByName(String string) {
            for (CopyNbtFunction.DataSource dataSource : values()) {
                if (dataSource.name.equals(string)) {
                    return dataSource;
                }
            }

            throw new IllegalArgumentException("Invalid tag source " + string);
        }
    }

    public enum MergeStrategy {
        REPLACE("replace") {
            @Override
            public void merge(Tag targetNbt, NbtPathArgument.NbtPath nbtPath, List<Tag> sourceNbt) throws CommandSyntaxException {
                nbtPath.set(targetNbt, Iterables.getLast(sourceNbt)::copy);
            }
        },
        APPEND("append") {
            @Override
            public void merge(Tag targetNbt, NbtPathArgument.NbtPath nbtPath, List<Tag> sourceNbt) throws CommandSyntaxException {
                List<Tag> list = nbtPath.getOrCreate(targetNbt, ListTag::new);
                list.forEach(tag -> {
                    if (tag instanceof ListTag) {
                        sourceNbt.forEach(tag2 -> ((ListTag)tag).add(tag2.copy()));
                    }
                });
            }
        },
        MERGE("merge") {
            @Override
            public void merge(Tag targetNbt, NbtPathArgument.NbtPath nbtPath, List<Tag> sourceNbt) throws CommandSyntaxException {
                List<Tag> list = nbtPath.getOrCreate(targetNbt, CompoundTag::new);
                list.forEach(tag -> {
                    if (tag instanceof CompoundTag) {
                        sourceNbt.forEach(tag2 -> {
                            if (tag2 instanceof CompoundTag) {
                                ((CompoundTag)tag).merge((CompoundTag)tag2);
                            }
                        });
                    }
                });
            }
        };

        private final String name;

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
         * Serialize the value by putting its data into the JsonObject.
         */
        public void serialize(JsonObject json, CopyNbtFunction value, JsonSerializationContext serializationContext) {
            super.serialize(json, value, serializationContext);
            json.addProperty("source", value.source.name);
            JsonArray jsonArray = new JsonArray();
            value.operations.stream().map(CopyNbtFunction.CopyOperation::toJson).forEach(jsonArray::add);
            json.add("ops", jsonArray);
        }

        public CopyNbtFunction deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            CopyNbtFunction.DataSource dataSource = CopyNbtFunction.DataSource.getByName(GsonHelper.getAsString(object, "source"));
            List<CopyNbtFunction.CopyOperation> list = Lists.newArrayList();

            for (JsonElement jsonElement : GsonHelper.getAsJsonArray(object, "ops")) {
                JsonObject jsonObject = GsonHelper.convertToJsonObject(jsonElement, "op");
                list.add(CopyNbtFunction.CopyOperation.fromJson(jsonObject));
            }

            return new CopyNbtFunction(conditions, dataSource, list);
        }
    }
}

