package net.minecraft.crafting.recipe;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerBlock;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SuspiciousStewItem;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.ItemTags;
import net.minecraft.world.World;

public class SuspiciousStewRecipe extends CustomRecipe {
    public SuspiciousStewRecipe(Identifier identifier) {
        super(identifier);
    }

    @Override
    public boolean matches(Inventory inventory, World world) {
        if (!(inventory instanceof CraftingInventory)) {
            return false;
        }

        boolean bl = false;
        boolean bl2 = false;
        boolean bl3 = false;
        boolean bl4 = false;

        for (int i = 0; i < inventory.getSize(); i++) {
            ItemStack itemStack = inventory.getItem(i);
            if (!itemStack.isEmpty()) {
                if (itemStack.getItem() == Blocks.BROWN_MUSHROOM.asItem() && !bl3) {
                    bl3 = true;
                } else if (itemStack.getItem() == Blocks.RED_MUSHROOM.asItem() && !bl2) {
                    bl2 = true;
                } else if (itemStack.getItem().is(ItemTags.SMALL_FLOWERS) && !bl) {
                    bl = true;
                } else {
                    if (itemStack.getItem() != Items.BOWL || bl4) {
                        return false;
                    }

                    bl4 = true;
                }
            }
        }

        return bl && bl3 && bl2 && bl4;
    }

    @Override
    public ItemStack getResult(Inventory inventory) {
        ItemStack itemStack = ItemStack.EMPTY;

        for (int i = 0; i < inventory.getSize(); i++) {
            ItemStack itemStack2 = inventory.getItem(i);
            if (!itemStack2.isEmpty() && itemStack2.getItem().is(ItemTags.SMALL_FLOWERS)) {
                itemStack = itemStack2;
                break;
            }
        }

        ItemStack itemStack3 = new ItemStack(Items.SUSPICIOUS_STEW, 1);
        if (itemStack.getItem() instanceof BlockItem && ((BlockItem)itemStack.getItem()).getBlock() instanceof FlowerBlock) {
            FlowerBlock flowerBlock = (FlowerBlock)((BlockItem)itemStack.getItem()).getBlock();
            StatusEffect statusEffect = flowerBlock.getEffect();
            SuspiciousStewItem.addEffectToItem(itemStack3, statusEffect, flowerBlock.getEffectDuration());
        }

        return itemStack3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean fits(int i, int j) {
        return i >= 2 && j >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializers.SUSPICIOUS_STEW;
    }
}

