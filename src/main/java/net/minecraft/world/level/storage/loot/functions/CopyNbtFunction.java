package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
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

/**
 * LootItemFunction that takes the NBT from  an {@link NbtProvider} and applies a set of copy operations that copy from that source NBT into the stack's NBT.
 */
public class CopyNbtFunction extends LootItemConditionalFunction {
    public static final Codec<CopyNbtFunction> CODEC = RecordCodecBuilder.create(
        instance -> commonFields(instance)
            .and(
                instance.group(
                    NbtProviders.CODEC.fieldOf("source").forGetter(copyNbtFunction -> copyNbtFunction.source),
                    CopyNbtFunction.CopyOperation.CODEC.listOf().fieldOf("ops").forGetter(copyNbtFunction -> copyNbtFunction.operations)
                )
            )
            .apply(instance, CopyNbtFunction::new)
    );
    private final NbtProvider source;
    private final List<CopyNbtFunction.CopyOperation> operations;

    CopyNbtFunction(List<LootItemCondition> predicates, NbtProvider source, List<CopyNbtFunction.CopyOperation> operations) {
        super(predicates);
        this.source = source;
        this.operations = List.copyOf(operations);
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.COPY_NBT;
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
            this.operations.forEach(copyOperation -> copyOperation.apply(stack::getOrCreateTag, tag));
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
            try {
                this.ops.add(new CopyNbtFunction.CopyOperation(CopyNbtFunction.Path.of(sourcePath), CopyNbtFunction.Path.of(targetPath), copyAction));
                return this;
            } catch (CommandSyntaxException commandSyntaxException) {
                throw new IllegalArgumentException(commandSyntaxException);
            }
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

    record CopyOperation(CopyNbtFunction.Path sourcePath, CopyNbtFunction.Path targetPath, CopyNbtFunction.MergeStrategy op) {
        public static final Codec<CopyNbtFunction.CopyOperation> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    CopyNbtFunction.Path.CODEC.fieldOf("source").forGetter(CopyNbtFunction.CopyOperation::sourcePath),
                    CopyNbtFunction.Path.CODEC.fieldOf("target").forGetter(CopyNbtFunction.CopyOperation::targetPath),
                    CopyNbtFunction.MergeStrategy.CODEC.fieldOf("op").forGetter(CopyNbtFunction.CopyOperation::op)
                )
                .apply(instance, CopyNbtFunction.CopyOperation::new)
        );

        public void apply(Supplier<Tag> targetTag, Tag sourceTag) {
            try {
                List<Tag> list = this.sourcePath.path().get(sourceTag);
                if (!list.isEmpty()) {
                    this.op.merge(targetTag.get(), this.targetPath.path(), list);
                }
            } catch (CommandSyntaxException var4) {
            }
        }
    }

    public enum MergeStrategy implements StringRepresentable {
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

        public static final Codec<CopyNbtFunction.MergeStrategy> CODEC = StringRepresentable.fromEnum(CopyNbtFunction.MergeStrategy::values);
        private final String name;

        public abstract void merge(Tag targetNbt, NbtPathArgument.NbtPath nbtPath, List<Tag> sourceNbt) throws CommandSyntaxException;

        MergeStrategy(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    record Path(String string, NbtPathArgument.NbtPath path) {
        public static final Codec<CopyNbtFunction.Path> CODEC = Codec.STRING.comapFlatMap(string -> {
            try {
                return DataResult.success(of(string));
            } catch (CommandSyntaxException commandSyntaxException) {
                return DataResult.error(() -> "Failed to parse path " + string + ": " + commandSyntaxException.getMessage());
            }
        }, CopyNbtFunction.Path::string);

        public static CopyNbtFunction.Path of(String path) throws CommandSyntaxException {
            NbtPathArgument.NbtPath nbtPath = new NbtPathArgument().parse(new StringReader(path));
            return new CopyNbtFunction.Path(path, nbtPath);
        }
    }
}

