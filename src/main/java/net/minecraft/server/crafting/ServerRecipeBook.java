package net.minecraft.server.crafting;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.crafting.RecipeBook;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.RecipeS2CPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerRecipeBook extends RecipeBook {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Set<Identifier> f_03453830 = Sets.newHashSet();

    @Override
    public boolean add(Identifier identifier, boolean bl, boolean bl2) {
        if (super.add(identifier, bl, bl2)) {
            this.f_03453830.add(identifier);
            return true;
        } else {
            return false;
        }
    }

    public Set<Identifier> m_50945586() {
        Set<Identifier> set = Sets.newHashSet(this.f_03453830);
        this.f_03453830.clear();
        return set;
    }

    public void removeRecipes(ServerPlayerEntity serverPlayerEntity) {
        Map<Identifier, RecipeBook.Status> map = Maps.newHashMap();

        for (Identifier identifier : this.m_50945586()) {
            RecipeBook.Status status = this.recipes.get(identifier);
            map.put(identifier, status);
            if (status.m_80629001()) {
                CriterionTriggers.RECIPE_UNLOCKED.run(serverPlayerEntity, identifier);
            }
        }

        if (!map.isEmpty()) {
            serverPlayerEntity.networkHandler.sendPacket(new RecipeS2CPacket(false, map, this.guiOpen, this.filteringCraftable));
        }
    }

    public NbtCompound toNbt() {
        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.putBoolean("isGuiOpen", this.guiOpen);
        nbtCompound.putBoolean("isFilteringCraftable", this.filteringCraftable);
        NbtCompound nbtCompound2 = new NbtCompound();

        for (Entry<Identifier, RecipeBook.Status> entry : this.recipes.entrySet()) {
            RecipeBook.Status status = entry.getValue();
            if (status.m_80629001()) {
                NbtCompound nbtCompound3 = new NbtCompound();
                nbtCompound3.putBoolean("unlocked", status.m_80629001());
                nbtCompound3.putBoolean("displayed", status.m_10177786());
                nbtCompound2.put(entry.getKey().toString(), nbtCompound3);
            }
        }

        nbtCompound.put("recipes", nbtCompound2);
        return nbtCompound;
    }

    public void readNbt(NbtCompound nbtCompound) {
        this.guiOpen = nbtCompound.getBoolean("isGuiOpen");
        this.filteringCraftable = nbtCompound.getBoolean("isFilteringCraftable");
        this.recipes.clear();
        CraftingManager craftingManager = CraftingManager.getInstance();
        NbtCompound nbtCompound2 = nbtCompound.getCompound("recipes");

        for (String string : nbtCompound2.getKeys()) {
            Identifier identifier = new Identifier(string);
            if (craftingManager.getRecipe(identifier) == null) {
                LOGGER.info("[ServerRecipeBook] Tried to load unrecognized recipe: " + identifier + " removed now.");
            } else {
                NbtCompound nbtCompound3 = nbtCompound2.getCompound(string);
                this.recipes.put(identifier, new RecipeBook.Status(nbtCompound3.getBoolean("unlocked"), nbtCompound3.getBoolean("displayed")));
            }
        }
    }

    public void m_52200385() {
        this.f_03453830.addAll(this.recipes.keySet());
    }

    public void sendInitRecipes(ServerPlayerEntity serverPlayerEntity) {
        Map<Identifier, RecipeBook.Status> map = Maps.newHashMap();

        for (Identifier identifier : this.f_03453830) {
            map.put(identifier, this.recipes.get(identifier));
        }

        this.f_03453830.clear();
        serverPlayerEntity.networkHandler.sendPacket(new RecipeS2CPacket(true, map, this.guiOpen, this.filteringCraftable));
    }
}

