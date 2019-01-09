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

public class C_0267184 {
    private final Item f_9307555;
    private final Ingredient f_3894905;
    private final float f_6404736;
    private final int f_9871737;
    private final Advancement.Builder f_6502507 = Advancement.Builder.create();
    private String f_9890682;

    public C_0267184(Ingredient ingredient, ItemLike itemLike, float f, int i) {
        this.f_9307555 = itemLike.asItem();
        this.f_3894905 = ingredient;
        this.f_6404736 = f;
        this.f_9871737 = i;
    }

    public static C_0267184 m_0794872(Ingredient ingredient, ItemLike itemLike, float f, int i) {
        return new C_0267184(ingredient, itemLike, f, i);
    }

    public C_0267184 m_2064491(String string, CriterionTriggerInstance criterionTriggerInstance) {
        this.f_6502507.criterion(string, criterionTriggerInstance);
        return this;
    }

    public void m_3614450(Consumer<C_3539396> consumer, String string, String string2) {
        Identifier identifier = Registry.ITEM.getKey(this.f_9307555);
        Identifier identifier2 = new Identifier(string + string2);
        if (identifier2.equals(identifier)) {
            throw new IllegalStateException("Recipe " + identifier2 + " should remove its 'save' argument");
        }

        this.m_7723529(identifier2);
        this.f_6502507
            .parentId(new Identifier("recipes/root"))
            .criterion("has_the_recipe", new RecipeUnlockedTrigger.Instance(identifier2))
            .rewards(AdvancementRewards.Builder.recipe(identifier2))
            .strategy(RequirementsStrategy.OR);
        consumer.accept(
            new C_0267184.C_4100843(
                identifier2,
                this.f_9890682 == null ? "" : this.f_9890682,
                this.f_3894905,
                this.f_9307555,
                this.f_6404736,
                this.f_9871737,
                this.f_6502507,
                new Identifier(identifier2.getNamespace(), "recipes/" + this.f_9307555.getCreativeModeTab().getRecipeFolderName() + "/" + identifier2.getPath()),
                string2
            )
        );
    }

    private void m_7723529(Identifier identifier) {
        if (this.f_6502507.getCriteria().isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + identifier);
        }
    }

    public static class C_4100843 implements C_3539396 {
        private final Identifier f_2998052;
        private final String f_0346690;
        private final Ingredient f_3084079;
        private final Item f_6601926;
        private final float f_0942011;
        private final int f_5433847;
        private final Advancement.Builder f_4738059;
        private final Identifier f_6467919;
        private final String f_4705250;

        public C_4100843(
            Identifier identifier,
            String string,
            Ingredient ingredient,
            Item item,
            float f,
            int i,
            Advancement.Builder builder,
            Identifier identifier2,
            String string2
        ) {
            this.f_2998052 = identifier;
            this.f_0346690 = string;
            this.f_3084079 = ingredient;
            this.f_6601926 = item;
            this.f_0942011 = f;
            this.f_5433847 = i;
            this.f_4738059 = builder;
            this.f_6467919 = identifier2;
            this.f_4705250 = string2;
        }

        @Override
        public JsonObject m_4348867() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("type", this.f_4705250);
            if (!this.f_0346690.isEmpty()) {
                jsonObject.addProperty("group", this.f_0346690);
            }

            jsonObject.add("ingredient", this.f_3084079.toJson());
            jsonObject.addProperty("result", Registry.ITEM.getKey(this.f_6601926).toString());
            jsonObject.addProperty("experience", this.f_0942011);
            jsonObject.addProperty("cookingtime", this.f_5433847);
            return jsonObject;
        }

        @Override
        public Identifier m_9683583() {
            return this.f_2998052;
        }

        @Nullable
        @Override
        public JsonObject m_3561945() {
            return this.f_4738059.toJson();
        }

        @Nullable
        @Override
        public Identifier m_6423619() {
            return this.f_6467919;
        }
    }
}

