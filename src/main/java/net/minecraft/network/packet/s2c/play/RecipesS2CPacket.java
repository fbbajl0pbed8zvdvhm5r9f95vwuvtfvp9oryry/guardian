package net.minecraft.network.packet.s2c.play;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.Collection;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.RecipeSerializers;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public class RecipesS2CPacket implements Packet<ClientPlayPacketHandler> {
    private List<Recipe<?>> recipes;

    public RecipesS2CPacket() {
    }

    public RecipesS2CPacket(Collection<Recipe<?>> collection) {
        this.recipes = Lists.newArrayList(collection);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleRecipes(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.recipes = Lists.newArrayList();
        int i = packetByteBuf.readVarInt();

        for (int j = 0; j < i; j++) {
            this.recipes.add(m_99963744(packetByteBuf));
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.recipes.size());

        for (Recipe<?> recipe : this.recipes) {
            m_83203524(recipe, packetByteBuf);
        }
    }

    @Environment(EnvType.CLIENT)
    public List<Recipe<?>> getRecipes() {
        return this.recipes;
    }

    public static Recipe<?> m_99963744(PacketByteBuf packetByteBuf) {
        Identifier identifier = packetByteBuf.readIdentifier();
        Identifier identifier2 = packetByteBuf.readIdentifier();
        RecipeSerializers<?> recipeSerializers = Registry.RECIPE_SERIALIZER.getOrDefault(identifier);
        if (recipeSerializers == null) {
            throw new IllegalArgumentException("Unknown recipe serializer " + identifier);
        } else {
            return recipeSerializers.m_94750532(identifier2, packetByteBuf);
        }
    }

    public static <T extends Recipe<?>> void m_83203524(T recipe, PacketByteBuf packetByteBuf) {
        packetByteBuf.writeIdentifier(Registry.RECIPE_SERIALIZER.getKey(recipe.getSerializer()));
        packetByteBuf.writeIdentifier(recipe.getId());
        ((RecipeSerializers<T>)recipe.getSerializer()).m_59995652(packetByteBuf, recipe);
    }
}

