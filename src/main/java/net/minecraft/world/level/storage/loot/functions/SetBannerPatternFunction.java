package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class SetBannerPatternFunction extends LootItemConditionalFunction {
    private static final Codec<Pair<Holder<BannerPattern>, DyeColor>> PATTERN_CODEC;
    public static final Codec<SetBannerPatternFunction> CODEC;
    private final List<Pair<Holder<BannerPattern>, DyeColor>> patterns;
    private final boolean append;

    SetBannerPatternFunction(List<LootItemCondition> list, List<Pair<Holder<BannerPattern>, DyeColor>> list2, boolean bl) {
        super(list);
        this.patterns = list2;
        this.append = bl;
    }

    protected ItemStack run(ItemStack itemStack, LootContext lootContext) {
        CompoundTag compoundTag = BlockItem.getBlockEntityData(itemStack);
        if (compoundTag == null) {
            compoundTag = new CompoundTag();
        }

        BannerPattern.Builder builder = new BannerPattern.Builder();
        List var10000 = this.patterns;
        Objects.requireNonNull(builder);
        var10000.forEach(builder::addPattern);
        ListTag listTag = builder.toListTag();
        ListTag listTag3;
        if (this.append) {
            listTag3 = compoundTag.getList("Patterns", 10).copy();
            listTag3.addAll(listTag);
        } else {
            listTag3 = listTag;
        }

        compoundTag.put("Patterns", listTag3);
        BlockItem.setBlockEntityData(itemStack, BlockEntityType.BANNER, compoundTag);
        return itemStack;
    }

    public LootItemFunctionType getType() {
        return LootItemFunctions.SET_BANNER_PATTERN;
    }

    public static Builder setBannerPattern(boolean bl) {
        return new Builder(bl);
    }

    static {
        PATTERN_CODEC = Codec.mapPair(BuiltInRegistries.BANNER_PATTERN.holderByNameCodec().fieldOf("pattern"), DyeColor.CODEC.fieldOf("color")).codec();
        CODEC = RecordCodecBuilder.create((instance) -> {
            return commonFields(instance).and(instance.group(PATTERN_CODEC.listOf().fieldOf("patterns").forGetter((setBannerPatternFunction) -> {
                return setBannerPatternFunction.patterns;
            }), Codec.BOOL.fieldOf("append").forGetter((setBannerPatternFunction) -> {
                return setBannerPatternFunction.append;
            }))).apply(instance, (Function3)(SetBannerPatternFunction::new));
        });
    }

    public static class Builder extends LootItemConditionalFunction.Builder<Builder> {
        private final ImmutableList.Builder<Pair<Holder<BannerPattern>, DyeColor>> patterns = ImmutableList.builder();
        private final boolean append;

        Builder(boolean bl) {
            this.append = bl;
        }

        protected Builder getThis() {
            return this;
        }

        public LootItemFunction build() {
            return new SetBannerPatternFunction(this.getConditions(), this.patterns.build(), this.append);
        }

        public Builder addPattern(ResourceKey<BannerPattern> resourceKey, DyeColor dyeColor) {
            return this.addPattern((Holder)BuiltInRegistries.BANNER_PATTERN.getHolderOrThrow(resourceKey), dyeColor);
        }

        public Builder addPattern(Holder<BannerPattern> holder, DyeColor dyeColor) {
            this.patterns.add((Object)Pair.of(holder, dyeColor));
            return this;
        }
    }
}

