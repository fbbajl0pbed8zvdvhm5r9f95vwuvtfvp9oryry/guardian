package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.nbt.ContextNbtProvider;
import net.minecraft.world.level.storage.loot.providers.nbt.NbtProvider;
import net.minecraft.world.level.storage.loot.providers.nbt.NbtProviders;

public class CopyNbtFunction extends LootItemConditionalFunction {
    public static final Codec<CopyNbtFunction> CODEC = RecordCodecBuilder.create((instance) -> {
        return commonFields(instance).and(instance.group(NbtProviders.CODEC.fieldOf("source").forGetter((copyNbtFunction) -> {
            return copyNbtFunction.source;
        }), CopyNbtFunction.CopyOperation.CODEC.listOf().fieldOf("ops").forGetter((copyNbtFunction) -> {
            return copyNbtFunction.operations;
        }))).apply(instance, (Function3)(CopyNbtFunction::new));
    });
    private final NbtProvider source;
    private final List<CopyOperation> operations;

    CopyNbtFunction(List<LootItemCondition> list, NbtProvider nbtProvider, List<CopyOperation> list2) {
        super(list);
        this.source = nbtProvider;
        this.operations = List.copyOf(list2);
    }

    public LootItemFunctionType getType() {
        return LootItemFunctions.COPY_NBT;
    }

    public Set<LootContextParam<?>> getReferencedContextParams() {
        return this.source.getReferencedContextParams();
    }

    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        Tag tag = this.source.get(lootContext);
        if (tag != null) {
            this.operations.forEach((copyOperation) -> {
                Objects.requireNonNull(itemStack);
                copyOperation.apply(itemStack::getOrCreateTag, tag);
            });
        }

        return itemStack;
    }

    public static Builder copyData(NbtProvider nbtProvider) {
        return new Builder(nbtProvider);
    }

    public static Builder copyData(LootContext.EntityTarget entityTarget) {
        return new Builder(ContextNbtProvider.forContextEntity(entityTarget));
    }

    public static class Builder extends LootItemConditionalFunction.Builder<Builder> {
        private final NbtProvider source;
        private final List<CopyOperation> ops = Lists.newArrayList();

        Builder(NbtProvider nbtProvider) {
            this.source = nbtProvider;
        }

        public Builder copy(String string, String string2, MergeStrategy mergeStrategy) {
            try {
                this.ops.add(new CopyOperation(CopyNbtFunction.Path.of(string), CopyNbtFunction.Path.of(string2), mergeStrategy));
                return this;
            } catch (CommandSyntaxException var5) {
                throw new IllegalArgumentException(var5);
            }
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

    private static record CopyOperation(Path sourcePath, Path targetPath, MergeStrategy op) {
        public static final Codec<CopyOperation> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(CopyNbtFunction.Path.CODEC.fieldOf("source").forGetter(CopyOperation::sourcePath), CopyNbtFunction.Path.CODEC.fieldOf("target").forGetter(CopyOperation::targetPath), CopyNbtFunction.MergeStrategy.CODEC.fieldOf("op").forGetter(CopyOperation::op)).apply(instance, (Function3)(CopyOperation::new));
        });

        CopyOperation(Path path, Path path2, MergeStrategy mergeStrategy) {
            this.sourcePath = path;
            this.targetPath = path2;
            this.op = mergeStrategy;
        }

        public void apply(Supplier<Tag> supplier, Tag tag) {
            try {
                List<Tag> list = this.sourcePath.path().get(tag);
                if (!list.isEmpty()) {
                    this.op.merge((Tag)supplier.get(), this.targetPath.path(), list);
                }
            } catch (CommandSyntaxException var4) {
            }

        }

        public Path sourcePath() {
            return this.sourcePath;
        }

        public Path targetPath() {
            return this.targetPath;
        }

        public MergeStrategy op() {
            return this.op;
        }
    }

    public static enum MergeStrategy implements StringRepresentable {
        REPLACE("replace") {
            public void merge(Tag tag, NbtPathArgument.NbtPath nbtPath, List<Tag> list) throws CommandSyntaxException {
                nbtPath.set(tag, (Tag)Iterables.getLast(list));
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

        public static final Codec<MergeStrategy> CODEC = StringRepresentable.fromEnum(MergeStrategy::values);
        private final String name;

        public abstract void merge(Tag var1, NbtPathArgument.NbtPath var2, List<Tag> var3) throws CommandSyntaxException;

        MergeStrategy(String string) {
            this.name = string;
        }

        public String getSerializedName() {
            return this.name;
        }
    }

    private static record Path(String string, NbtPathArgument.NbtPath path) {
        public static final Codec<Path> CODEC;

        private Path(String string, NbtPathArgument.NbtPath nbtPath) {
            this.string = string;
            this.path = nbtPath;
        }

        public static Path of(String string) throws CommandSyntaxException {
            NbtPathArgument.NbtPath nbtPath = (new NbtPathArgument()).parse(new StringReader(string));
            return new Path(string, nbtPath);
        }

        public String string() {
            return this.string;
        }

        public NbtPathArgument.NbtPath path() {
            return this.path;
        }

        static {
            CODEC = Codec.STRING.comapFlatMap((string) -> {
                try {
                    return DataResult.success(of(string));
                } catch (CommandSyntaxException var2) {
                    return DataResult.error(() -> {
                        return "Failed to parse path " + string + ": " + var2.getMessage();
                    });
                }
            }, Path::string);
        }
    }
}

