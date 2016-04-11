package net.minecraft.potion;

import com.google.common.base.Predicate;
import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.item.FishItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PotionItem;

public class BrewingRecipes {
    private static final List<BrewingRecipes.Recipe<Potion>> POTION_RECIPES = Lists.newArrayList();
    private static final List<BrewingRecipes.Recipe<Item>> BOTTLE_RECIPES = Lists.newArrayList();
    private static final List<BrewingRecipes.Ingredient> BOTTLE_ITEMS = Lists.newArrayList();
    private static final Predicate<ItemStack> BOTTLE_ITEM_PREDICATE = new Predicate<ItemStack>() {
        public boolean apply(@Nullable ItemStack itemStack) {
            for (BrewingRecipes.Ingredient ingredient : BrewingRecipes.BOTTLE_ITEMS) {
                if (ingredient.apply(itemStack)) {
                    return true;
                }
            }

            return false;
        }
    };

    public static boolean isIngredient(ItemStack itemStack) {
        return isBottleIngredient(itemStack) || isPotionIngredient(itemStack);
    }

    protected static boolean isBottleIngredient(ItemStack itemStack) {
        int i = 0;

        for (int j = BOTTLE_RECIPES.size(); i < j; i++) {
            if (BOTTLE_RECIPES.get(i).ingredient.apply(itemStack)) {
                return true;
            }
        }

        return false;
    }

    protected static boolean isPotionIngredient(ItemStack itemStack) {
        int i = 0;

        for (int j = POTION_RECIPES.size(); i < j; i++) {
            if (POTION_RECIPES.get(i).ingredient.apply(itemStack)) {
                return true;
            }
        }

        return false;
    }

    public static boolean hasRecipe(ItemStack itemStack, ItemStack itemStack2) {
        return !BOTTLE_ITEM_PREDICATE.apply(itemStack) ? false : hasBottleRecipe(itemStack, itemStack2) || hasPotionRecipe(itemStack, itemStack2);
    }

    protected static boolean hasBottleRecipe(ItemStack itemStack, ItemStack itemStack2) {
        Item item = itemStack.getItem();
        int i = 0;

        for (int j = BOTTLE_RECIPES.size(); i < j; i++) {
            BrewingRecipes.Recipe<Item> recipe = BOTTLE_RECIPES.get(i);
            if (recipe.bottle == item && recipe.ingredient.apply(itemStack2)) {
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
            if (recipe.bottle == potion && recipe.ingredient.apply(itemStack2)) {
                return true;
            }
        }

        return false;
    }

    @Nullable
    public static ItemStack applyIngredient(ItemStack itemStack, @Nullable ItemStack itemStack2) {
        if (itemStack2 != null) {
            Potion potion = PotionUtils.getPotion(itemStack2);
            Item item = itemStack2.getItem();
            int i = 0;

            for (int j = BOTTLE_RECIPES.size(); i < j; i++) {
                BrewingRecipes.Recipe<Item> recipe = BOTTLE_RECIPES.get(i);
                if (recipe.bottle == item && recipe.ingredient.apply(itemStack)) {
                    return PotionUtils.setPotion(new ItemStack(recipe.result), potion);
                }
            }

            i = 0;

            for (int l = POTION_RECIPES.size(); i < l; i++) {
                BrewingRecipes.Recipe<Potion> recipe2 = POTION_RECIPES.get(i);
                if (recipe2.bottle == potion && recipe2.ingredient.apply(itemStack)) {
                    return PotionUtils.setPotion(new ItemStack(item), recipe2.result);
                }
            }
        }

        return itemStack2;
    }

    public static void init() {
        Predicate<ItemStack> predicate = new BrewingRecipes.Ingredient(Items.NETHER_WART);
        Predicate<ItemStack> predicate2 = new BrewingRecipes.Ingredient(Items.GOLDEN_CARROT);
        Predicate<ItemStack> predicate3 = new BrewingRecipes.Ingredient(Items.REDSTONE);
        Predicate<ItemStack> predicate4 = new BrewingRecipes.Ingredient(Items.FERMENTED_SPIDER_EYE);
        Predicate<ItemStack> predicate5 = new BrewingRecipes.Ingredient(Items.RABBIT_FOOT);
        Predicate<ItemStack> predicate6 = new BrewingRecipes.Ingredient(Items.GLOWSTONE_DUST);
        Predicate<ItemStack> predicate7 = new BrewingRecipes.Ingredient(Items.MAGMA_CREAM);
        Predicate<ItemStack> predicate8 = new BrewingRecipes.Ingredient(Items.SUGAR);
        Predicate<ItemStack> predicate9 = new BrewingRecipes.Ingredient(Items.FISH, FishItem.Type.PUFFERFISH.getId());
        Predicate<ItemStack> predicate10 = new BrewingRecipes.Ingredient(Items.SPECKLED_MELON);
        Predicate<ItemStack> predicate11 = new BrewingRecipes.Ingredient(Items.SPIDER_EYE);
        Predicate<ItemStack> predicate12 = new BrewingRecipes.Ingredient(Items.GHAST_TEAR);
        Predicate<ItemStack> predicate13 = new BrewingRecipes.Ingredient(Items.BLAZE_POWDER);
        registerBottleItem(new BrewingRecipes.Ingredient(Items.POTION));
        registerBottleItem(new BrewingRecipes.Ingredient(Items.SPLASH_POTION));
        registerBottleItem(new BrewingRecipes.Ingredient(Items.LINGERING_POTION));
        registerBottleRecipe(Items.POTION, new BrewingRecipes.Ingredient(Items.GUNPOWDER), Items.SPLASH_POTION);
        registerBottleRecipe(Items.SPLASH_POTION, new BrewingRecipes.Ingredient(Items.DRAGON_BREATH), Items.LINGERING_POTION);
        registerPotionRecipe(Potions.WATER, predicate10, Potions.MUNDANE);
        registerPotionRecipe(Potions.WATER, predicate12, Potions.MUNDANE);
        registerPotionRecipe(Potions.WATER, predicate5, Potions.MUNDANE);
        registerPotionRecipe(Potions.WATER, predicate13, Potions.MUNDANE);
        registerPotionRecipe(Potions.WATER, predicate11, Potions.MUNDANE);
        registerPotionRecipe(Potions.WATER, predicate8, Potions.MUNDANE);
        registerPotionRecipe(Potions.WATER, predicate7, Potions.MUNDANE);
        registerPotionRecipe(Potions.WATER, predicate6, Potions.THICK);
        registerPotionRecipe(Potions.WATER, predicate3, Potions.MUNDANE);
        registerPotionRecipe(Potions.WATER, predicate, Potions.AWKWARD);
        registerPotionRecipe(Potions.AWKWARD, predicate2, Potions.NIGHT_VISION);
        registerPotionRecipe(Potions.NIGHT_VISION, predicate3, Potions.LONG_NIGHT_VISION);
        registerPotionRecipe(Potions.NIGHT_VISION, predicate4, Potions.INVISIBILITY);
        registerPotionRecipe(Potions.LONG_NIGHT_VISION, predicate4, Potions.LONG_INVISIBILITY);
        registerPotionRecipe(Potions.INVISIBILITY, predicate3, Potions.LONG_INVISIBILITY);
        registerPotionRecipe(Potions.AWKWARD, predicate7, Potions.FIRE_RESISTANCE);
        registerPotionRecipe(Potions.FIRE_RESISTANCE, predicate3, Potions.LONG_FIRE_RESISTANCE);
        registerPotionRecipe(Potions.AWKWARD, predicate5, Potions.LEAPING);
        registerPotionRecipe(Potions.LEAPING, predicate3, Potions.LONG_LEAPING);
        registerPotionRecipe(Potions.LEAPING, predicate6, Potions.STRONG_LEAPING);
        registerPotionRecipe(Potions.LEAPING, predicate4, Potions.SLOWNESS);
        registerPotionRecipe(Potions.LONG_LEAPING, predicate4, Potions.LONG_SLOWNESS);
        registerPotionRecipe(Potions.SLOWNESS, predicate3, Potions.LONG_SLOWNESS);
        registerPotionRecipe(Potions.SWIFTNESS, predicate4, Potions.SLOWNESS);
        registerPotionRecipe(Potions.LONG_SWIFTNESS, predicate4, Potions.LONG_SLOWNESS);
        registerPotionRecipe(Potions.AWKWARD, predicate8, Potions.SWIFTNESS);
        registerPotionRecipe(Potions.SWIFTNESS, predicate3, Potions.LONG_SWIFTNESS);
        registerPotionRecipe(Potions.SWIFTNESS, predicate6, Potions.STRONG_SWIFTNESS);
        registerPotionRecipe(Potions.AWKWARD, predicate9, Potions.WATER_BREATHING);
        registerPotionRecipe(Potions.WATER_BREATHING, predicate3, Potions.LONG_WATER_BREATHING);
        registerPotionRecipe(Potions.AWKWARD, predicate10, Potions.HEALING);
        registerPotionRecipe(Potions.HEALING, predicate6, Potions.STRONG_HEALING);
        registerPotionRecipe(Potions.HEALING, predicate4, Potions.HARMING);
        registerPotionRecipe(Potions.STRONG_HEALING, predicate4, Potions.STRONG_HARMING);
        registerPotionRecipe(Potions.HARMING, predicate6, Potions.STRONG_HARMING);
        registerPotionRecipe(Potions.POISON, predicate4, Potions.HARMING);
        registerPotionRecipe(Potions.LONG_POISON, predicate4, Potions.HARMING);
        registerPotionRecipe(Potions.STRONG_POISON, predicate4, Potions.STRONG_HARMING);
        registerPotionRecipe(Potions.AWKWARD, predicate11, Potions.POISON);
        registerPotionRecipe(Potions.POISON, predicate3, Potions.LONG_POISON);
        registerPotionRecipe(Potions.POISON, predicate6, Potions.STRONG_POISON);
        registerPotionRecipe(Potions.AWKWARD, predicate12, Potions.REGENERATION);
        registerPotionRecipe(Potions.REGENERATION, predicate3, Potions.LONG_REGENERATION);
        registerPotionRecipe(Potions.REGENERATION, predicate6, Potions.STRONG_REGENERATION);
        registerPotionRecipe(Potions.AWKWARD, predicate13, Potions.STRENGTH);
        registerPotionRecipe(Potions.STRENGTH, predicate3, Potions.LONG_STRENGTH);
        registerPotionRecipe(Potions.STRENGTH, predicate6, Potions.STRONG_STRENGTH);
        registerPotionRecipe(Potions.WATER, predicate4, Potions.WEAKNESS);
        registerPotionRecipe(Potions.WEAKNESS, predicate3, Potions.LONG_WEAKNESS);
    }

    private static void registerBottleRecipe(PotionItem potionItem, BrewingRecipes.Ingredient ingredient, PotionItem potionItem2) {
        BOTTLE_RECIPES.add(new BrewingRecipes.Recipe<>(potionItem, ingredient, potionItem2));
    }

    private static void registerBottleItem(BrewingRecipes.Ingredient ingredient) {
        BOTTLE_ITEMS.add(ingredient);
    }

    private static void registerPotionRecipe(Potion potion, Predicate<ItemStack> predicate, Potion potion2) {
        POTION_RECIPES.add(new BrewingRecipes.Recipe<>(potion, predicate, potion2));
    }

    static class Ingredient implements Predicate<ItemStack> {
        private final Item item;
        private final int metadata;

        public Ingredient(Item item) {
            this(item, -1);
        }

        public Ingredient(Item item, int i) {
            this.item = item;
            this.metadata = i;
        }

        public boolean apply(@Nullable ItemStack itemStack) {
            return itemStack != null && itemStack.getItem() == this.item && (this.metadata == -1 || this.metadata == itemStack.getMetadata());
        }
    }

    static class Recipe<T> {
        final T bottle;
        final Predicate<ItemStack> ingredient;
        final T result;

        public Recipe(T object, Predicate<ItemStack> predicate, T object2) {
            this.bottle = object;
            this.ingredient = predicate;
            this.result = object2;
        }
    }
}

