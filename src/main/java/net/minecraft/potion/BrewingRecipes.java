package net.minecraft.potion;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.crafting.recipe.Ingredient;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PotionItem;
import net.minecraft.util.registry.Registry;

public class BrewingRecipes {
    private static final List<BrewingRecipes.Recipe<Potion>> POTION_RECIPES = Lists.newArrayList();
    private static final List<BrewingRecipes.Recipe<Item>> BOTTLE_RECIPES = Lists.newArrayList();
    private static final List<Ingredient> BOTTLE_ITEMS = Lists.newArrayList();
    private static final Predicate<ItemStack> BOTTLE_ITEM_PREDICATE = itemStack -> {
        for (Ingredient ingredient : BOTTLE_ITEMS) {
            if (ingredient.test(itemStack)) {
                return true;
            }
        }

        return false;
    };

    public static boolean isIngredient(ItemStack itemStack) {
        return isBottleIngredient(itemStack) || isPotionIngredient(itemStack);
    }

    protected static boolean isBottleIngredient(ItemStack itemStack) {
        int i = 0;

        for (int j = BOTTLE_RECIPES.size(); i < j; i++) {
            if (BOTTLE_RECIPES.get(i).ingredient.test(itemStack)) {
                return true;
            }
        }

        return false;
    }

    protected static boolean isPotionIngredient(ItemStack itemStack) {
        int i = 0;

        for (int j = POTION_RECIPES.size(); i < j; i++) {
            if (POTION_RECIPES.get(i).ingredient.test(itemStack)) {
                return true;
            }
        }

        return false;
    }

    public static boolean m_60649517(Potion potion) {
        int i = 0;

        for (int j = POTION_RECIPES.size(); i < j; i++) {
            if (POTION_RECIPES.get(i).result == potion) {
                return true;
            }
        }

        return false;
    }

    public static boolean hasRecipe(ItemStack itemStack, ItemStack itemStack2) {
        return !BOTTLE_ITEM_PREDICATE.test(itemStack) ? false : hasBottleRecipe(itemStack, itemStack2) || hasPotionRecipe(itemStack, itemStack2);
    }

    protected static boolean hasBottleRecipe(ItemStack itemStack, ItemStack itemStack2) {
        Item item = itemStack.getItem();
        int i = 0;

        for (int j = BOTTLE_RECIPES.size(); i < j; i++) {
            BrewingRecipes.Recipe<Item> recipe = BOTTLE_RECIPES.get(i);
            if (recipe.bottle == item && recipe.ingredient.test(itemStack2)) {
                return true;
            }
        }

        return false;
    }

    protected static boolean hasPotionRecipe(ItemStack itemStack, ItemStack itemStack2) {
        Potion potion = PotionUtils.getPotion(itemStack);
        int i = 0;

        for (int j = POTION_RECIPES.size(); i < j; i++) {
            BrewingRecipes.Recipe<Potion> recipe = POTION_RECIPES.get(i);
            if (recipe.bottle == potion && recipe.ingredient.test(itemStack2)) {
                return true;
            }
        }

        return false;
    }

    public static ItemStack applyIngredient(ItemStack itemStack, ItemStack itemStack2) {
        if (!itemStack2.isEmpty()) {
            Potion potion = PotionUtils.getPotion(itemStack2);
            Item item = itemStack2.getItem();
            int i = 0;

            for (int j = BOTTLE_RECIPES.size(); i < j; i++) {
                BrewingRecipes.Recipe<Item> recipe = BOTTLE_RECIPES.get(i);
                if (recipe.bottle == item && recipe.ingredient.test(itemStack)) {
                    return PotionUtils.setPotion(new ItemStack(recipe.result), potion);
                }
            }

            i = 0;

            for (int l = POTION_RECIPES.size(); i < l; i++) {
                BrewingRecipes.Recipe<Potion> recipe2 = POTION_RECIPES.get(i);
                if (recipe2.bottle == potion && recipe2.ingredient.test(itemStack)) {
                    return PotionUtils.setPotion(new ItemStack(item), recipe2.result);
                }
            }
        }

        return itemStack2;
    }

    public static void init() {
        registerBottleItem(Items.POTION);
        registerBottleItem(Items.SPLASH_POTION);
        registerBottleItem(Items.LINGERING_POTION);
        registerBottleRecipe(Items.POTION, Items.GUNPOWDER, Items.SPLASH_POTION);
        registerBottleRecipe(Items.SPLASH_POTION, Items.DRAGON_BREATH, Items.LINGERING_POTION);
        registerPotionRecipe(Potions.WATER, Items.SPECKLED_MELON, Potions.MUNDANE);
        registerPotionRecipe(Potions.WATER, Items.GHAST_TEAR, Potions.MUNDANE);
        registerPotionRecipe(Potions.WATER, Items.RABBIT_FOOT, Potions.MUNDANE);
        registerPotionRecipe(Potions.WATER, Items.BLAZE_POWDER, Potions.MUNDANE);
        registerPotionRecipe(Potions.WATER, Items.SPIDER_EYE, Potions.MUNDANE);
        registerPotionRecipe(Potions.WATER, Items.SUGAR, Potions.MUNDANE);
        registerPotionRecipe(Potions.WATER, Items.MAGMA_CREAM, Potions.MUNDANE);
        registerPotionRecipe(Potions.WATER, Items.GLOWSTONE_DUST, Potions.THICK);
        registerPotionRecipe(Potions.WATER, Items.REDSTONE, Potions.MUNDANE);
        registerPotionRecipe(Potions.WATER, Items.NETHER_WART, Potions.AWKWARD);
        registerPotionRecipe(Potions.AWKWARD, Items.GOLDEN_CARROT, Potions.NIGHT_VISION);
        registerPotionRecipe(Potions.NIGHT_VISION, Items.REDSTONE, Potions.LONG_NIGHT_VISION);
        registerPotionRecipe(Potions.NIGHT_VISION, Items.FERMENTED_SPIDER_EYE, Potions.INVISIBILITY);
        registerPotionRecipe(Potions.LONG_NIGHT_VISION, Items.FERMENTED_SPIDER_EYE, Potions.LONG_INVISIBILITY);
        registerPotionRecipe(Potions.INVISIBILITY, Items.REDSTONE, Potions.LONG_INVISIBILITY);
        registerPotionRecipe(Potions.AWKWARD, Items.MAGMA_CREAM, Potions.FIRE_RESISTANCE);
        registerPotionRecipe(Potions.FIRE_RESISTANCE, Items.REDSTONE, Potions.LONG_FIRE_RESISTANCE);
        registerPotionRecipe(Potions.AWKWARD, Items.RABBIT_FOOT, Potions.LEAPING);
        registerPotionRecipe(Potions.LEAPING, Items.REDSTONE, Potions.LONG_LEAPING);
        registerPotionRecipe(Potions.LEAPING, Items.GLOWSTONE_DUST, Potions.STRONG_LEAPING);
        registerPotionRecipe(Potions.LEAPING, Items.FERMENTED_SPIDER_EYE, Potions.SLOWNESS);
        registerPotionRecipe(Potions.LONG_LEAPING, Items.FERMENTED_SPIDER_EYE, Potions.LONG_SLOWNESS);
        registerPotionRecipe(Potions.SLOWNESS, Items.REDSTONE, Potions.LONG_SLOWNESS);
        registerPotionRecipe(Potions.SLOWNESS, Items.GLOWSTONE_DUST, Potions.STRONG_SLOWNESS);
        registerPotionRecipe(Potions.AWKWARD, Items.TURTLE_HELMET, Potions.TURTLE_MASTER);
        registerPotionRecipe(Potions.TURTLE_MASTER, Items.REDSTONE, Potions.LONG_TURTLE_MASTER);
        registerPotionRecipe(Potions.TURTLE_MASTER, Items.GLOWSTONE_DUST, Potions.STRONG_TURTLE_MASTER);
        registerPotionRecipe(Potions.SWIFTNESS, Items.FERMENTED_SPIDER_EYE, Potions.SLOWNESS);
        registerPotionRecipe(Potions.LONG_SWIFTNESS, Items.FERMENTED_SPIDER_EYE, Potions.LONG_SLOWNESS);
        registerPotionRecipe(Potions.AWKWARD, Items.SUGAR, Potions.SWIFTNESS);
        registerPotionRecipe(Potions.SWIFTNESS, Items.REDSTONE, Potions.LONG_SWIFTNESS);
        registerPotionRecipe(Potions.SWIFTNESS, Items.GLOWSTONE_DUST, Potions.STRONG_SWIFTNESS);
        registerPotionRecipe(Potions.AWKWARD, Items.PUFFERFISH, Potions.WATER_BREATHING);
        registerPotionRecipe(Potions.WATER_BREATHING, Items.REDSTONE, Potions.LONG_WATER_BREATHING);
        registerPotionRecipe(Potions.AWKWARD, Items.SPECKLED_MELON, Potions.HEALING);
        registerPotionRecipe(Potions.HEALING, Items.GLOWSTONE_DUST, Potions.STRONG_HEALING);
        registerPotionRecipe(Potions.HEALING, Items.FERMENTED_SPIDER_EYE, Potions.HARMING);
        registerPotionRecipe(Potions.STRONG_HEALING, Items.FERMENTED_SPIDER_EYE, Potions.STRONG_HARMING);
        registerPotionRecipe(Potions.HARMING, Items.GLOWSTONE_DUST, Potions.STRONG_HARMING);
        registerPotionRecipe(Potions.POISON, Items.FERMENTED_SPIDER_EYE, Potions.HARMING);
        registerPotionRecipe(Potions.LONG_POISON, Items.FERMENTED_SPIDER_EYE, Potions.HARMING);
        registerPotionRecipe(Potions.STRONG_POISON, Items.FERMENTED_SPIDER_EYE, Potions.STRONG_HARMING);
        registerPotionRecipe(Potions.AWKWARD, Items.SPIDER_EYE, Potions.POISON);
        registerPotionRecipe(Potions.POISON, Items.REDSTONE, Potions.LONG_POISON);
        registerPotionRecipe(Potions.POISON, Items.GLOWSTONE_DUST, Potions.STRONG_POISON);
        registerPotionRecipe(Potions.AWKWARD, Items.GHAST_TEAR, Potions.REGENERATION);
        registerPotionRecipe(Potions.REGENERATION, Items.REDSTONE, Potions.LONG_REGENERATION);
        registerPotionRecipe(Potions.REGENERATION, Items.GLOWSTONE_DUST, Potions.STRONG_REGENERATION);
        registerPotionRecipe(Potions.AWKWARD, Items.BLAZE_POWDER, Potions.STRENGTH);
        registerPotionRecipe(Potions.STRENGTH, Items.REDSTONE, Potions.LONG_STRENGTH);
        registerPotionRecipe(Potions.STRENGTH, Items.GLOWSTONE_DUST, Potions.STRONG_STRENGTH);
        registerPotionRecipe(Potions.WATER, Items.FERMENTED_SPIDER_EYE, Potions.WEAKNESS);
        registerPotionRecipe(Potions.WEAKNESS, Items.REDSTONE, Potions.LONG_WEAKNESS);
        registerPotionRecipe(Potions.AWKWARD, Items.PHANTOM_MEMBRANE, Potions.SLOW_FALLING);
        registerPotionRecipe(Potions.SLOW_FALLING, Items.REDSTONE, Potions.LONG_FLOW_FALLING);
    }

    private static void registerBottleRecipe(Item item, Item item2, Item item3) {
        if (!(item instanceof PotionItem)) {
            throw new IllegalArgumentException("Expected a potion, got: " + Registry.ITEM.getKey(item));
        }

        if (!(item3 instanceof PotionItem)) {
            throw new IllegalArgumentException("Expected a potion, got: " + Registry.ITEM.getKey(item3));
        }

        BOTTLE_RECIPES.add(new BrewingRecipes.Recipe<>(item, Ingredient.of(item2), item3));
    }

    private static void registerBottleItem(Item item) {
        if (!(item instanceof PotionItem)) {
            throw new IllegalArgumentException("Expected a potion, got: " + Registry.ITEM.getKey(item));
        }

        BOTTLE_ITEMS.add(Ingredient.of(item));
    }

    private static void registerPotionRecipe(Potion potion, Item item, Potion potion2) {
        POTION_RECIPES.add(new BrewingRecipes.Recipe<>(potion, Ingredient.of(item), potion2));
    }

    static class Recipe<T> {
        private final T bottle;
        private final Ingredient ingredient;
        private final T result;

        public Recipe(T object, Ingredient ingredient, T object2) {
            this.bottle = object;
            this.ingredient = ingredient;
            this.result = object2;
        }
    }
}

