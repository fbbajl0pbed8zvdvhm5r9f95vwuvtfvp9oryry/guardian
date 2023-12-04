package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.UnaryOperator;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * LootItemFunction that sets a stack's lore tag, optionally replacing any previously present lore.
 * The Components for the lore tag are optionally resolved relative to a given {@link LootContext.EntityTarget} for entity-sensitive component data such as scoreboard scores.
 */
public class SetLoreFunction extends LootItemConditionalFunction {
    public static final Codec<SetLoreFunction> CODEC = RecordCodecBuilder.create(
        instance -> commonFields(instance)
            .and(
                instance.group(
                    Codec.BOOL.fieldOf("replace").orElse(false).forGetter(setLoreFunction -> setLoreFunction.replace),
                    ComponentSerialization.CODEC.listOf().fieldOf("lore").forGetter(setLoreFunction -> setLoreFunction.lore),
                    ExtraCodecs.strictOptionalField(LootContext.EntityTarget.CODEC, "entity").forGetter(setLoreFunction -> setLoreFunction.resolutionContext)
                )
            )
            .apply(instance, SetLoreFunction::new)
    );
    private final boolean replace;
    private final List<Component> lore;
    private final Optional<LootContext.EntityTarget> resolutionContext;

    public SetLoreFunction(List<LootItemCondition> conditions, boolean replace, List<Component> lore, Optional<LootContext.EntityTarget> resolutionContext) {
        super(conditions);
        this.replace = replace;
        this.lore = List.copyOf(lore);
        this.resolutionContext = resolutionContext;
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.SET_LORE;
    }

    /**
     * Get the parameters used by this object.
     */
    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return this.resolutionContext.<Set<LootContextParam<?>>>map(entityTarget -> Set.of(entityTarget.getParam())).orElseGet(Set::of);
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        ListTag listTag = this.getLoreTag(stack, !this.lore.isEmpty());
        if (listTag != null) {
            if (this.replace) {
                listTag.clear();
            }

            UnaryOperator<Component> unaryOperator = SetNameFunction.createResolver(context, this.resolutionContext.orElse(null));
            this.lore.stream().map(unaryOperator).map(Component.Serializer::toJson).map(StringTag::valueOf).forEach(listTag::add);
        }

        return stack;
    }

    @Nullable
    private ListTag getLoreTag(ItemStack stack, boolean createIfMissing) {
        CompoundTag compoundTag;
        if (stack.hasTag()) {
            compoundTag = stack.getTag();
        } else {
            if (!createIfMissing) {
                return null;
            }

            compoundTag = new CompoundTag();
            stack.setTag(compoundTag);
        }

        CompoundTag compoundTag4;
        if (compoundTag.contains("display", 10)) {
            compoundTag4 = compoundTag.getCompound("display");
        } else {
            if (!createIfMissing) {
                return null;
            }

            compoundTag4 = new CompoundTag();
            compoundTag.put("display", compoundTag4);
        }

        if (compoundTag4.contains("Lore", 9)) {
            return compoundTag4.getList("Lore", 8);
        } else if (createIfMissing) {
            ListTag listTag = new ListTag();
            compoundTag4.put("Lore", listTag);
            return listTag;
        } else {
            return null;
        }
    }

    public static SetLoreFunction.Builder setLore() {
        return new SetLoreFunction.Builder();
    }

    public static class Builder extends LootItemConditionalFunction.Builder<SetLoreFunction.Builder> {
        private boolean replace;
        private Optional<LootContext.EntityTarget> resolutionContext = Optional.empty();
        private final ImmutableList.Builder<Component> lore = ImmutableList.builder();

        public SetLoreFunction.Builder setReplace(boolean replace) {
            this.replace = replace;
            return this;
        }

        public SetLoreFunction.Builder setResolutionContext(LootContext.EntityTarget resolutionContext) {
            this.resolutionContext = Optional.of(resolutionContext);
            return this;
        }

        public SetLoreFunction.Builder addLine(Component line) {
            this.lore.add(line);
            return this;
        }

        protected SetLoreFunction.Builder getThis() {
            return this;
        }

        @Override
        public LootItemFunction build() {
            return new SetLoreFunction(this.getConditions(), this.replace, this.lore.build(), this.resolutionContext);
        }
    }
}

