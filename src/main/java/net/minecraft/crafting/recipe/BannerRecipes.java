package net.minecraft.crafting.recipe;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.banner.BannerPattern;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.BannerItem;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.util.DefaultedList;
import net.minecraft.world.World;

public class BannerRecipes {
    void register(CraftingManager craftingManager) {
        craftingManager.register(new BannerRecipes.DuplicatePattern());
        craftingManager.register(new BannerRecipes.AddPattern());
    }

    static class AddPattern extends Recipe {
        public AddPattern() {
            super(new Identifier("banneraddpattern"));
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

            BannerPattern bannerPattern = this.getPattern(craftingInventory);
            if (bannerPattern != null) {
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
                nbtCompound2.putString("Pattern", bannerPattern.getId());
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

        @Environment(EnvType.CLIENT)
        @Override
        public List<ItemStack> getIngredients() {
            return Lists.newArrayList();
        }

        @Nullable
        private BannerPattern getPattern(CraftingInventory craftingInventory) {
            for (BannerPattern bannerPattern : BannerPattern.values()) {
                if (bannerPattern.hasPattern()) {
                    boolean bl = true;
                    if (bannerPattern.hasItem()) {
                        boolean bl2 = false;
                        boolean bl3 = false;

                        for (int i = 0; i < craftingInventory.getSize() && bl; i++) {
                            ItemStack itemStack = craftingInventory.getItem(i);
                            if (!itemStack.isEmpty() && itemStack.getItem() != Items.BANNER) {
                                if (itemStack.getItem() == Items.DYE) {
                                    if (bl3) {
                                        bl = false;
                                        break;
                                    }

                                    bl3 = true;
                                } else {
                                    if (bl2 || !itemStack.matchesItem(bannerPattern.getItem())) {
                                        bl = false;
                                        break;
                                    }

                                    bl2 = true;
                                }
                            }
                        }

                        if (!bl2 || !bl3) {
                            bl = false;
                        }
                    } else if (craftingInventory.getSize() == bannerPattern.getPatterns().length * bannerPattern.getPatterns()[0].length()) {
                        int j = -1;

                        for (int k = 0; k < craftingInventory.getSize() && bl; k++) {
                            int l = k / 3;
                            int m = k % 3;
                            ItemStack itemStack2 = craftingInventory.getItem(k);
                            if (!itemStack2.isEmpty() && itemStack2.getItem() != Items.BANNER) {
                                if (itemStack2.getItem() != Items.DYE) {
                                    bl = false;
                                    break;
                                }

                                if (j != -1 && j != itemStack2.getMetadata()) {
                                    bl = false;
                                    break;
                                }

                                if (bannerPattern.getPatterns()[l].charAt(m) == ' ') {
                                    bl = false;
                                    break;
                                }

                                j = itemStack2.getMetadata();
                            } else if (bannerPattern.getPatterns()[l].charAt(m) != ' ') {
                                bl = false;
                                break;
                            }
                        }
                    } else {
                        bl = false;
                    }

                    if (bl) {
                        return bannerPattern;
                    }
                }
            }

            return null;
        }

        @Override
        public boolean isSpecial() {
            return true;
        }
    }

    static class DuplicatePattern extends Recipe {
        public DuplicatePattern() {
            super(new Identifier("bannerduplicate"));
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

                    DyeColor dyeColor = BannerItem.getBaseColor(itemStack3);
                    boolean bl = BannerBlockEntity.getPatternCount(itemStack3) > 0;
                    if (!itemStack.isEmpty()) {
                        if (bl) {
                            return false;
                        }

                        if (dyeColor != BannerItem.getBaseColor(itemStack)) {
                            return false;
                        }

                        itemStack2 = itemStack3;
                    } else if (!itemStack2.isEmpty()) {
                        if (!bl) {
                            return false;
                        }

                        if (dyeColor != BannerItem.getBaseColor(itemStack2)) {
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

        @Environment(EnvType.CLIENT)
        @Override
        public List<ItemStack> getIngredients() {
            return Lists.newArrayList();
        }

        @Override
        public boolean isSpecial() {
            return true;
        }
    }
}

