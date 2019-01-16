package net.minecraft.unmapped;

import com.google.gson.JsonObject;
import java.util.function.Function;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.RecipeSerializers;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.Identifier;

public class C_6013448<T extends Recipe<?>> implements RecipeSerializers<T> {
    private final Function<Identifier, T> f_8507459;

    public C_6013448(Function<Identifier, T> function) {
        this.f_8507459 = function;
    }

    @Override
    public T m_8812232(Identifier identifier, JsonObject jsonObject) {
        return this.f_8507459.apply(identifier);
    }

    @Override
    public T m_6124812(Identifier identifier, PacketByteBuf packetByteBuf) {
        return this.f_8507459.apply(identifier);
    }

    @Override
    public void m_5623471(PacketByteBuf packetByteBuf, T recipe) {
    }
}

