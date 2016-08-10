package net.minecraft.crafting.recipe;

import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.DefaultedList;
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
            ItemStack itemStack = ItemStack.EMPTY;
            ItemStack itemStack2 = ItemStack.EMPTY;

            for (int i = 0; i < craftingInventory.getSize(); i++) {
                ItemStack itemStack3 = craftingInventory.getItem(i);
                if (!itemStack3.isEmpty()) {
                    if (itemStack3.getItem() == Items.BANNER) {
                        if (!itemStack2.isEmpty()) {
                            return false;
                        }

                        itemStack2 = itemStack3;
                    } else {
                        if (itemStack3.getItem() != Items.SHIELD) {
                            return false;
                        }

                        if (!itemStack.isEmpty()) {
                            return false;
                        }

                        if (itemStack3.getNbt("BlockEntityTag") != null) {
                            return false;
                        }

                        itemStack = itemStack3;
                    }
                }
            }

            return !itemStack.isEmpty() && !itemStack2.isEmpty();
        }

        @Override
        public ItemStack getResult(CraftingInventory craftingInventory) {
            ItemStack itemStack = ItemStack.EMPTY;

            for (int i = 0; i < craftingInventory.getSize(); i++) {
                ItemStack itemStack2 = craftingInventory.getItem(i);
                if (!itemStack2.isEmpty() && itemStack2.getItem() == Items.BANNER) {
                    itemStack = itemStack2;
                }
            }

            ItemStack itemStack3 = new ItemStack(Items.SHIELD, 1, 0);
            DyeColor dyeColor;
            NbtCompound nbtCompound;
            if (itemStack.hasNbt()) {
                nbtCompound = itemStack.getNbt().copy();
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
            return ItemStack.EMPTY;
        }

        @Override
        public DefaultedList<ItemStack> getRemainder(CraftingInventory craftingInventory) {
            DefaultedList<ItemStack> defaultedList = DefaultedList.of(craftingInventory.getSize(), ItemStack.EMPTY);

            for (int i = 0; i < defaultedList.size(); i++) {
                ItemStack itemStack = craftingInventory.getItem(i);
                if (itemStack.getItem().hasRecipeRemainder()) {
                    defaultedList.set(i, new ItemStack(itemStack.getItem().getRecipeRemainder()));
                }
            }

            return defaultedList;
        }
    }
}

