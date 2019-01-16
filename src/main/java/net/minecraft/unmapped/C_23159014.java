package net.minecraft.unmapped;

import com.google.gson.JsonObject;
import javax.annotation.Nullable;
import net.minecraft.crafting.recipe.RecipeSerializers;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public interface C_23159014 {
    void m_13901626(JsonObject jsonObject);

    default JsonObject m_77277228() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("type", Registry.RECIPE_SERIALIZER.getKey(this.m_03606002()).toString());
        this.m_13901626(jsonObject);
        return jsonObject;
    }

    Identifier m_80989661();

    RecipeSerializers<?> m_03606002();

    @Nullable
    JsonObject m_38911806();

    @Nullable
    Identifier m_66233363();
}

