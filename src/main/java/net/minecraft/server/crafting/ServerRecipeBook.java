package net.minecraft.server.crafting;

import com.google.common.collect.Lists;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.crafting.RecipeBook;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.network.packet.s2c.play.RecipeS2CPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.IdentifierException;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerRecipeBook extends RecipeBook {
    private static final Logger LOGGER = LogManager.getLogger();
    private final CraftingManager craftingManager;

    public ServerRecipeBook(CraftingManager craftingManager) {
        this.craftingManager = craftingManager;
    }

    public int addRecipes(Collection<Recipe<?>> collection, ServerPlayerEntity serverPlayerEntity) {
        List<Identifier> list = Lists.newArrayList();
        int i = 0;

        for (Recipe<?> recipe : collection) {
            Identifier identifier = recipe.getId();
            if (!this.recipes.contains(identifier) && !recipe.isSpecial()) {
                this.add(identifier);
                this.addHighlight(identifier);
                list.add(identifier);
                CriterionTriggers.RECIPE_UNLOCKED.run(serverPlayerEntity, recipe);
                i++;
            }
        }

        this.sendRecipes(RecipeS2CPacket.State.ADD, serverPlayerEntity, list);
        return i;
    }

    public int removeRecipes(Collection<Recipe<?>> collection, ServerPlayerEntity serverPlayerEntity) {
        List<Identifier> list = Lists.newArrayList();
        int i = 0;

        for (Recipe<?> recipe : collection) {
            Identifier identifier = recipe.getId();
            if (this.recipes.contains(identifier)) {
                this.remove(identifier);
                list.add(identifier);
                i++;
            }
        }

        this.sendRecipes(RecipeS2CPacket.State.REMOVE, serverPlayerEntity, list);
        return i;
    }

    private void sendRecipes(RecipeS2CPacket.State state, ServerPlayerEntity serverPlayerEntity, List<Identifier> list) {
        serverPlayerEntity.networkHandler
            .sendPacket(
                new RecipeS2CPacket(
                    state, list, Collections.emptyList(), this.guiOpen, this.filteringCraftable, this.furnaceGuiOpen, this.furnaceFilteringCraftable
                )
            );
    }

    public NbtCompound toNbt() {
        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.putBoolean("isGuiOpen", this.guiOpen);
        nbtCompound.putBoolean("isFilteringCraftable", this.filteringCraftable);
        nbtCompound.putBoolean("isFurnaceGuiOpen", this.furnaceGuiOpen);
        nbtCompound.putBoolean("isFurnaceFilteringCraftable", this.furnaceFilteringCraftable);
        NbtList nbtList = new NbtList();

        for (Identifier identifier : this.recipes) {
            nbtList.add(new NbtString(identifier.toString()));
        }

        nbtCompound.put("recipes", nbtList);
        NbtList nbtList2 = new NbtList();

        for (Identifier identifier2 : this.highlight) {
            nbtList2.add(new NbtString(identifier2.toString()));
        }

        nbtCompound.put("toBeDisplayed", nbtList2);
        return nbtCompound;
    }

    public void readNbt(NbtCompound nbtCompound) {
        this.guiOpen = nbtCompound.getBoolean("isGuiOpen");
        this.filteringCraftable = nbtCompound.getBoolean("isFilteringCraftable");
        this.furnaceGuiOpen = nbtCompound.getBoolean("isFurnaceGuiOpen");
        this.furnaceFilteringCraftable = nbtCompound.getBoolean("isFurnaceFilteringCraftable");
        NbtList nbtList = nbtCompound.getList("recipes", 8);
        this.m_77491488(nbtList, this::add);
        NbtList nbtList2 = nbtCompound.getList("toBeDisplayed", 8);
        this.m_77491488(nbtList2, this::addHighlight);
    }

    private void m_77491488(NbtList nbtList, Consumer<Recipe<?>> consumer) {
        for (int i = 0; i < nbtList.size(); i++) {
            String string = nbtList.getString(i);

            try {
                Identifier identifier = new Identifier(string);
                Optional<? extends Recipe<?>> optional = this.craftingManager.getRecipe(identifier);
                if (!optional.isPresent()) {
                    LOGGER.error("Tried to load unrecognized recipe: {} removed now.", identifier);
                } else {
                    consumer.accept((Recipe<?>)optional.get());
                }
            } catch (IdentifierException identifierException) {
                LOGGER.error("Tried to load improperly formatted recipe: {} removed now.", string);
            }
        }
    }

    public void sendInitRecipes(ServerPlayerEntity serverPlayerEntity) {
        serverPlayerEntity.networkHandler
            .sendPacket(
                new RecipeS2CPacket(
                    RecipeS2CPacket.State.INIT,
                    this.recipes,
                    this.highlight,
                    this.guiOpen,
                    this.filteringCraftable,
                    this.furnaceGuiOpen,
                    this.furnaceFilteringCraftable
                )
            );
    }
}

