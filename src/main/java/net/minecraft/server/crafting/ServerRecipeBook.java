package net.minecraft.server.crafting;

import com.google.common.collect.Lists;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.crafting.RecipeBook;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.network.packet.s2c.play.RecipeS2CPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerRecipeBook extends RecipeBook {
    private static final Logger LOGGER = LogManager.getLogger();

    public int addRecipes(Collection<Recipe> collection, ServerPlayerEntity serverPlayerEntity) {
        List<Recipe> list = Lists.newArrayList();
        int i = 0;

        for (Recipe recipe : collection) {
            if (!this.recipes.get(getRecipeId(recipe)) && !recipe.isSpecial()) {
                this.add(recipe);
                this.addHighlight(recipe);
                list.add(recipe);
                CriterionTriggers.RECIPE_UNLOCKED.run(serverPlayerEntity, recipe);
                i++;
            }
        }

        this.sendRecipes(RecipeS2CPacket.State.ADD, serverPlayerEntity, list);
        return i;
    }

    public int removeRecipes(Collection<Recipe> collection, ServerPlayerEntity serverPlayerEntity) {
        List<Recipe> list = Lists.newArrayList();
        int i = 0;

        for (Recipe recipe : collection) {
            if (this.recipes.get(getRecipeId(recipe))) {
                this.remove(recipe);
                list.add(recipe);
                i++;
            }
        }

        this.sendRecipes(RecipeS2CPacket.State.REMOVE, serverPlayerEntity, list);
        return i;
    }

    private void sendRecipes(RecipeS2CPacket.State state, ServerPlayerEntity serverPlayerEntity, List<Recipe> list) {
        serverPlayerEntity.networkHandler.sendPacket(new RecipeS2CPacket(state, list, Collections.emptyList(), this.guiOpen, this.filteringCraftable));
    }

    public NbtCompound toNbt() {
        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.putBoolean("isGuiOpen", this.guiOpen);
        nbtCompound.putBoolean("isFilteringCraftable", this.filteringCraftable);
        NbtList nbtList = new NbtList();

        for (Recipe recipe : this.getRecipes()) {
            nbtList.addElement(new NbtString(CraftingManager.REGISTRY.getKey(recipe).toString()));
        }

        nbtCompound.put("recipes", nbtList);
        NbtList nbtList2 = new NbtList();

        for (Recipe recipe2 : this.getHighlight()) {
            nbtList2.addElement(new NbtString(CraftingManager.REGISTRY.getKey(recipe2).toString()));
        }

        nbtCompound.put("toBeDisplayed", nbtList2);
        return nbtCompound;
    }

    public void readNbt(NbtCompound nbtCompound) {
        this.guiOpen = nbtCompound.getBoolean("isGuiOpen");
        this.filteringCraftable = nbtCompound.getBoolean("isFilteringCraftable");
        NbtList nbtList = nbtCompound.getList("recipes", 8);

        for (int i = 0; i < nbtList.size(); i++) {
            Identifier identifier = new Identifier(nbtList.getString(i));
            Recipe recipe = CraftingManager.getRecipe(identifier);
            if (recipe == null) {
                LOGGER.info("Tried to load unrecognized recipe: {} removed now.", identifier);
            } else {
                this.add(recipe);
            }
        }

        NbtList nbtList2 = nbtCompound.getList("toBeDisplayed", 8);

        for (int j = 0; j < nbtList2.size(); j++) {
            Identifier identifier2 = new Identifier(nbtList2.getString(j));
            Recipe recipe2 = CraftingManager.getRecipe(identifier2);
            if (recipe2 == null) {
                LOGGER.info("Tried to load unrecognized recipe: {} removed now.", identifier2);
            } else {
                this.addHighlight(recipe2);
            }
        }
    }

    private List<Recipe> getRecipes() {
        List<Recipe> list = Lists.newArrayList();

        for (int i = this.recipes.nextSetBit(0); i >= 0; i = this.recipes.nextSetBit(i + 1)) {
            list.add(CraftingManager.REGISTRY.get(i));
        }

        return list;
    }

    private List<Recipe> getHighlight() {
        List<Recipe> list = Lists.newArrayList();

        for (int i = this.highlight.nextSetBit(0); i >= 0; i = this.highlight.nextSetBit(i + 1)) {
            list.add(CraftingManager.REGISTRY.get(i));
        }

        return list;
    }

    public void sendInitRecipes(ServerPlayerEntity serverPlayerEntity) {
        serverPlayerEntity.networkHandler
            .sendPacket(new RecipeS2CPacket(RecipeS2CPacket.State.INIT, this.getRecipes(), this.getHighlight(), this.guiOpen, this.filteringCraftable));
    }
}

