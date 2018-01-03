package net.minecraft.unmapped;

import com.google.gson.JsonObject;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.crafting.recipe.RecipeSerializers;
import net.minecraft.resource.Identifier;

public class C_5668481 {
    private final RecipeSerializers.SimpleSerializer<?> f_3679764;

    public C_5668481(RecipeSerializers.SimpleSerializer<?> simpleSerializer) {
        this.f_3679764 = simpleSerializer;
    }

    public static C_5668481 m_6582269(RecipeSerializers.SimpleSerializer<?> simpleSerializer) {
        return new C_5668481(simpleSerializer);
    }

    public void m_3522366(Consumer<C_3539396> consumer, final String string) {
        consumer.accept(new C_3539396() {
            @Override
            public JsonObject m_4348867() {
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("type", C_5668481.this.f_3679764.getName());
                return jsonObject;
            }

            @Override
            public Identifier m_9683583() {
                return new Identifier(string);
            }

            @Nullable
            @Override
            public JsonObject m_3561945() {
                return null;
            }

            @Nullable
            @Override
            public Identifier m_6423619() {
                return new Identifier("");
            }
        });
    }
}

