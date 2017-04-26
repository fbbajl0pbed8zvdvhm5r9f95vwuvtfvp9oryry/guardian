package net.minecraft.advancement;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import java.lang.reflect.Type;
import java.util.Arrays;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.handler.CommandHandler;
import net.minecraft.server.command.source.CommandResults;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.LootContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AdvancementRewards {
    private static final Logger f_45300398 = LogManager.getLogger();
    public static final AdvancementRewards EMPTY = new AdvancementRewards(0, new Identifier[0], new Identifier[0], new String[0]);
    private final int xp;
    private final Identifier[] loot;
    private final Identifier[] recipes;
    private final String[] f_17786196;

    public AdvancementRewards(int i, Identifier[] identifiers, Identifier[] identifiers2, String[] strings) {
        this.xp = i;
        this.loot = identifiers;
        this.recipes = identifiers2;
        this.f_17786196 = strings;
    }

    public void grant(final ServerPlayerEntity serverPlayerEntity) {
        serverPlayerEntity.increaseXp(this.xp);
        LootContext lootContext = new LootContext.Builder(serverPlayerEntity.getServerWorld()).setThisEntity(serverPlayerEntity).build();
        boolean bl = false;

        for (Identifier identifier : this.loot) {
            for (ItemStack itemStack : serverPlayerEntity.world.getLootTables().get(identifier).getRandomItems(serverPlayerEntity.getRandom(), lootContext)) {
                if (serverPlayerEntity.addItem(itemStack)) {
                    serverPlayerEntity.world
                        .playSound(
                            null,
                            serverPlayerEntity.x,
                            serverPlayerEntity.y,
                            serverPlayerEntity.z,
                            SoundEvents.ENTITY_ITEM_PICKUP,
                            SoundCategory.PLAYERS,
                            0.2F,
                            ((serverPlayerEntity.getRandom().nextFloat() - serverPlayerEntity.getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F
                        );
                    bl = true;
                } else {
                    ItemEntity itemEntity = serverPlayerEntity.dropItem(itemStack, false);
                    if (itemEntity != null) {
                        itemEntity.setNoPickUpDelay();
                        itemEntity.setOwner(serverPlayerEntity.getName());
                    }
                }
            }
        }

        if (bl) {
            serverPlayerEntity.playerMenu.updateListeners();
        }

        if (this.recipes.length > 0) {
            serverPlayerEntity.unlockRecipes(this.recipes);
        }

        if (this.f_17786196.length > 0) {
            final MinecraftServer minecraftServer = serverPlayerEntity.server;
            CommandHandler commandHandler = minecraftServer.getCommandHandler();
            CommandSource commandSource = new CommandSource() {
                @Override
                public String getName() {
                    return serverPlayerEntity.getName();
                }

                @Override
                public Text getDisplayName() {
                    return serverPlayerEntity.getDisplayName();
                }

                @Override
                public void sendMessage(Text text) {
                }

                @Override
                public boolean canUseCommand(int i, String string) {
                    return i <= 2;
                }

                @Override
                public BlockPos getCommandSourceBlockPos() {
                    return serverPlayerEntity.getCommandSourceBlockPos();
                }

                @Override
                public Vec3d getCommandSourcePos() {
                    return serverPlayerEntity.getCommandSourcePos();
                }

                @Override
                public World getCommandSourceWorld() {
                    return serverPlayerEntity.world;
                }

                @Override
                public Entity asEntity() {
                    return serverPlayerEntity;
                }

                @Override
                public boolean sendCommandSuccessToOps() {
                    return minecraftServer.worlds[0].getGameRules().getBoolean("commandBlockOutput");
                }

                @Override
                public void addResult(CommandResults.Type type, int i) {
                    serverPlayerEntity.addResult(type, i);
                }

                @Override
                public MinecraftServer getServer() {
                    return serverPlayerEntity.getServer();
                }
            };

            for (String string : this.f_17786196) {
                commandHandler.run(commandSource, string);
            }
        }
    }

    @Override
    public String toString() {
        return "AdvancementRewards{experience="
            + this.xp
            + ", loot="
            + Arrays.toString(this.loot)
            + ", recipes="
            + Arrays.toString(this.recipes)
            + ", commands="
            + Arrays.toString(this.f_17786196)
            + '}';
    }

    public static class Deserializer implements JsonDeserializer<AdvancementRewards> {
        public AdvancementRewards deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "rewards");
            int i = JsonUtils.getIntegerOrDefault(jsonObject, "experience", 0);
            JsonArray jsonArray = JsonUtils.getJsonArrayOrDefault(jsonObject, "loot", new JsonArray());
            Identifier[] identifiers = new Identifier[jsonArray.size()];

            for (int j = 0; j < identifiers.length; j++) {
                identifiers[j] = new Identifier(JsonUtils.asString(jsonArray.get(j), "loot[" + j + "]"));
            }

            JsonArray jsonArray2 = JsonUtils.getJsonArrayOrDefault(jsonObject, "recipes", new JsonArray());
            Identifier[] identifiers2 = new Identifier[jsonArray2.size()];

            for (int k = 0; k < identifiers2.length; k++) {
                identifiers2[k] = new Identifier(JsonUtils.asString(jsonArray2.get(k), "recipes[" + k + "]"));
                Recipe recipe = CraftingManager.getRecipe(identifiers2[k]);
                if (recipe == null) {
                    throw new JsonSyntaxException("Unknown recipe '" + identifiers2[k] + "'");
                }
            }

            JsonArray jsonArray3 = JsonUtils.getJsonArrayOrDefault(jsonObject, "commands", new JsonArray());
            String[] strings = new String[jsonArray3.size()];

            for (int l = 0; l < strings.length; l++) {
                strings[l] = JsonUtils.asString(jsonArray3.get(l), "commands[" + l + "]");
            }

            return new AdvancementRewards(i, identifiers, identifiers2, strings);
        }
    }
}

