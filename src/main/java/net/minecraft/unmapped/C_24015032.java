package net.minecraft.unmapped;

import com.google.gson.JsonObject;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.crafting.recipe.RecipeSerializers;
import net.minecraft.resource.Identifier;

public class C_24015032 {
    private final RecipeSerializers.SimpleSerializer<?> f_38978988;

    public C_24015032(RecipeSerializers.SimpleSerializer<?> simpleSerializer) {
        this.f_38978988 = simpleSerializer;
    }

    public static C_24015032 m_58159006(RecipeSerializers.SimpleSerializer<?> simpleSerializer) {
        return new C_24015032(simpleSerializer);
    }

    public void m_49424474(Consumer<C_23159014> consumer, final String string) {
        consumer.accept(new C_23159014() {
            @Override
            public JsonObject m_13901626() {
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("type", C_24015032.this.f_38978988.getName());
                return jsonObject;
            }

            @Override
            public Identifier m_80989661() {
                return new Identifier(string);
            }

            @Nullable
            @Override
            public JsonObject m_38911806() {
                return null;
            }

            @Nullable
            @Override
            public Identifier m_66233363() {
                return new Identifier("");
            }
        });
    }
}

