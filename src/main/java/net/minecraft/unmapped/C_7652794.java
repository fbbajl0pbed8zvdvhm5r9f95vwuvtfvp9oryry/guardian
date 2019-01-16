package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.List;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementRewards;
import net.minecraft.advancement.RequirementsStrategy;
import net.minecraft.advancement.criterion.CriterionTriggerInstance;
import net.minecraft.advancement.criterion.RecipeUnlockedTrigger;
import net.minecraft.crafting.recipe.Ingredient;
import net.minecraft.crafting.recipe.RecipeSerializers;
import net.minecraft.item.Item;
import net.minecraft.item.ItemLike;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.Tag;
import net.minecraft.util.registry.Registry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_7652794 {
    private static final Logger f_0557098 = LogManager.getLogger();
    private final Item f_5429333;
    private final int f_0341362;
    private final List<Ingredient> f_9952876 = Lists.newArrayList();
    private final Advancement.Builder f_8071973 = Advancement.Builder.create();
    private String f_4033865;

    public C_7652794(ItemLike itemLike, int i) {
        this.f_5429333 = itemLike.asItem();
        this.f_0341362 = i;
    }

    public static C_7652794 m_2172643(ItemLike itemLike) {
        return new C_7652794(itemLike, 1);
    }

    public static C_7652794 m_3561562(ItemLike itemLike, int i) {
        return new C_7652794(itemLike, i);
    }

    public C_7652794 m_9262276(Tag<Item> tag) {
        return this.m_3102491(Ingredient.of(tag));
    }

    public C_7652794 m_6921980(ItemLike itemLike) {
        return this.m_4990792(itemLike, 1);
    }

    public C_7652794 m_4990792(ItemLike itemLike, int i) {
        for (int j = 0; j < i; j++) {
            this.m_3102491(Ingredient.of(itemLike));
        }

        return this;
    }

    public C_7652794 m_3102491(Ingredient ingredient) {
        return this.m_2890499(ingredient, 1);
    }

    public C_7652794 m_2890499(Ingredient ingredient, int i) {
        for (int j = 0; j < i; j++) {
            this.f_9952876.add(ingredient);
        }

        return this;
    }

    public C_7652794 m_6387205(String string, CriterionTriggerInstance criterionTriggerInstance) {
        this.f_8071973.criterion(string, criterionTriggerInstance);
        return this;
    }

    public C_7652794 m_9804888(String string) {
        this.f_4033865 = string;
        return this;
    }

    public void m_8609558(Consumer<C_3539396> consumer) {
        this.m_4445825(consumer, Registry.ITEM.getKey(this.f_5429333));
    }

    public void m_7023631(Consumer<C_3539396> consumer, String string) {
        Identifier identifier = Registry.ITEM.getKey(this.f_5429333);
        if (new Identifier(string).equals(identifier)) {
            throw new IllegalStateException("Shapeless Recipe " + string + " should remove its 'save' argument");
        }

        this.m_4445825(consumer, new Identifier(string));
    }

    public void m_4445825(Consumer<C_3539396> consumer, Identifier identifier) {
        this.m_3405375(identifier);
        this.f_8071973
            .parentId(new Identifier("recipes/root"))
            .criterion("has_the_recipe", new RecipeUnlockedTrigger.Instance(identifier))
            .rewards(AdvancementRewards.Builder.recipe(identifier))
            .strategy(RequirementsStrategy.OR);
        consumer.accept(
            new C_7652794.C_9300179(
                identifier,
                this.f_5429333,
                this.f_0341362,
                this.f_4033865 == null ? "" : this.f_4033865,
                this.f_9952876,
                this.f_8071973,
                new Identifier(identifier.getNamespace(), "recipes/" + this.f_5429333.getCreativeModeTab().getRecipeFolderName() + "/" + identifier.getPath())
            )
        );
    }

    private void m_3405375(Identifier identifier) {
        if (this.f_8071973.getCriteria().isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + identifier);
        }
    }

    public static class C_9300179 implements C_3539396 {
        private final Identifier f_7549230;
        private final Item f_0577512;
        private final int f_2137022;
        private final String f_8697578;
        private final List<Ingredient> f_5367626;
        private final Advancement.Builder f_7323401;
        private final Identifier f_4224289;

        public C_9300179(Identifier identifier, Item item, int i, String string, List<Ingredient> list, Advancement.Builder builder, Identifier identifier2) {
            this.f_7549230 = identifier;
            this.f_0577512 = item;
            this.f_2137022 = i;
            this.f_8697578 = string;
            this.f_5367626 = list;
            this.f_7323401 = builder;
            this.f_4224289 = identifier2;
        }

        @Override
        public void m_4348867(JsonObject jsonObject) {
            if (!this.f_8697578.isEmpty()) {
                jsonObject.addProperty("group", this.f_8697578);
            }

            JsonArray jsonArray = new JsonArray();

            for (Ingredient ingredient : this.f_5367626) {
                jsonArray.add(ingredient.toJson());
            }

            jsonObject.add("ingredients", jsonArray);
            JsonObject jsonObject2 = new JsonObject();
            jsonObject2.addProperty("item", Registry.ITEM.getKey(this.f_0577512).toString());
            if (this.f_2137022 > 1) {
                jsonObject2.addProperty("count", this.f_2137022);
            }

            jsonObject.add("result", jsonObject2);
        }

        @Override
        public RecipeSerializers<?> m_0270947() {
            return RecipeSerializers.SHAPELESS_RECIPE;
        }

        @Override
        public Identifier m_9683583() {
            return this.f_7549230;
        }

        @Nullable
        @Override
        public JsonObject m_3561945() {
            return this.f_7323401.toJson();
        }

        @Nullable
        @Override
        public Identifier m_6423619() {
            return this.f_4224289;
        }
    }
}

