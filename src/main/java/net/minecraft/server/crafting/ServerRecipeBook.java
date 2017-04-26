package net.minecraft.server.crafting;

import com.google.common.collect.Lists;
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

    @Override
    public boolean add(Recipe recipe) {
        return super.add(recipe);
    }

    public void addRecipes(List<Recipe> list, ServerPlayerEntity serverPlayerEntity) {
        List<Recipe> list2 = Lists.newArrayList();
        List<Recipe> list3 = Lists.newArrayList();

        for (Recipe recipe : list) {
            if (this.add(recipe)) {
                this.highlight.add(recipe);
                list2.add(recipe);
                list3.add(recipe);
                CriterionTriggers.RECIPE_UNLOCKED.run(serverPlayerEntity, recipe.getLocation());
            }
        }

        this.sendRecipes(serverPlayerEntity, list2, list3, 1);
    }

    public void removeRecipes(List<Recipe> list, ServerPlayerEntity serverPlayerEntity) {
        List<Recipe> list2 = Lists.newArrayList();

        for (Recipe recipe : list) {
            this.remove(recipe);
            list2.add(recipe);
        }

        this.sendRecipes(serverPlayerEntity, list2, Lists.newArrayList(), 2);
    }

    private void sendRecipes(ServerPlayerEntity serverPlayerEntity, List<Recipe> list, List<Recipe> list2, int i) {
        serverPlayerEntity.networkHandler.sendPacket(new RecipeS2CPacket(list, list2, this.guiOpen, this.filteringCraftable, i));
    }

    public NbtCompound toNbt() {
        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.putBoolean("isGuiOpen", this.guiOpen);
        nbtCompound.putBoolean("isFilteringCraftable", this.filteringCraftable);
        NbtList nbtList = new NbtList();

        for (Recipe recipe : this.recipes) {
            nbtList.addElement(new NbtString(recipe.getLocation().toString()));
        }

        nbtCompound.put("recipes", nbtList);
        NbtList nbtList2 = new NbtList();

        for (Recipe recipe2 : this.highlight) {
            nbtList2.addElement(new NbtString(recipe2.getLocation().toString()));
        }

        nbtCompound.put("toBeDisplayed", nbtList2);
        return nbtCompound;
    }

    public void readNbt(NbtCompound nbtCompound) {
        this.guiOpen = nbtCompound.getBoolean("isGuiOpen");
        this.filteringCraftable = nbtCompound.getBoolean("isFilteringCraftable");
        this.recipes.clear();
        NbtList nbtList = nbtCompound.getList("recipes", 8);

        for (int i = 0; i < nbtList.size(); i++) {
            Identifier identifier = new Identifier(nbtList.getString(i));
            if (CraftingManager.getRecipe(identifier) == null) {
                LOGGER.info("[ServerRecipeBook] Tried to load unrecognized recipe: " + identifier + " removed now.");
            } else {
                this.recipes.add(CraftingManager.getRecipe(identifier));
            }
        }

        NbtList nbtList2 = nbtCompound.getList("toBeDisplayed", 8);

        for (int j = 0; j < nbtList2.size(); j++) {
            Identifier identifier2 = new Identifier(nbtList2.getString(j));
            if (CraftingManager.getRecipe(identifier2) == null) {
                LOGGER.info("[ServerRecipeBook] Tried to load unrecognized recipe: " + identifier2 + " removed now.");
            } else {
                this.highlight.add(CraftingManager.getRecipe(identifier2));
            }
        }
    }

    public void sendInitRecipes(ServerPlayerEntity serverPlayerEntity) {
        serverPlayerEntity.networkHandler
            .sendPacket(new RecipeS2CPacket(Lists.newArrayList(this.recipes), this.highlight, this.guiOpen, this.filteringCraftable, 3));
    }
}

