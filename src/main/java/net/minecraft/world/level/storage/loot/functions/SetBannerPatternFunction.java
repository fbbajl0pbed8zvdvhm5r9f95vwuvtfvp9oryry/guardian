package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableList;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSyntaxException;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * LootItemFunction that sets the banner patterns for a banner item. Optionally appends to any existing patterns.
 */
public class SetBannerPatternFunction extends LootItemConditionalFunction {
    final List<Pair<Holder<BannerPattern>, DyeColor>> patterns;
    final boolean append;

    SetBannerPatternFunction(LootItemCondition[] conditions, List<Pair<Holder<BannerPattern>, DyeColor>> patterns, boolean append) {
        super(conditions);
        this.patterns = patterns;
        this.append = append;
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        CompoundTag compoundTag = BlockItem.getBlockEntityData(stack);
        if (compoundTag == null) {
            compoundTag = new CompoundTag();
        }

        BannerPattern.Builder builder = new BannerPattern.Builder();
        this.patterns.forEach(builder::addPattern);
        ListTag listTag = builder.toListTag();
        ListTag listTag2;
        if (this.append) {
            listTag2 = compoundTag.getList("Patterns", 10).copy();
            listTag2.addAll(listTag);
        } else {
            listTag2 = listTag;
        }

        compoundTag.put("Patterns", listTag2);
        BlockItem.setBlockEntityData(stack, BlockEntityType.BANNER, compoundTag);
        return stack;
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.SET_BANNER_PATTERN;
    }

    public static SetBannerPatternFunction.Builder setBannerPattern(boolean append) {
        return new SetBannerPatternFunction.Builder(append);
    }

    public static class Builder extends LootItemConditionalFunction.Builder<SetBannerPatternFunction.Builder> {
        private final ImmutableList.Builder<Pair<Holder<BannerPattern>, DyeColor>> patterns = ImmutableList.builder();
        private final boolean append;

        Builder(boolean append) {
            this.append = append;
        }

        protected SetBannerPatternFunction.Builder getThis() {
            return this;
        }

        @Override
        public LootItemFunction build() {
            return new SetBannerPatternFunction(this.getConditions(), this.patterns.build(), this.append);
        }

        public SetBannerPatternFunction.Builder addPattern(ResourceKey<BannerPattern> pattern, DyeColor color) {
            return this.addPattern(BuiltInRegistries.BANNER_PATTERN.getHolderOrThrow(pattern), color);
        }

        public SetBannerPatternFunction.Builder addPattern(Holder<BannerPattern> pattern, DyeColor color) {
            this.patterns.add(Pair.of(pattern, color));
            return this;
        }
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<SetBannerPatternFunction> {
        /**
         * Serialize the {@link LootItemConditionalFunction} by putting its data into the JsonObject.
         */
        public void serialize(JsonObject json, SetBannerPatternFunction lootItemConditionalFunction, JsonSerializationContext serializationContext) {
            super.serialize(json, lootItemConditionalFunction, serializationContext);
            JsonArray jsonArray = new JsonArray();
            lootItemConditionalFunction.patterns
                .forEach(
                    patternAndColor -> {
                        JsonObject jsonObject = new JsonObject();
                        jsonObject.addProperty(
                            "pattern",
                            patternAndColor.getFirst()
                                .unwrapKey()
                                .orElseThrow(() -> new JsonSyntaxException("Unknown pattern: " + patternAndColor.getFirst()))
                                .location()
                                .toString()
                        );
                        jsonObject.addProperty("color", patternAndColor.getSecond().getName());
                        jsonArray.add(jsonObject);
                    }
                );
            json.add("patterns", jsonArray);
            json.addProperty("append", lootItemConditionalFunction.append);
        }

        public SetBannerPatternFunction deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            ImmutableList.Builder<Pair<Holder<BannerPattern>, DyeColor>> builder = ImmutableList.builder();
            JsonArray jsonArray = GsonHelper.getAsJsonArray(object, "patterns");

            for (int i = 0; i < jsonArray.size(); i++) {
                JsonObject jsonObject = GsonHelper.convertToJsonObject(jsonArray.get(i), "pattern[" + i + "]");
                String string = GsonHelper.getAsString(jsonObject, "pattern");
                Optional<? extends Holder<BannerPattern>> optional = BuiltInRegistries.BANNER_PATTERN
                    .getHolder(ResourceKey.create(Registries.BANNER_PATTERN, new ResourceLocation(string)));
                if (optional.isEmpty()) {
                    throw new JsonSyntaxException("Unknown pattern: " + string);
                }

                String string2 = GsonHelper.getAsString(jsonObject, "color");
                DyeColor dyeColor = DyeColor.byName(string2, null);
                if (dyeColor == null) {
                    throw new JsonSyntaxException("Unknown color: " + string2);
                }

                builder.add(Pair.of((Holder<BannerPattern>)optional.get(), dyeColor));
            }

            boolean bl = GsonHelper.getAsBoolean(object, "append");
            return new SetBannerPatternFunction(conditions, builder.build(), bl);
        }
    }
}

