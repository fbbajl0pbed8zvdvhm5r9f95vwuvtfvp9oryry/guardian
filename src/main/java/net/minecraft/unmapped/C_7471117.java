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
import net.minecraft.item.Item;
import net.minecraft.item.ItemLike;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public class C_7471117 {
    private final Item f_6363533;
    private final Ingredient f_7025569;
    private final float f_1489043;
    private final int f_0644761;
    private final Advancement.Builder f_0527740 = Advancement.Builder.create();
    private String f_2285897;

    public C_7471117(Ingredient ingredient, ItemLike itemLike, float f, int i) {
        this.f_6363533 = itemLike.asItem();
        this.f_7025569 = ingredient;
        this.f_1489043 = f;
        this.f_0644761 = i;
    }

    public static C_7471117 m_1408945(Ingredient ingredient, ItemLike itemLike, float f, int i) {
        return new C_7471117(ingredient, itemLike, f, i);
    }

    public C_7471117 m_0553076(String string, CriterionTriggerInstance criterionTriggerInstance) {
        this.f_0527740.criterion(string, criterionTriggerInstance);
        return this;
    }

    public void m_7112320(Consumer<C_3539396> consumer, String string) {
        Identifier identifier = Registry.ITEM.getKey(this.f_6363533);
        if (new Identifier(string).equals(identifier)) {
            throw new IllegalStateException("Blasting Recipe " + string + " should remove its 'save' argument");
        }

        this.m_6669931(consumer, new Identifier(string));
    }

    public void m_6669931(Consumer<C_3539396> consumer, Identifier identifier) {
        this.m_2774674(identifier);
        this.f_0527740
            .parentId(new Identifier("recipes/root"))
            .criterion("has_the_recipe", new RecipeUnlockedTrigger.Instance(identifier))
            .rewards(AdvancementRewards.Builder.recipe(identifier))
            .strategy(RequirementsStrategy.OR);
        consumer.accept(
            new C_7471117.C_5316326(
                identifier,
                this.f_2285897 == null ? "" : this.f_2285897,
                this.f_7025569,
                this.f_6363533,
                this.f_1489043,
                this.f_0644761,
                this.f_0527740,
                new Identifier(identifier.getNamespace(), "recipes/" + this.f_6363533.getCreativeModeTab().getRecipeFolderName() + "/" + identifier.getPath())
            )
        );
    }

    private void m_2774674(Identifier identifier) {
        if (this.f_0527740.getCriteria().isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + identifier);
        }
    }

    public static class C_5316326 implements C_3539396 {
        private final Identifier f_4723622;
        private final String f_2028690;
        private final Ingredient f_9444576;
        private final Item f_0720632;
        private final float f_5467117;
        private final int f_7219252;
        private final Advancement.Builder f_7274204;
        private final Identifier f_3151069;

        public C_5316326(
            Identifier identifier, String string, Ingredient ingredient, Item item, float f, int i, Advancement.Builder builder, Identifier identifier2
        ) {
            this.f_4723622 = identifier;
            this.f_2028690 = string;
            this.f_9444576 = ingredient;
            this.f_0720632 = item;
            this.f_5467117 = f;
            this.f_7219252 = i;
            this.f_7274204 = builder;
            this.f_3151069 = identifier2;
        }

        @Override
        public JsonObject m_4348867() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("type", "blasting");
            if (!this.f_2028690.isEmpty()) {
                jsonObject.addProperty("group", this.f_2028690);
            }

            jsonObject.add("ingredient", this.f_9444576.toJson());
            jsonObject.addProperty("result", Registry.ITEM.getKey(this.f_0720632).toString());
            jsonObject.addProperty("experience", this.f_5467117);
            jsonObject.addProperty("cookingtime", this.f_7219252);
            return jsonObject;
        }

        @Override
        public Identifier m_9683583() {
            return this.f_4723622;
        }

        @Nullable
        @Override
        public JsonObject m_3561945() {
            return this.f_7274204.toJson();
        }

        @Nullable
        @Override
        public Identifier m_6423619() {
            return this.f_3151069;
        }
    }
}

