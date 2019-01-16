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

public class C_3861755 {
    private final Item f_5555751;
    private final Ingredient f_1491317;
    private final float f_5653861;
    private final int f_4348471;
    private final Advancement.Builder f_7479388 = Advancement.Builder.create();
    private String f_1728502;
    private final C_8892821<?> f_1967509;

    private C_3861755(ItemLike itemLike, Ingredient ingredient, float f, int i, C_8892821<?> c_8892821) {
        this.f_5555751 = itemLike.asItem();
        this.f_1491317 = ingredient;
        this.f_5653861 = f;
        this.f_4348471 = i;
        this.f_1967509 = c_8892821;
    }

    public static C_3861755 m_3738294(Ingredient ingredient, ItemLike itemLike, float f, int i, C_8892821<?> c_8892821) {
        return new C_3861755(itemLike, ingredient, f, i, c_8892821);
    }

    public static C_3861755 m_5421162(Ingredient ingredient, ItemLike itemLike, float f, int i) {
        return m_3738294(ingredient, itemLike, f, i, RecipeSerializers.BLASTING);
    }

    public static C_3861755 m_1478582(Ingredient ingredient, ItemLike itemLike, float f, int i) {
        return m_3738294(ingredient, itemLike, f, i, RecipeSerializers.SMELTING);
    }

    public C_3861755 m_7390005(String string, CriterionTriggerInstance criterionTriggerInstance) {
        this.f_7479388.criterion(string, criterionTriggerInstance);
        return this;
    }

    public void m_6989539(Consumer<C_3539396> consumer) {
        this.m_5289271(consumer, Registry.ITEM.getKey(this.f_5555751));
    }

    public void m_2155823(Consumer<C_3539396> consumer, String string) {
        Identifier identifier = Registry.ITEM.getKey(this.f_5555751);
        Identifier identifier2 = new Identifier(string);
        if (identifier2.equals(identifier)) {
            throw new IllegalStateException("Recipe " + identifier2 + " should remove its 'save' argument");
        }

        this.m_5289271(consumer, identifier2);
    }

    public void m_5289271(Consumer<C_3539396> consumer, Identifier identifier) {
        this.m_1906231(identifier);
        this.f_7479388
            .parentId(new Identifier("recipes/root"))
            .criterion("has_the_recipe", new RecipeUnlockedTrigger.Instance(identifier))
            .rewards(AdvancementRewards.Builder.recipe(identifier))
            .strategy(RequirementsStrategy.OR);
        consumer.accept(
            new C_3861755.C_3266274(
                identifier,
                this.f_1728502 == null ? "" : this.f_1728502,
                this.f_1491317,
                this.f_5555751,
                this.f_5653861,
                this.f_4348471,
                this.f_7479388,
                new Identifier(identifier.getNamespace(), "recipes/" + this.f_5555751.getCreativeModeTab().getRecipeFolderName() + "/" + identifier.getPath()),
                (RecipeSerializers<? extends SmeltingRecipe>)this.f_1967509
            )
        );
    }

    private void m_1906231(Identifier identifier) {
        if (this.f_7479388.getCriteria().isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + identifier);
        }
    }

    public static class C_3266274 implements C_3539396 {
        private final Identifier f_1867515;
        private final String f_7594854;
        private final Ingredient f_0970018;
        private final Item f_0775445;
        private final float f_0033838;
        private final int f_3568476;
        private final Advancement.Builder f_3173874;
        private final Identifier f_3268281;
        private final RecipeSerializers<? extends SmeltingRecipe> f_1336247;

        public C_3266274(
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
            this.f_1867515 = identifier;
            this.f_7594854 = string;
            this.f_0970018 = ingredient;
            this.f_0775445 = item;
            this.f_0033838 = f;
            this.f_3568476 = i;
            this.f_3173874 = builder;
            this.f_3268281 = identifier2;
            this.f_1336247 = recipeSerializers;
        }

        @Override
        public void m_4348867(JsonObject jsonObject) {
            if (!this.f_7594854.isEmpty()) {
                jsonObject.addProperty("group", this.f_7594854);
            }

            jsonObject.add("ingredient", this.f_0970018.toJson());
            jsonObject.addProperty("result", Registry.ITEM.getKey(this.f_0775445).toString());
            jsonObject.addProperty("experience", this.f_0033838);
            jsonObject.addProperty("cookingtime", this.f_3568476);
        }

        @Override
        public RecipeSerializers<?> m_0270947() {
            return this.f_1336247;
        }

        @Override
        public Identifier m_9683583() {
            return this.f_1867515;
        }

        @Nullable
        @Override
        public JsonObject m_3561945() {
            return this.f_3173874.toJson();
        }

        @Nullable
        @Override
        public Identifier m_6423619() {
            return this.f_3268281;
        }
    }
}

