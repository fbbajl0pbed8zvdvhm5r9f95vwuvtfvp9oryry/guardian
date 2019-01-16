package net.minecraft.unmapped;

import com.google.gson.JsonObject;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.crafting.recipe.RecipeSerializers;
import net.minecraft.resource.Identifier;

public class C_24015032 {
    private final C_72018056<?> f_38978988;

    public C_24015032(C_72018056<?> c_72018056) {
        this.f_38978988 = c_72018056;
    }

    public static C_24015032 m_58159006(C_72018056<?> c_72018056) {
        return new C_24015032(c_72018056);
    }

    public void m_49424474(Consumer<C_23159014> consumer, final String string) {
        consumer.accept(new C_23159014() {
            @Override
            public void m_13901626(JsonObject jsonObject) {
            }

            @Override
            public RecipeSerializers<?> m_03606002() {
                return C_24015032.this.f_38978988;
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

            @Override
            public Identifier m_66233363() {
                return new Identifier("");
            }
        });
    }
}

