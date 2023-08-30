package net.minecraft.world.item.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class CraftingRecipeCodecs {
    private static final Codec<Item> ITEM_NONAIR_CODEC;
    public static final Codec<ItemStack> ITEMSTACK_OBJECT_CODEC;
    static final Codec<ItemStack> ITEMSTACK_NONAIR_CODEC;

    static {
        ITEM_NONAIR_CODEC = ExtraCodecs.validate(BuiltInRegistries.ITEM.byNameCodec(), (item) -> {
            return item == Items.AIR ? DataResult.error(() -> {
                return "Crafting result must not be minecraft:air";
            }) : DataResult.success(item);
        });
        ITEMSTACK_OBJECT_CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(ITEM_NONAIR_CODEC.fieldOf("item").forGetter(ItemStack::getItem), ExtraCodecs.strictOptionalField(ExtraCodecs.POSITIVE_INT, "count", 1).forGetter(ItemStack::getCount)).apply(instance, (BiFunction)(ItemStack::new));
        });
        ITEMSTACK_NONAIR_CODEC = ExtraCodecs.validate(BuiltInRegistries.ITEM.byNameCodec(), (item) -> {
            return item == Items.AIR ? DataResult.error(() -> {
                return "Empty ingredient not allowed here";
            }) : DataResult.success(item);
        }).xmap(ItemStack::new, ItemStack::getItem);
    }
}

