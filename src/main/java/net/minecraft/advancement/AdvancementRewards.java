package net.minecraft.advancement;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.function.CommandFunction;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_70034155;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameters;

public class AdvancementRewards {
    public static final AdvancementRewards EMPTY = new AdvancementRewards(0, new Identifier[0], new Identifier[0], CommandFunction.Lazy.EMPTY);
    private final int xp;
    private final Identifier[] loot;
    private final Identifier[] recipes;
    private final CommandFunction.Lazy function;

    public AdvancementRewards(int i, Identifier[] identifiers, Identifier[] identifiers2, CommandFunction.Lazy lazy) {
        this.xp = i;
        this.loot = identifiers;
        this.recipes = identifiers2;
        this.function = lazy;
    }

    public void grant(ServerPlayerEntity serverPlayerEntity) {
        serverPlayerEntity.increaseXp(this.xp);
        LootContext lootContext = new LootContext.Builder(serverPlayerEntity.getServerWorld())
            .setParameter(LootContextParameters.THIS_ENTITY, serverPlayerEntity)
            .setParameter(LootContextParameters.POSITION, new BlockPos(serverPlayerEntity))
            .setRandom(serverPlayerEntity.getRandom())
            .build(C_70034155.f_14411575);
        boolean bl = false;

        for (Identifier identifier : this.loot) {
            for (ItemStack itemStack : serverPlayerEntity.server.getLootTables().get(identifier).m_91464349(lootContext)) {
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
                        itemEntity.setOwner(serverPlayerEntity.getUuid());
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

        MinecraftServer minecraftServer = serverPlayerEntity.server;
        this.function
            .get(minecraftServer.getFunctions())
            .ifPresent(
                commandFunction -> minecraftServer.getFunctions()
                    .run(commandFunction, serverPlayerEntity.createCommandSourceStack().silent().withPermissions(2))
            );
    }

    @Override
    public String toString() {
        return "AdvancementRewards{experience="
            + this.xp
            + ", loot="
            + Arrays.toString(this.loot)
            + ", recipes="
            + Arrays.toString(this.recipes)
            + ", function="
            + this.function
            + '}';
    }

    public JsonElement toJson() {
        if (this == EMPTY) {
            return JsonNull.INSTANCE;
        }

        JsonObject jsonObject = new JsonObject();
        if (this.xp != 0) {
            jsonObject.addProperty("experience", this.xp);
        }

        if (this.loot.length > 0) {
            JsonArray jsonArray = new JsonArray();

            for (Identifier identifier : this.loot) {
                jsonArray.add(identifier.toString());
            }

            jsonObject.add("loot", jsonArray);
        }

        if (this.recipes.length > 0) {
            JsonArray jsonArray2 = new JsonArray();

            for (Identifier identifier2 : this.recipes) {
                jsonArray2.add(identifier2.toString());
            }

            jsonObject.add("recipes", jsonArray2);
        }

        if (this.function.getLocation() != null) {
            jsonObject.addProperty("function", this.function.getLocation().toString());
        }

        return jsonObject;
    }

    public static class Builder {
        private int xp;
        private final List<Identifier> loot = Lists.newArrayList();
        private final List<Identifier> recipes = Lists.newArrayList();
        @Nullable
        private Identifier function;

        public static AdvancementRewards.Builder xp(int i) {
            return new AdvancementRewards.Builder().addXp(i);
        }

        public AdvancementRewards.Builder addXp(int i) {
            this.xp += i;
            return this;
        }

        public static AdvancementRewards.Builder recipe(Identifier identifier) {
            return new AdvancementRewards.Builder().addRecipe(identifier);
        }

        public AdvancementRewards.Builder addRecipe(Identifier identifier) {
            this.recipes.add(identifier);
            return this;
        }

        public AdvancementRewards build() {
            return new AdvancementRewards(
                this.xp,
                this.loot.toArray(new Identifier[0]),
                this.recipes.toArray(new Identifier[0]),
                this.function == null ? CommandFunction.Lazy.EMPTY : new CommandFunction.Lazy(this.function)
            );
        }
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
            }

            CommandFunction.Lazy lazy;
            if (jsonObject.has("function")) {
                lazy = new CommandFunction.Lazy(new Identifier(JsonUtils.getString(jsonObject, "function")));
            } else {
                lazy = CommandFunction.Lazy.EMPTY;
            }

            return new AdvancementRewards(i, identifiers, identifiers2, lazy);
        }
    }
}

