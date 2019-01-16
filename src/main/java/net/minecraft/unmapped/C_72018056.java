package net.minecraft.unmapped;

import com.google.gson.JsonObject;
import java.util.function.Function;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.RecipeSerializers;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.Identifier;

public class C_72018056<T extends Recipe<?>> implements RecipeSerializers<T> {
    private final Function<Identifier, T> f_92259486;

    public C_72018056(Function<Identifier, T> function) {
        this.f_92259486 = function;
    }

    @Override
    public T m_25437233(Identifier identifier, JsonObject jsonObject) {
        return this.f_92259486.apply(identifier);
    }

    @Override
    public T m_94750532(Identifier identifier, PacketByteBuf packetByteBuf) {
        return this.f_92259486.apply(identifier);
    }

    @Override
    public void m_59995652(PacketByteBuf packetByteBuf, T recipe) {
    }
}

