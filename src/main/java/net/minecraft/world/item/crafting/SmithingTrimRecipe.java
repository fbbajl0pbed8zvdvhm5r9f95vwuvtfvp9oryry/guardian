package net.minecraft.world.item.crafting;

import com.google.gson.JsonObject;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.item.armortrim.TrimMaterial;
import net.minecraft.world.item.armortrim.TrimMaterials;
import net.minecraft.world.item.armortrim.TrimPattern;
import net.minecraft.world.item.armortrim.TrimPatterns;
import net.minecraft.world.level.Level;

public class SmithingTrimRecipe implements SmithingRecipe {
    private final ResourceLocation id;
    final Ingredient template;
    final Ingredient base;
    final Ingredient addition;

    public SmithingTrimRecipe(ResourceLocation resourceLocation, Ingredient ingredient, Ingredient ingredient2, Ingredient ingredient3) {
        this.id = resourceLocation;
        this.template = ingredient;
        this.base = ingredient2;
        this.addition = ingredient3;
    }

    public boolean matches(Container container, Level level) {
        return this.template.test(container.getItem(0)) && this.base.test(container.getItem(1)) && this.addition.test(container.getItem(2));
    }

    public ItemStack assemble(Container container, RegistryAccess registryAccess) {
        ItemStack itemStack = container.getItem(1);
        if (this.base.test(itemStack)) {
            Optional<Holder.Reference<TrimMaterial>> optional = TrimMaterials.getFromIngredient(registryAccess, container.getItem(2));
            Optional<Holder.Reference<TrimPattern>> optional2 = TrimPatterns.getFromTemplate(registryAccess, container.getItem(0));
            if (optional.isPresent() && optional2.isPresent()) {
                Optional<ArmorTrim> optional3 = ArmorTrim.getTrim(registryAccess, itemStack);
                if (optional3.isPresent() && ((ArmorTrim)optional3.get()).hasPatternAndMaterial((Holder)optional2.get(), (Holder)optional.get())) {
                    return ItemStack.EMPTY;
                }

                if (this.isArmorMaterialIncompatible(itemStack, (TrimMaterial)((Holder.Reference)optional.get()).value())) {
                    return ItemStack.EMPTY;
                }

                ItemStack itemStack2 = itemStack.copy();
                itemStack2.setCount(1);
                ArmorTrim armorTrim = new ArmorTrim((Holder)optional.get(), (Holder)optional2.get());
                if (ArmorTrim.setTrim(registryAccess, itemStack2, armorTrim)) {
                    return itemStack2;
                }
            }
        }

        return ItemStack.EMPTY;
    }

    public ItemStack getResultItem(RegistryAccess registryAccess) {
        ItemStack itemStack = new ItemStack(Items.IRON_CHESTPLATE);
        Optional<Holder.Reference<TrimPattern>> optional = registryAccess.registryOrThrow(Registries.TRIM_PATTERN).holders().findFirst();
        if (optional.isPresent()) {
            Optional<Holder.Reference<TrimMaterial>> optional2 = registryAccess.registryOrThrow(Registries.TRIM_MATERIAL).getHolder(TrimMaterials.REDSTONE);
            if (optional2.isPresent()) {
                ArmorTrim armorTrim = new ArmorTrim((Holder)optional2.get(), (Holder)optional.get());
                ArmorTrim.setTrim(registryAccess, itemStack, armorTrim);
            }
        }

        return itemStack;
    }

    private boolean isArmorMaterialIncompatible(ItemStack itemStack, TrimMaterial trimMaterial) {
        Item var4 = itemStack.getItem();
        boolean var10000;
        if (var4 instanceof ArmorItem armorItem) {
            if (armorItem.getMaterial() == trimMaterial.incompatibleArmorMaterial().orElse((Object)null)) {
                var10000 = true;
                return var10000;
            }
        }

        var10000 = false;
        return var10000;
    }

    public boolean isTemplateIngredient(ItemStack itemStack) {
        return this.template.test(itemStack);
    }

    public boolean isBaseIngredient(ItemStack itemStack) {
        return this.base.test(itemStack);
    }

    public boolean isAdditionIngredient(ItemStack itemStack) {
        return this.addition.test(itemStack);
    }

    public ResourceLocation getId() {
        return this.id;
    }

    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializer.SMITHING_TRIM;
    }

    public boolean isIncomplete() {
        return Stream.of(this.template, this.base, this.addition).anyMatch(Ingredient::isEmpty);
    }

    public static class Serializer implements RecipeSerializer<SmithingTrimRecipe> {
        public SmithingTrimRecipe fromJson(ResourceLocation resourceLocation, JsonObject jsonObject) {
            Ingredient ingredient = Ingredient.fromJson(GsonHelper.getAsJsonObject(jsonObject, "template"));
            Ingredient ingredient2 = Ingredient.fromJson(GsonHelper.getAsJsonObject(jsonObject, "base"));
            Ingredient ingredient3 = Ingredient.fromJson(GsonHelper.getAsJsonObject(jsonObject, "addition"));
            return new SmithingTrimRecipe(resourceLocation, ingredient, ingredient2, ingredient3);
        }

        public SmithingTrimRecipe fromNetwork(ResourceLocation resourceLocation, FriendlyByteBuf friendlyByteBuf) {
            Ingredient ingredient = Ingredient.fromNetwork(friendlyByteBuf);
            Ingredient ingredient2 = Ingredient.fromNetwork(friendlyByteBuf);
            Ingredient ingredient3 = Ingredient.fromNetwork(friendlyByteBuf);
            return new SmithingTrimRecipe(resourceLocation, ingredient, ingredient2, ingredient3);
        }

        public void toNetwork(FriendlyByteBuf friendlyByteBuf, SmithingTrimRecipe smithingTrimRecipe) {
            smithingTrimRecipe.template.toNetwork(friendlyByteBuf);
            smithingTrimRecipe.base.toNetwork(friendlyByteBuf);
            smithingTrimRecipe.addition.toNetwork(friendlyByteBuf);
        }
    }
}

