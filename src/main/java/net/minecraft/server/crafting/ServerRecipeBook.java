package net.minecraft.server.crafting;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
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
import net.minecraft.world.GameMode;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerRecipeBook extends RecipeBook {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Set<Identifier> f_03453830 = Sets.newHashSet();

    public void m_04948169(ServerPlayerEntity serverPlayerEntity) {
        if (serverPlayerEntity.interactionManager.getGameMode() == GameMode.ADVENTURE) {
            for (Entry<Identifier, RecipeBook.Status> entry : this.recipes.entrySet()) {
                if (entry.getValue().unlocked) {
                    entry.getValue().unlocked = false;
                    entry.getValue().exists = false;
                    this.f_03453830.add(entry.getKey());
                }
            }
        }

        this.removeRecipes(serverPlayerEntity);
    }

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
            if (status.unlocked) {
                CriterionTriggers.RECIPE_UNLOCKED.run(serverPlayerEntity, identifier);
            }
        }

        if (map.size() > 0) {
            serverPlayerEntity.networkHandler.sendPacket(new RecipeS2CPacket(map));
        }
    }

    public void m_04370913(NbtCompound nbtCompound) {
        String string = m_62855759(this.recipes);
        nbtCompound.putString("recipeBook", string);
    }

    public void m_62946882(NbtCompound nbtCompound) {
        if (nbtCompound.contains("recipeBook")) {
            this.recipes.putAll(this.m_02315323(nbtCompound.getString("recipeBook")));
        }
    }

    public Map<Identifier, RecipeBook.Status> m_02315323(String string) {
        JsonElement jsonElement = new JsonParser().parse(string);
        if (!jsonElement.isJsonObject()) {
            return Maps.newHashMap();
        }

        JsonObject jsonObject = jsonElement.getAsJsonObject();
        Map<Identifier, RecipeBook.Status> map = Maps.newHashMap();

        for (Entry<String, JsonElement> entry : jsonObject.entrySet()) {
            Identifier identifier = new Identifier(entry.getKey());
            boolean bl = false;
            boolean bl2 = false;
            JsonObject jsonObject2 = entry.getValue().getAsJsonObject();
            if (jsonObject2.has("unlocked") && jsonObject2.get("unlocked").isJsonPrimitive() && jsonObject2.get("unlocked").getAsJsonPrimitive().isBoolean()) {
                bl = jsonObject2.getAsJsonPrimitive("unlocked").getAsBoolean();
            }

            if (jsonObject2.has("displayed") && jsonObject2.get("displayed").isJsonPrimitive() && jsonObject2.get("displayed").getAsJsonPrimitive().isBoolean()
                )
             {
                bl2 = jsonObject2.getAsJsonPrimitive("displayed").getAsBoolean();
            }

            if (CraftingManager.getInstance().getRecipe(identifier) == null) {
                LOGGER.info("[ServerRecipeBook] Tried to load unrecognized recipe: " + identifier + " removed now.");
            } else {
                map.put(identifier, new RecipeBook.Status(bl, bl2));
            }
        }

        return map;
    }

    public static String m_62855759(Map<Identifier, RecipeBook.Status> map) {
        JsonObject jsonObject = new JsonObject();

        for (Entry<Identifier, RecipeBook.Status> entry : map.entrySet()) {
            if (CraftingManager.getInstance().getRecipe(entry.getKey()) == null) {
                LOGGER.info("[ServerRecipeBook] Tried to save unrecognized recipe: " + entry.getKey() + " removed now.");
            } else {
                JsonObject jsonObject2 = new JsonObject();
                jsonObject2.addProperty("unlocked", entry.getValue().unlocked);
                jsonObject2.addProperty("displayed", entry.getValue().exists);
                jsonObject.add(entry.getKey().toString(), jsonObject2);
            }
        }

        return jsonObject.toString();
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
        serverPlayerEntity.networkHandler.sendPacket(new RecipeS2CPacket(map));
    }
}

