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
                if (itemStack != null && itemStack.getItem() == Items.BANNER) {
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

        @Nullable
        @Override
        public ItemStack getResult(CraftingInventory craftingInventory) {
            ItemStack itemStack = null;

            for (int i = 0; i < craftingInventory.getSize(); i++) {
                ItemStack itemStack2 = craftingInventory.getItem(i);
                if (itemStack2 != null && itemStack2.getItem() == Items.BANNER) {
                    itemStack = itemStack2.copy();
                    itemStack.size = 1;
                    break;
                }
            }

            BannerBlockEntity.Pattern pattern = this.getPattern(craftingInventory);
            if (pattern != null) {
                int j = 0;

                for (int k = 0; k < craftingInventory.getSize(); k++) {
                    ItemStack itemStack3 = craftingInventory.getItem(k);
                    if (itemStack3 != null && itemStack3.getItem() == Items.DYE) {
                        j = itemStack3.getMetadata();
                        break;
                    }
                }

                NbtCompound nbtCompound = itemStack.getNbt("BlockEntityTag", true);
                NbtList nbtList = null;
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

        @Nullable
        @Override
        public ItemStack getResult() {
            return null;
        }

        @Override
        public ItemStack[] getRemainder(CraftingInventory craftingInventory) {
            ItemStack[] itemStacks = new ItemStack[craftingInventory.getSize()];

            for (int i = 0; i < itemStacks.length; i++) {
                ItemStack itemStack = craftingInventory.getItem(i);
                if (itemStack != null && itemStack.getItem().hasRecipeRemainder()) {
                    itemStacks[i] = new ItemStack(itemStack.getItem().getRecipeRemainder());
                }
            }

            return itemStacks;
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
                            if (itemStack != null && itemStack.getItem() != Items.BANNER) {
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
                            if (itemStack2 != null && itemStack2.getItem() != Items.BANNER) {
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
                            } else if (pattern.getPatterns()[n].charAt(o) != ' ') {
                                bl = false;
                                break;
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
            ItemStack itemStack = null;
            ItemStack itemStack2 = null;

            for (int i = 0; i < craftingInventory.getSize(); i++) {
                ItemStack itemStack3 = craftingInventory.getItem(i);
                if (itemStack3 != null) {
                    if (itemStack3.getItem() != Items.BANNER) {
                        return false;
                    }

                    if (itemStack != null && itemStack2 != null) {
                        return false;
                    }

                    int j = BannerBlockEntity.getBaseColor(itemStack3);
                    boolean bl = BannerBlockEntity.getPatternCount(itemStack3) > 0;
                    if (itemStack != null) {
                        if (bl) {
                            return false;
                        }

                        if (j != BannerBlockEntity.getBaseColor(itemStack)) {
                            return false;
                        }

                        itemStack2 = itemStack3;
                    } else if (itemStack2 != null) {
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

            return itemStack != null && itemStack2 != null;
        }

        @Nullable
        @Override
        public ItemStack getResult(CraftingInventory craftingInventory) {
            for (int i = 0; i < craftingInventory.getSize(); i++) {
                ItemStack itemStack = craftingInventory.getItem(i);
                if (itemStack != null && BannerBlockEntity.getPatternCount(itemStack) > 0) {
                    ItemStack itemStack2 = itemStack.copy();
                    itemStack2.size = 1;
                    return itemStack2;
                }
            }

            return null;
        }

        @Override
        public int size() {
            return 2;
        }

        @Nullable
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
                    } else if (itemStack.hasNbt() && BannerBlockEntity.getPatternCount(itemStack) > 0) {
                        itemStacks[i] = itemStack.copy();
                        itemStacks[i].size = 1;
                    }
                }
            }

            return itemStacks;
        }
    }
}

