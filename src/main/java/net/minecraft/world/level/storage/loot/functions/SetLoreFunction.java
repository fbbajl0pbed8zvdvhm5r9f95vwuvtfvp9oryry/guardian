package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Function4;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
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

public class SetLoreFunction extends LootItemConditionalFunction {
    public static final Codec<SetLoreFunction> CODEC = RecordCodecBuilder.create((instance) -> {
        return commonFields(instance).and(instance.group(Codec.BOOL.fieldOf("replace").orElse(false).forGetter((setLoreFunction) -> {
            return setLoreFunction.replace;
        }), ComponentSerialization.CODEC.listOf().fieldOf("lore").forGetter((setLoreFunction) -> {
            return setLoreFunction.lore;
        }), ExtraCodecs.strictOptionalField(LootContext.EntityTarget.CODEC, "entity").forGetter((setLoreFunction) -> {
            return setLoreFunction.resolutionContext;
        }))).apply(instance, (Function4)(SetLoreFunction::new));
    });
    private final boolean replace;
    private final List<Component> lore;
    private final Optional<LootContext.EntityTarget> resolutionContext;

    public SetLoreFunction(List<LootItemCondition> list, boolean bl, List<Component> list2, Optional<LootContext.EntityTarget> optional) {
        super(list);
        this.replace = bl;
        this.lore = List.copyOf(list2);
        this.resolutionContext = optional;
    }

    public LootItemFunctionType getType() {
        return LootItemFunctions.SET_LORE;
    }

    public Set<LootContextParam<?>> getReferencedContextParams() {
        return (Set)this.resolutionContext.map((entityTarget) -> {
            return Set.of(entityTarget.getParam());
        }).orElseGet(Set::of);
    }

    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        ListTag listTag = this.getLoreTag(itemStack, !this.lore.isEmpty());
        if (listTag != null) {
            if (this.replace) {
                listTag.clear();
            }

            UnaryOperator<Component> unaryOperator = SetNameFunction.createResolver(lootContext, (LootContext.EntityTarget)this.resolutionContext.orElse((Object)null));
            Stream var10000 = this.lore.stream().map(unaryOperator).map(Component.Serializer::toJson).map(StringTag::valueOf);
            Objects.requireNonNull(listTag);
            var10000.forEach(listTag::add);
        }

        return itemStack;
    }

    @Nullable
    private ListTag getLoreTag(ItemStack itemStack, boolean bl) {
        CompoundTag compoundTag3;
        if (itemStack.hasTag()) {
            compoundTag3 = itemStack.getTag();
        } else {
            if (!bl) {
                return null;
            }

            compoundTag3 = new CompoundTag();
            itemStack.setTag(compoundTag3);
        }

        CompoundTag compoundTag6;
        if (compoundTag3.contains("display", 10)) {
            compoundTag6 = compoundTag3.getCompound("display");
        } else {
            if (!bl) {
                return null;
            }

            compoundTag6 = new CompoundTag();
            compoundTag3.put("display", compoundTag6);
        }

        if (compoundTag6.contains("Lore", 9)) {
            return compoundTag6.getList("Lore", 8);
        } else if (bl) {
            ListTag listTag = new ListTag();
            compoundTag6.put("Lore", listTag);
            return listTag;
        } else {
            return null;
        }
    }

    public static Builder setLore() {
        return new Builder();
    }

    public static class Builder extends LootItemConditionalFunction.Builder<Builder> {
        private boolean replace;
        private Optional<LootContext.EntityTarget> resolutionContext = Optional.empty();
        private final ImmutableList.Builder<Component> lore = ImmutableList.builder();

        public Builder setReplace(boolean bl) {
            this.replace = bl;
            return this;
        }

        public Builder setResolutionContext(LootContext.EntityTarget entityTarget) {
            this.resolutionContext = Optional.of(entityTarget);
            return this;
        }

        public Builder addLine(Component component) {
            this.lore.add((Object)component);
            return this;
        }

        protected Builder getThis() {
            return this;
        }

        public LootItemFunction build() {
            return new SetLoreFunction(this.getConditions(), this.replace, this.lore.build(), this.resolutionContext);
        }
    }
}

