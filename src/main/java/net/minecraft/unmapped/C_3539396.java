package net.minecraft.unmapped;

import com.google.gson.JsonObject;
import javax.annotation.Nullable;
import net.minecraft.crafting.recipe.RecipeSerializers;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public interface C_3539396 {
    void m_4348867(JsonObject jsonObject);

    default JsonObject m_7923528() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("type", Registry.RECIPE_SERIALIZER.getKey(this.m_0270947()).toString());
        this.m_4348867(jsonObject);
        return jsonObject;
    }

    Identifier m_9683583();

    RecipeSerializers<?> m_0270947();

    @Nullable
    JsonObject m_3561945();

    @Nullable
    Identifier m_6423619();
}

