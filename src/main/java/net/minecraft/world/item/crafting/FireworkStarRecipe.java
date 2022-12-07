package net.minecraft.world.item.crafting;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.FireworkRocketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class FireworkStarRecipe extends CustomRecipe {
    private static final Ingredient SHAPE_INGREDIENT = Ingredient.of(
        Items.FIRE_CHARGE,
        Items.FEATHER,
        Items.GOLD_NUGGET,
        Items.SKELETON_SKULL,
        Items.WITHER_SKELETON_SKULL,
        Items.CREEPER_HEAD,
        Items.PLAYER_HEAD,
        Items.DRAGON_HEAD,
        Items.ZOMBIE_HEAD,
        Items.PIGLIN_HEAD
    );
    private static final Ingredient TRAIL_INGREDIENT = Ingredient.of(Items.DIAMOND);
    private static final Ingredient FLICKER_INGREDIENT = Ingredient.of(Items.GLOWSTONE_DUST);
    private static final Map<Item, FireworkRocketItem.Shape> SHAPE_BY_ITEM = Util.make(Maps.newHashMap(), shapeMap -> {
        shapeMap.put(Items.FIRE_CHARGE, FireworkRocketItem.Shape.LARGE_BALL);
        shapeMap.put(Items.FEATHER, FireworkRocketItem.Shape.BURST);
        shapeMap.put(Items.GOLD_NUGGET, FireworkRocketItem.Shape.STAR);
        shapeMap.put(Items.SKELETON_SKULL, FireworkRocketItem.Shape.CREEPER);
        shapeMap.put(Items.WITHER_SKELETON_SKULL, FireworkRocketItem.Shape.CREEPER);
        shapeMap.put(Items.CREEPER_HEAD, FireworkRocketItem.Shape.CREEPER);
        shapeMap.put(Items.PLAYER_HEAD, FireworkRocketItem.Shape.CREEPER);
        shapeMap.put(Items.DRAGON_HEAD, FireworkRocketItem.Shape.CREEPER);
        shapeMap.put(Items.ZOMBIE_HEAD, FireworkRocketItem.Shape.CREEPER);
        shapeMap.put(Items.PIGLIN_HEAD, FireworkRocketItem.Shape.CREEPER);
    });
    private static final Ingredient GUNPOWDER_INGREDIENT = Ingredient.of(Items.GUNPOWDER);

    public FireworkStarRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    /**
     * Used to check if a recipe matches current crafting inventory
     */
    public boolean matches(CraftingContainer inv, Level level) {
        boolean bl = false;
        boolean bl2 = false;
        boolean bl3 = false;
        boolean bl4 = false;
        boolean bl5 = false;

        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack itemStack = inv.getItem(i);
            if (!itemStack.isEmpty()) {
                if (SHAPE_INGREDIENT.test(itemStack)) {
                    if (bl3) {
                        return false;
                    }

                    bl3 = true;
                } else if (FLICKER_INGREDIENT.test(itemStack)) {
                    if (bl5) {
                        return false;
                    }

                    bl5 = true;
                } else if (TRAIL_INGREDIENT.test(itemStack)) {
                    if (bl4) {
                        return false;
                    }

                    bl4 = true;
                } else if (GUNPOWDER_INGREDIENT.test(itemStack)) {
                    if (bl) {
                        return false;
                    }

                    bl = true;
                } else {
                    if (!(itemStack.getItem() instanceof DyeItem)) {
                        return false;
                    }

                    bl2 = true;
                }
            }
        }

        return bl && bl2;
    }

    /**
     * Returns an Item that is the result of this recipe
     */
    public ItemStack assemble(CraftingContainer inv) {
        ItemStack itemStack = new ItemStack(Items.FIREWORK_STAR);
        CompoundTag compoundTag = itemStack.getOrCreateTagElement("Explosion");
        FireworkRocketItem.Shape shape = FireworkRocketItem.Shape.SMALL_BALL;
        List<Integer> list = Lists.newArrayList();

        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack itemStack2 = inv.getItem(i);
            if (!itemStack2.isEmpty()) {
                if (SHAPE_INGREDIENT.test(itemStack2)) {
                    shape = SHAPE_BY_ITEM.get(itemStack2.getItem());
                } else if (FLICKER_INGREDIENT.test(itemStack2)) {
                    compoundTag.putBoolean("Flicker", true);
                } else if (TRAIL_INGREDIENT.test(itemStack2)) {
                    compoundTag.putBoolean("Trail", true);
                } else if (itemStack2.getItem() instanceof DyeItem) {
                    list.add(((DyeItem)itemStack2.getItem()).getDyeColor().getFireworkColor());
                }
            }
        }

        compoundTag.putIntArray("Colors", list);
        compoundTag.putByte("Type", (byte)shape.getId());
        return itemStack;
    }

    /**
     * Used to determine if this recipe can fit in a grid of the given width/height
     */
    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    /**
     * Get the result of this recipe, usually for display purposes (e.g. recipe book). If your recipe has more than one possible result (e.g. it's dynamic and depends on its inputs), then return an empty stack.
     */
    @Override
    public ItemStack getResultItem() {
        return new ItemStack(Items.FIREWORK_STAR);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializer.FIREWORK_STAR;
    }
}

