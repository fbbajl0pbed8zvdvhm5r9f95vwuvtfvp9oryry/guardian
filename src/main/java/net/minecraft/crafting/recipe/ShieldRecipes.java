package net.minecraft.crafting.recipe;

import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class ShieldRecipes {
    public void register(CraftingManager craftingManager) {
        craftingManager.registerShaped(new ItemStack(Items.SHIELD), "WoW", "WWW", " W ", 'W', Blocks.PLANKS, 'o', Items.IRON_INGOT);
        craftingManager.register(new ShieldRecipes.Decoration());
    }

    static class Decoration implements Recipe {
        private Decoration() {
        }

        @Override
        public boolean matches(CraftingInventory craftingInventory, World world) {
            ItemStack itemStack = null;
            ItemStack itemStack2 = null;

            for (int i = 0; i < craftingInventory.getSize(); i++) {
                ItemStack itemStack3 = craftingInventory.getItem(i);
                if (itemStack3 != null) {
                    if (itemStack3.getItem() == Items.BANNER) {
                        if (itemStack2 != null) {
                            return false;
                        }

                        itemStack2 = itemStack3;
                    } else {
                        if (itemStack3.getItem() != Items.SHIELD) {
                            return false;
                        }

                        if (itemStack != null) {
                            return false;
                        }

                        if (itemStack3.getNbt("BlockEntityTag", false) != null) {
                            return false;
                        }

                        itemStack = itemStack3;
                    }
                }
            }

            return itemStack != null && itemStack2 != null;
        }

        @Override
        public ItemStack getResult(CraftingInventory craftingInventory) {
            ItemStack itemStack = null;

            for (int i = 0; i < craftingInventory.getSize(); i++) {
                ItemStack itemStack2 = craftingInventory.getItem(i);
                if (itemStack2 != null && itemStack2.getItem() == Items.BANNER) {
                    itemStack = itemStack2;
                }
            }

            ItemStack itemStack3 = new ItemStack(Items.SHIELD, 1, 0);
            DyeColor dyeColor;
            NbtCompound nbtCompound;
            if (itemStack.hasNbt()) {
                nbtCompound = (NbtCompound)itemStack.getNbt().copy();
                dyeColor = DyeColor.byMetadata(BannerBlockEntity.getBaseColor(itemStack));
            } else {
                nbtCompound = new NbtCompound();
                dyeColor = DyeColor.byMetadata(itemStack.getDamage());
            }

            itemStack3.setNbt(nbtCompound);
            BannerBlockEntity.setBaseColor(itemStack3, dyeColor);
            return itemStack3;
        }

        @Override
        public int size() {
            return 2;
        }

        @Override
        public ItemStack getResult() {
            return null;
        }

        @Override
        public ItemStack[] getRemainder(CraftingInventory craftingInventory) {
            ItemStack[] itemStacks = new ItemStack[craftingInventory.getSize()];

            for (int i = 0; i < itemStacks.length; i++) {
                ItemStack itemStack = craftingInventory.getItem(i);
                if (itemStack != null) {
                    if (itemStack.getItem().hasRecipeRemainder()) {
                        itemStacks[i] = new ItemStack(itemStack.getItem().getRecipeRemainder());
                    } else if (itemStack.getItem() == Items.BANNER) {
                        itemStacks[i] = itemStack.copy();
                        itemStacks[i].size = 1;
                    }
                }
            }

            return itemStacks;
        }
    }
}

