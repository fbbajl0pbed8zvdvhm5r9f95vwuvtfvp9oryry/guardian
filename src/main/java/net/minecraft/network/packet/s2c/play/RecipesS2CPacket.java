package net.minecraft.network.packet.s2c.play;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.RecipeSerializers;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class RecipesS2CPacket implements Packet<ClientPlayPacketHandler> {
    private List<Recipe> recipes;

    public RecipesS2CPacket() {
    }

    public RecipesS2CPacket(Collection<Recipe> collection) {
        this.recipes = new ArrayList<>(collection);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleRecipes(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.recipes = Lists.newArrayList();
        int i = packetByteBuf.readVarInt();

        for (int j = 0; j < i; j++) {
            this.recipes.add(RecipeSerializers.deserialize(packetByteBuf));
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.recipes.size());

        for (Recipe recipe : this.recipes) {
            RecipeSerializers.serialize(recipe, packetByteBuf);
        }
    }

    @Environment(EnvType.CLIENT)
    public List<Recipe> getRecipes() {
        return this.recipes;
    }
}

