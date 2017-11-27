package net.minecraft.crafting.recipe;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.banner.BannerPattern;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.BannerItem;
import net.minecraft.item.DyeColor;
import net.minecraft.item.DyeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.world.World;

public class BannerAddPatternRecipe extends CustomRecipe {
    public BannerAddPatternRecipe(Identifier identifier) {
        super(identifier);
    }

    @Override
    public boolean matches(CraftingInventory craftingInventory, World world) {
        boolean bl = false;

        for (int i = 0; i < craftingInventory.getSize(); i++) {
            ItemStack itemStack = craftingInventory.getItem(i);
            if (itemStack.getItem() instanceof BannerItem) {
                if (bl) {
                    return false;
                }

                if (BannerBlockEntity.getPatternCount(itemStack) >= 6) {
                    return false;
                }

                bl = true;
            }
        }

        return bl && this.findPattern(craftingInventory) != null;
    }

    @Override
    public ItemStack getResult(CraftingInventory craftingInventory) {
        ItemStack itemStack = ItemStack.EMPTY;

        for (int i = 0; i < craftingInventory.getSize(); i++) {
            ItemStack itemStack2 = craftingInventory.getItem(i);
            if (!itemStack2.isEmpty() && itemStack2.getItem() instanceof BannerItem) {
                itemStack = itemStack2.copy();
                itemStack.setSize(1);
                break;
            }
        }

        BannerPattern bannerPattern = this.findPattern(craftingInventory);
        if (bannerPattern != null) {
            DyeColor dyeColor = DyeColor.WHITE;

            for (int j = 0; j < craftingInventory.getSize(); j++) {
                Item item = craftingInventory.getItem(j).getItem();
                if (item instanceof DyeItem) {
                    dyeColor = ((DyeItem)item).getColor();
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
            nbtCompound2.putInt("Color", dyeColor.getId());
            nbtList.addElement(nbtCompound2);
        }

        return itemStack;
    }

    @Nullable
    private BannerPattern findPattern(CraftingInventory craftingInventory) {
        for (BannerPattern bannerPattern : BannerPattern.values()) {
            if (bannerPattern.hasPattern()) {
                boolean bl = true;
                if (bannerPattern.hasItem()) {
                    boolean bl2 = false;
                    boolean bl3 = false;

                    for (int i = 0; i < craftingInventory.getSize() && bl; i++) {
                        ItemStack itemStack = craftingInventory.getItem(i);
                        if (!itemStack.isEmpty() && !(itemStack.getItem() instanceof BannerItem)) {
                            if (itemStack.getItem() instanceof DyeItem) {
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
                    DyeColor dyeColor = null;

                    for (int j = 0; j < craftingInventory.getSize() && bl; j++) {
                        int k = j / 3;
                        int l = j % 3;
                        ItemStack itemStack2 = craftingInventory.getItem(j);
                        Item item = itemStack2.getItem();
                        if (!itemStack2.isEmpty() && !(item instanceof BannerItem)) {
                            if (!(item instanceof DyeItem)) {
                                bl = false;
                                break;
                            }

                            DyeColor dyeColor2 = ((DyeItem)item).getColor();
                            if (dyeColor != null && dyeColor != dyeColor2) {
                                bl = false;
                                break;
                            }

                            if (bannerPattern.getPatterns()[k].charAt(l) == ' ') {
                                bl = false;
                                break;
                            }

                            dyeColor = dyeColor2;
                        } else if (bannerPattern.getPatterns()[k].charAt(l) != ' ') {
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

    @Environment(EnvType.CLIENT)
    @Override
    public boolean fits(int i, int j) {
        return i >= 3 && j >= 3;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializers.BANNER_ADD_PATTERN;
    }
}

