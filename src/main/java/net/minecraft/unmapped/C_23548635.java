package net.minecraft.unmapped;

import com.google.gson.JsonObject;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementRewards;
import net.minecraft.advancement.RequirementsStrategy;
import net.minecraft.advancement.criterion.CriterionTriggerInstance;
import net.minecraft.advancement.criterion.RecipeUnlockedTrigger;
import net.minecraft.crafting.recipe.Ingredient;
import net.minecraft.crafting.recipe.RecipeSerializers;
import net.minecraft.crafting.recipe.SmeltingRecipe;
import net.minecraft.item.Item;
import net.minecraft.item.ItemLike;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public class C_23548635 {
    private final Item f_53447861;
    private final Ingredient f_79180509;
    private final float f_22360440;
    private final int f_14109611;
    private final Advancement.Builder f_05205115 = Advancement.Builder.create();
    private String f_43483338;
    private final C_66998788<?> f_64976413;

    private C_23548635(ItemLike itemLike, Ingredient ingredient, float f, int i, C_66998788<?> c_66998788) {
        this.f_53447861 = itemLike.asItem();
        this.f_79180509 = ingredient;
        this.f_22360440 = f;
        this.f_14109611 = i;
        this.f_64976413 = c_66998788;
    }

    public static C_23548635 m_73289977(Ingredient ingredient, ItemLike itemLike, float f, int i, C_66998788<?> c_66998788) {
        return new C_23548635(itemLike, ingredient, f, i, c_66998788);
    }

    public static C_23548635 m_99865122(Ingredient ingredient, ItemLike itemLike, float f, int i) {
        return m_73289977(ingredient, itemLike, f, i, RecipeSerializers.BLASTING);
    }

    public static C_23548635 m_54784044(Ingredient ingredient, ItemLike itemLike, float f, int i) {
        return m_73289977(ingredient, itemLike, f, i, RecipeSerializers.SMELTING);
    }

    public C_23548635 m_39716207(String string, CriterionTriggerInstance criterionTriggerInstance) {
        this.f_05205115.criterion(string, criterionTriggerInstance);
        return this;
    }

    public void m_10647447(Consumer<C_23159014> consumer) {
        this.m_57209491(consumer, Registry.ITEM.getKey(this.f_53447861));
    }

    public void m_46466647(Consumer<C_23159014> consumer, String string) {
        Identifier identifier = Registry.ITEM.getKey(this.f_53447861);
        Identifier identifier2 = new Identifier(string);
        if (identifier2.equals(identifier)) {
            throw new IllegalStateException("Recipe " + identifier2 + " should remove its 'save' argument");
        }

        this.m_57209491(consumer, identifier2);
    }

    public void m_57209491(Consumer<C_23159014> consumer, Identifier identifier) {
        this.m_19165492(identifier);
        this.f_05205115
            .parentId(new Identifier("recipes/root"))
            .criterion("has_the_recipe", new RecipeUnlockedTrigger.Instance(identifier))
            .rewards(AdvancementRewards.Builder.recipe(identifier))
            .strategy(RequirementsStrategy.OR);
        consumer.accept(
            new C_23548635.C_94055973(
                identifier,
                this.f_43483338 == null ? "" : this.f_43483338,
                this.f_79180509,
                this.f_53447861,
                this.f_22360440,
                this.f_14109611,
                this.f_05205115,
                new Identifier(identifier.getNamespace(), "recipes/" + this.f_53447861.getCreativeModeTab().getRecipeFolderName() + "/" + identifier.getPath()),
                (RecipeSerializers<? extends SmeltingRecipe>)this.f_64976413
            )
        );
    }

    private void m_19165492(Identifier identifier) {
        if (this.f_05205115.getCriteria().isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + identifier);
        }
    }

    public static class C_94055973 implements C_23159014 {
        private final Identifier f_54673286;
        private final String f_93619731;
        private final Ingredient f_16592806;
        private final Item f_50761613;
        private final float f_59036668;
        private final int f_71143053;
        private final Advancement.Builder f_17473083;
        private final Identifier f_15505372;
        private final RecipeSerializers<? extends SmeltingRecipe> f_22074944;

        public C_94055973(
            Identifier identifier,
            String string,
            Ingredient ingredient,
            Item item,
            float f,
            int i,
            Advancement.Builder builder,
            Identifier identifier2,
            RecipeSerializers<? extends SmeltingRecipe> recipeSerializers
        ) {
            this.f_54673286 = identifier;
            this.f_93619731 = string;
            this.f_16592806 = ingredient;
            this.f_50761613 = item;
            this.f_59036668 = f;
            this.f_71143053 = i;
            this.f_17473083 = builder;
            this.f_15505372 = identifier2;
            this.f_22074944 = recipeSerializers;
        }

        @Override
        public void m_13901626(JsonObject jsonObject) {
            if (!this.f_93619731.isEmpty()) {
                jsonObject.addProperty("group", this.f_93619731);
            }

            jsonObject.add("ingredient", this.f_16592806.toJson());
            jsonObject.addProperty("result", Registry.ITEM.getKey(this.f_50761613).toString());
            jsonObject.addProperty("experience", this.f_59036668);
            jsonObject.addProperty("cookingtime", this.f_71143053);
        }

        @Override
        public RecipeSerializers<?> m_03606002() {
            return this.f_22074944;
        }

        @Override
        public Identifier m_80989661() {
            return this.f_54673286;
        }

        @Nullable
        @Override
        public JsonObject m_38911806() {
            return this.f_17473083.toJson();
        }

        @Nullable
        @Override
        public Identifier m_66233363() {
            return this.f_15505372;
        }
    }
}

