package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.Codec;
import java.util.Iterator;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;

public class LootItemFunctions {
    public static final BiFunction<ItemStack, LootContext, ItemStack> IDENTITY = (itemStack, lootContext) -> {
        return itemStack;
    };
    private static final Codec<LootItemFunction> TYPED_CODEC;
    public static final Codec<LootItemFunction> CODEC;
    public static final LootItemFunctionType SET_COUNT;
    public static final LootItemFunctionType ENCHANT_WITH_LEVELS;
    public static final LootItemFunctionType ENCHANT_RANDOMLY;
    public static final LootItemFunctionType SET_ENCHANTMENTS;
    public static final LootItemFunctionType SET_NBT;
    public static final LootItemFunctionType FURNACE_SMELT;
    public static final LootItemFunctionType LOOTING_ENCHANT;
    public static final LootItemFunctionType SET_DAMAGE;
    public static final LootItemFunctionType SET_ATTRIBUTES;
    public static final LootItemFunctionType SET_NAME;
    public static final LootItemFunctionType EXPLORATION_MAP;
    public static final LootItemFunctionType SET_STEW_EFFECT;
    public static final LootItemFunctionType COPY_NAME;
    public static final LootItemFunctionType SET_CONTENTS;
    public static final LootItemFunctionType LIMIT_COUNT;
    public static final LootItemFunctionType APPLY_BONUS;
    public static final LootItemFunctionType SET_LOOT_TABLE;
    public static final LootItemFunctionType EXPLOSION_DECAY;
    public static final LootItemFunctionType SET_LORE;
    public static final LootItemFunctionType FILL_PLAYER_HEAD;
    public static final LootItemFunctionType COPY_NBT;
    public static final LootItemFunctionType COPY_STATE;
    public static final LootItemFunctionType SET_BANNER_PATTERN;
    public static final LootItemFunctionType SET_POTION;
    public static final LootItemFunctionType SET_INSTRUMENT;
    public static final LootItemFunctionType REFERENCE;
    public static final LootItemFunctionType SEQUENCE;

    private static LootItemFunctionType register(String string, Codec<? extends LootItemFunction> codec) {
        return (LootItemFunctionType)Registry.register(BuiltInRegistries.LOOT_FUNCTION_TYPE, (ResourceLocation)(new ResourceLocation(string)), new LootItemFunctionType(codec));
    }

    public static BiFunction<ItemStack, LootContext, ItemStack> compose(List<? extends BiFunction<ItemStack, LootContext, ItemStack>> list) {
        List<BiFunction<ItemStack, LootContext, ItemStack>> list2 = List.copyOf(list);
        BiFunction var10000;
        switch (list2.size()) {
            case 0:
                var10000 = IDENTITY;
                break;
            case 1:
                var10000 = (BiFunction)list2.get(0);
                break;
            case 2:
                BiFunction<ItemStack, LootContext, ItemStack> biFunction = (BiFunction)list2.get(0);
                BiFunction<ItemStack, LootContext, ItemStack> biFunction2 = (BiFunction)list2.get(1);
                var10000 = (itemStack, lootContext) -> {
                    return (ItemStack)biFunction2.apply((ItemStack)biFunction.apply(itemStack, lootContext), lootContext);
                };
                break;
            default:
                var10000 = (itemStack, lootContext) -> {
                    BiFunction biFunction;
                    for(Iterator var3 = list2.iterator(); var3.hasNext(); itemStack = (ItemStack)biFunction.apply(itemStack, lootContext)) {
                        biFunction = (BiFunction)var3.next();
                    }

                    return itemStack;
                };
        }

        return var10000;
    }

    static {
        TYPED_CODEC = BuiltInRegistries.LOOT_FUNCTION_TYPE.byNameCodec().dispatch("function", LootItemFunction::getType, LootItemFunctionType::codec);
        CODEC = ExtraCodecs.lazyInitializedCodec(() -> {
            return ExtraCodecs.withAlternative(TYPED_CODEC, SequenceFunction.INLINE_CODEC);
        });
        SET_COUNT = register("set_count", SetItemCountFunction.CODEC);
        ENCHANT_WITH_LEVELS = register("enchant_with_levels", EnchantWithLevelsFunction.CODEC);
        ENCHANT_RANDOMLY = register("enchant_randomly", EnchantRandomlyFunction.CODEC);
        SET_ENCHANTMENTS = register("set_enchantments", SetEnchantmentsFunction.CODEC);
        SET_NBT = register("set_nbt", SetNbtFunction.CODEC);
        FURNACE_SMELT = register("furnace_smelt", SmeltItemFunction.CODEC);
        LOOTING_ENCHANT = register("looting_enchant", LootingEnchantFunction.CODEC);
        SET_DAMAGE = register("set_damage", SetItemDamageFunction.CODEC);
        SET_ATTRIBUTES = register("set_attributes", SetAttributesFunction.CODEC);
        SET_NAME = register("set_name", SetNameFunction.CODEC);
        EXPLORATION_MAP = register("exploration_map", ExplorationMapFunction.CODEC);
        SET_STEW_EFFECT = register("set_stew_effect", SetStewEffectFunction.CODEC);
        COPY_NAME = register("copy_name", CopyNameFunction.CODEC);
        SET_CONTENTS = register("set_contents", SetContainerContents.CODEC);
        LIMIT_COUNT = register("limit_count", LimitCount.CODEC);
        APPLY_BONUS = register("apply_bonus", ApplyBonusCount.CODEC);
        SET_LOOT_TABLE = register("set_loot_table", SetContainerLootTable.CODEC);
        EXPLOSION_DECAY = register("explosion_decay", ApplyExplosionDecay.CODEC);
        SET_LORE = register("set_lore", SetLoreFunction.CODEC);
        FILL_PLAYER_HEAD = register("fill_player_head", FillPlayerHead.CODEC);
        COPY_NBT = register("copy_nbt", CopyNbtFunction.CODEC);
        COPY_STATE = register("copy_state", CopyBlockState.CODEC);
        SET_BANNER_PATTERN = register("set_banner_pattern", SetBannerPatternFunction.CODEC);
        SET_POTION = register("set_potion", SetPotionFunction.CODEC);
        SET_INSTRUMENT = register("set_instrument", SetInstrumentFunction.CODEC);
        REFERENCE = register("reference", FunctionReference.CODEC);
        SEQUENCE = register("sequence", SequenceFunction.CODEC);
    }
}

