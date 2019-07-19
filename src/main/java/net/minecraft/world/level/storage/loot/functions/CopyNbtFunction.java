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
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.advancements.critereon.NbtPredicate;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class CopyNbtFunction extends LootItemConditionalFunction {
    private final DataSource source;
    private final List<CopyOperation> operations;
    private static final Function<Entity, Tag> ENTITY_GETTER = NbtPredicate::getEntityTagToCompare;
    private static final Function<BlockEntity, Tag> BLOCK_ENTITY_GETTER = (blockEntity) -> {
        return blockEntity.save(new CompoundTag());
    };

    private CopyNbtFunction(LootItemCondition[] lootItemConditions, DataSource dataSource, List<CopyOperation> list) {
        super(lootItemConditions);
        this.source = dataSource;
        this.operations = ImmutableList.copyOf((Collection)list);
    }

    private static NbtPathArgument.NbtPath compileNbtPath(String string) {
        try {
            return (new NbtPathArgument()).parse(new StringReader(string));
        } catch (CommandSyntaxException var2) {
            throw new IllegalArgumentException("Failed to parse path " + string, var2);
        }
    }

    public Set<LootContextParam<?>> getReferencedContextParams() {
        return ImmutableSet.of(this.source.param);
    }

    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        Tag tag = (Tag)this.source.getter.apply(lootContext);
        if (tag != null) {
            this.operations.forEach((copyOperation) -> {
                copyOperation.apply(itemStack::getOrCreateTag, tag);
            });
        }

        return itemStack;
    }

    public static Builder copyData(DataSource dataSource) {
        return new Builder(dataSource);
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<CopyNbtFunction> {
        public Serializer() {
            super(new ResourceLocation("copy_nbt"), CopyNbtFunction.class);
        }

        public void serialize(JsonObject jsonObject, CopyNbtFunction copyNbtFunction, JsonSerializationContext jsonSerializationContext) {
            super.serialize(jsonObject, (LootItemConditionalFunction)copyNbtFunction, jsonSerializationContext);
            jsonObject.addProperty("source", copyNbtFunction.source.name);
            JsonArray jsonArray = new JsonArray();
            copyNbtFunction.operations.stream().map(CopyOperation::toJson).forEach(jsonArray::add);
            jsonObject.add("ops", jsonArray);
        }

        public CopyNbtFunction deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootItemCondition[] lootItemConditions) {
            DataSource dataSource = CopyNbtFunction.DataSource.getByName(GsonHelper.getAsString(jsonObject, "source"));
            List<CopyOperation> list = Lists.newArrayList();
            JsonArray jsonArray = GsonHelper.getAsJsonArray(jsonObject, "ops");
            Iterator var7 = jsonArray.iterator();

            while(var7.hasNext()) {
                JsonElement jsonElement = (JsonElement)var7.next();
                JsonObject jsonObject2 = GsonHelper.convertToJsonObject(jsonElement, "op");
                list.add(CopyNbtFunction.CopyOperation.fromJson(jsonObject2));
            }

            return new CopyNbtFunction(lootItemConditions, dataSource, list);
        }
    }

    public static enum DataSource {
        THIS("this", LootContextParams.THIS_ENTITY, CopyNbtFunction.ENTITY_GETTER),
        KILLER("killer", LootContextParams.KILLER_ENTITY, CopyNbtFunction.ENTITY_GETTER),
        KILLER_PLAYER("killer_player", LootContextParams.LAST_DAMAGE_PLAYER, CopyNbtFunction.ENTITY_GETTER),
        BLOCK_ENTITY("block_entity", LootContextParams.BLOCK_ENTITY, CopyNbtFunction.BLOCK_ENTITY_GETTER);

        public final String name;
        public final LootContextParam<?> param;
        public final Function<LootContext, Tag> getter;

        private DataSource(String string, LootContextParam lootContextParam, Function function) {
            this.name = string;
            this.param = lootContextParam;
            this.getter = (lootContext) -> {
                T object = lootContext.getParamOrNull(lootContextParam);
                return object != null ? (Tag)function.apply(object) : null;
            };
        }

        public static DataSource getByName(String string) {
            DataSource[] var1 = values();
            int var2 = var1.length;

            for(int var3 = 0; var3 < var2; ++var3) {
                DataSource dataSource = var1[var3];
                if (dataSource.name.equals(string)) {
                    return dataSource;
                }
            }

            throw new IllegalArgumentException("Invalid tag source " + string);
        }
    }

    public static enum MergeStrategy {
        REPLACE("replace") {
            public void merge(Tag tag, NbtPathArgument.NbtPath nbtPath, List<Tag> list) throws CommandSyntaxException {
                Tag var10002 = (Tag)Iterables.getLast(list);
                nbtPath.set(tag, var10002::copy);
            }
        },
        APPEND("append") {
            public void merge(Tag tag, NbtPathArgument.NbtPath nbtPath, List<Tag> list) throws CommandSyntaxException {
                List<Tag> list2 = nbtPath.getOrCreate(tag, ListTag::new);
                list2.forEach((tagx) -> {
                    if (tagx instanceof ListTag) {
                        list.forEach((tag2) -> {
                            ((ListTag)tagx).add(tag2.copy());
                        });
                    }

                });
            }
        },
        MERGE("merge") {
            public void merge(Tag tag, NbtPathArgument.NbtPath nbtPath, List<Tag> list) throws CommandSyntaxException {
                List<Tag> list2 = nbtPath.getOrCreate(tag, CompoundTag::new);
                list2.forEach((tagx) -> {
                    if (tagx instanceof CompoundTag) {
                        list.forEach((tag2) -> {
                            if (tag2 instanceof CompoundTag) {
                                ((CompoundTag)tagx).merge((CompoundTag)tag2);
                            }

                        });
                    }

                });
            }
        };

        private final String name;

        public abstract void merge(Tag var1, NbtPathArgument.NbtPath var2, List<Tag> var3) throws CommandSyntaxException;

        private MergeStrategy(String string) {
            this.name = string;
        }

        public static MergeStrategy getByName(String string) {
            MergeStrategy[] var1 = values();
            int var2 = var1.length;

            for(int var3 = 0; var3 < var2; ++var3) {
                MergeStrategy mergeStrategy = var1[var3];
                if (mergeStrategy.name.equals(string)) {
                    return mergeStrategy;
                }
            }

            throw new IllegalArgumentException("Invalid merge strategy" + string);
        }
    }

    public static class Builder extends LootItemConditionalFunction.Builder<Builder> {
        private final DataSource source;
        private final List<CopyOperation> ops;

        private Builder(DataSource dataSource) {
            this.ops = Lists.newArrayList();
            this.source = dataSource;
        }

        public Builder copy(String string, String string2, MergeStrategy mergeStrategy) {
            this.ops.add(new CopyOperation(string, string2, mergeStrategy));
            return this;
        }

        public Builder copy(String string, String string2) {
            return this.copy(string, string2, CopyNbtFunction.MergeStrategy.REPLACE);
        }

        protected Builder getThis() {
            return this;
        }

        public LootItemFunction build() {
            return new CopyNbtFunction(this.getConditions(), this.source, this.ops);
        }
    }

    static class CopyOperation {
        private final String sourcePathText;
        private final NbtPathArgument.NbtPath sourcePath;
        private final String targetPathText;
        private final NbtPathArgument.NbtPath targetPath;
        private final MergeStrategy op;

        private CopyOperation(String string, String string2, MergeStrategy mergeStrategy) {
            this.sourcePathText = string;
            this.sourcePath = CopyNbtFunction.compileNbtPath(string);
            this.targetPathText = string2;
            this.targetPath = CopyNbtFunction.compileNbtPath(string2);
            this.op = mergeStrategy;
        }

        public void apply(Supplier<Tag> supplier, Tag tag) {
            try {
                List<Tag> list = this.sourcePath.get(tag);
                if (!list.isEmpty()) {
                    this.op.merge((Tag)supplier.get(), this.targetPath, list);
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

        public static CopyOperation fromJson(JsonObject jsonObject) {
            String string = GsonHelper.getAsString(jsonObject, "source");
            String string2 = GsonHelper.getAsString(jsonObject, "target");
            MergeStrategy mergeStrategy = CopyNbtFunction.MergeStrategy.getByName(GsonHelper.getAsString(jsonObject, "op"));
            return new CopyOperation(string, string2, mergeStrategy);
        }
    }
}

