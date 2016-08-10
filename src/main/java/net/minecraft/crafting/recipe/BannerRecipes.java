package net.minecraft.crafting.recipe;

import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.DefaultedList;
import net.minecraft.world.World;

public class BannerRecipes {
    void register(CraftingManager craftingManager) {
        for (DyeColor dyeColor : DyeColor.values()) {
            craftingManager.registerShaped(
                new ItemStack(Items.BANNER, 1, dyeColor.getMetadata()),
                "###",
                "###",
                " | ",
                '#',
                new ItemStack(Blocks.WOOL, 1, dyeColor.getId()),
                '|',
                Items.STICK
            );
        }

        craftingManager.register(new BannerRecipes.DuplicatePattern());
        craftingManager.register(new BannerRecipes.AddPattern());
    }

    static class AddPattern implements Recipe {
        private AddPattern() {
        }

        @Override
        public boolean matches(CraftingInventory craftingInventory, World world) {
            boolean bl = false;

            for (int i = 0; i < craftingInventory.getSize(); i++) {
                ItemStack itemStack = craftingInventory.getItem(i);
                if (itemStack.getItem() == Items.BANNER) {
                    if (bl) {
                        return false;
                    }

                    if (BannerBlockEntity.getPatternCount(itemStack) >= 6) {
                        return false;
                    }

                    bl = true;
                }
            }

            return !bl ? false : this.getPattern(craftingInventory) != null;
        }

        @Override
        public ItemStack getResult(CraftingInventory craftingInventory) {
            ItemStack itemStack = ItemStack.EMPTY;

            for (int i = 0; i < craftingInventory.getSize(); i++) {
                ItemStack itemStack2 = craftingInventory.getItem(i);
                if (!itemStack2.isEmpty() && itemStack2.getItem() == Items.BANNER) {
                    itemStack = itemStack2.copy();
                    itemStack.setSize(1);
                    break;
                }
            }

            BannerBlockEntity.Pattern pattern = this.getPattern(craftingInventory);
            if (pattern != null) {
                int j = 0;

                for (int k = 0; k < craftingInventory.getSize(); k++) {
                    ItemStack itemStack3 = craftingInventory.getItem(k);
                    if (itemStack3.getItem() == Items.DYE) {
                        j = itemStack3.getMetadata();
                        break;
                    }
                }

                NbtCompound nbtCompound = itemStack.getOrCreateNbt("BlockEntityTag");
                NbtList nbtList;
                if (nbtCompound.contains("Patterns", 9)) {
                    nbtList = nbtCompound.getList("Patterns", 10);
                } else {
                    nbtList = new NbtList();
                    nbtCompound.put("Patterns", nbtList);
                }

                NbtCompound nbtCompound2 = new NbtCompound();
                nbtCompound2.putString("Pattern", pattern.getHash());
                nbtCompound2.putInt("Color", j);
                nbtList.addElement(nbtCompound2);
            }

            return itemStack;
        }

        @Override
        public int size() {
            return 10;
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

        @Nullable
        private BannerBlockEntity.Pattern getPattern(CraftingInventory craftingInventory) {
            for (BannerBlockEntity.Pattern pattern : BannerBlockEntity.Pattern.values()) {
                if (pattern.hasPattern()) {
                    boolean bl = true;
                    if (pattern.hasItem()) {
                        boolean bl2 = false;
                        boolean bl3 = false;

                        for (int k = 0; k < craftingInventory.getSize() && bl; k++) {
                            ItemStack itemStack = craftingInventory.getItem(k);
                            if (itemStack.getItem() != Items.BANNER) {
                                if (itemStack.getItem() == Items.DYE) {
                                    if (bl3) {
                                        bl = false;
                                        break;
                                    }

                                    bl3 = true;
                                } else {
                                    if (bl2 || !itemStack.matchesItem(pattern.getItem())) {
                                        bl = false;
                                        break;
                                    }

                                    bl2 = true;
                                }
                            }
                        }

                        if (!bl2) {
                            bl = false;
                        }
                    } else if (craftingInventory.getSize() == pattern.getPatterns().length * pattern.getPatterns()[0].length()) {
                        int l = -1;

                        for (int m = 0; m < craftingInventory.getSize() && bl; m++) {
                            int n = m / 3;
                            int o = m % 3;
                            ItemStack itemStack2 = craftingInventory.getItem(m);
                            if (itemStack2.getItem() == Items.BANNER) {
                                if (pattern.getPatterns()[n].charAt(o) != ' ') {
                                    bl = false;
                                    break;
                                }
                            } else {
                                if (itemStack2.getItem() != Items.DYE) {
                                    bl = false;
                                    break;
                                }

                                if (l != -1 && l != itemStack2.getMetadata()) {
                                    bl = false;
                                    break;
                                }

                                if (pattern.getPatterns()[n].charAt(o) == ' ') {
                                    bl = false;
                                    break;
                                }

                                l = itemStack2.getMetadata();
                            }
                        }
                    } else {
                        bl = false;
                    }

                    if (bl) {
                        return pattern;
                    }
                }
            }

            return null;
        }
    }

    static class DuplicatePattern implements Recipe {
        private DuplicatePattern() {
        }

        @Override
        public boolean matches(CraftingInventory craftingInventory, World world) {
            ItemStack itemStack = ItemStack.EMPTY;
            ItemStack itemStack2 = ItemStack.EMPTY;

            for (int i = 0; i < craftingInventory.getSize(); i++) {
                ItemStack itemStack3 = craftingInventory.getItem(i);
                if (!itemStack3.isEmpty()) {
                    if (itemStack3.getItem() != Items.BANNER) {
                        return false;
                    }

                    if (!itemStack.isEmpty() && !itemStack2.isEmpty()) {
                        return false;
                    }

                    int j = BannerBlockEntity.getBaseColor(itemStack3);
                    boolean bl = BannerBlockEntity.getPatternCount(itemStack3) > 0;
                    if (!itemStack.isEmpty()) {
                        if (bl) {
                            return false;
                        }

                        if (j != BannerBlockEntity.getBaseColor(itemStack)) {
                            return false;
                        }

                        itemStack2 = itemStack3;
                    } else if (!itemStack2.isEmpty()) {
                        if (!bl) {
                            return false;
                        }

                        if (j != BannerBlockEntity.getBaseColor(itemStack2)) {
                            return false;
                        }

                        itemStack = itemStack3;
                    } else if (bl) {
                        itemStack = itemStack3;
                    } else {
                        itemStack2 = itemStack3;
                    }
                }
            }

            return !itemStack.isEmpty() && !itemStack2.isEmpty();
        }

        @Override
        public ItemStack getResult(CraftingInventory craftingInventory) {
            for (int i = 0; i < craftingInventory.getSize(); i++) {
                ItemStack itemStack = craftingInventory.getItem(i);
                if (!itemStack.isEmpty() && BannerBlockEntity.getPatternCount(itemStack) > 0) {
                    ItemStack itemStack2 = itemStack.copy();
                    itemStack2.setSize(1);
                    return itemStack2;
                }
            }

            return ItemStack.EMPTY;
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
                if (!itemStack.isEmpty()) {
                    if (itemStack.getItem().hasRecipeRemainder()) {
                        defaultedList.set(i, new ItemStack(itemStack.getItem().getRecipeRemainder()));
                    } else if (itemStack.hasNbt() && BannerBlockEntity.getPatternCount(itemStack) > 0) {
                        ItemStack itemStack2 = itemStack.copy();
                        itemStack2.setSize(1);
                        defaultedList.set(i, itemStack2);
                    }
                }
            }

            return defaultedList;
        }
    }
}

