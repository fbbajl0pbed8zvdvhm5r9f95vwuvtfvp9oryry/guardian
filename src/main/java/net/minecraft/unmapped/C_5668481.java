package net.minecraft.unmapped;

import com.google.gson.JsonObject;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.crafting.recipe.RecipeSerializers;
import net.minecraft.resource.Identifier;

public class C_5668481 {
    private final C_6013448<?> f_3679764;

    public C_5668481(C_6013448<?> c_6013448) {
        this.f_3679764 = c_6013448;
    }

    public static C_5668481 m_6582269(C_6013448<?> c_6013448) {
        return new C_5668481(c_6013448);
    }

    public void m_3522366(Consumer<C_3539396> consumer, final String string) {
        consumer.accept(new C_3539396() {
            @Override
            public void m_4348867(JsonObject jsonObject) {
            }

            @Override
            public RecipeSerializers<?> m_0270947() {
                return C_5668481.this.f_3679764;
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

            @Override
            public Identifier m_6423619() {
                return new Identifier("");
            }
        });
    }
}

