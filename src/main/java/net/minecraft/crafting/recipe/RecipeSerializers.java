package net.minecraft.crafting.recipe;

import com.google.common.collect.Maps;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;

public class RecipeSerializers {
    private static final Map<String, RecipeSerializer<?>> BY_NAME = Maps.newHashMap();
    public static final RecipeSerializer<ShapedRecipe> SHAPED_RECIPE = register(new ShapedRecipe.Serializer());
    public static final RecipeSerializer<ShapelessRecipe> SHAPELESS_RECIPE = register(new ShapelessRecipe.Serializer());
    public static final RecipeSerializers.SimpleSerializer<DyeArmorRecipe> DYE_ARMOR = register(
        new RecipeSerializers.SimpleSerializer<>("crafting_special_armordye", DyeArmorRecipe::new)
    );
    public static final RecipeSerializers.SimpleSerializer<CloneBookRecipe> CLONE_BOOK = register(
        new RecipeSerializers.SimpleSerializer<>("crafting_special_bookcloning", CloneBookRecipe::new)
    );
    public static final RecipeSerializers.SimpleSerializer<CloneMapRecipe> CLONE_MAP = register(
        new RecipeSerializers.SimpleSerializer<>("crafting_special_mapcloning", CloneMapRecipe::new)
    );
    public static final RecipeSerializers.SimpleSerializer<UpscaleMapRecipe> UPSCALE_MAP = register(
        new RecipeSerializers.SimpleSerializer<>("crafting_special_mapextending", UpscaleMapRecipe::new)
    );
    public static final RecipeSerializers.SimpleSerializer<FireworksRecipe> FIREWORKS = register(
        new RecipeSerializers.SimpleSerializer<>("crafting_special_firework_rocket", FireworksRecipe::new)
    );
    public static final RecipeSerializers.SimpleSerializer<FireworksStarRecipe> FIREWORKS_STAR = register(
        new RecipeSerializers.SimpleSerializer<>("crafting_special_firework_star", FireworksStarRecipe::new)
    );
    public static final RecipeSerializers.SimpleSerializer<FireworksStarFadeRecipe> FIREWORKS_STAR_FADE = register(
        new RecipeSerializers.SimpleSerializer<>("crafting_special_firework_star_fade", FireworksStarFadeRecipe::new)
    );
    public static final RecipeSerializers.SimpleSerializer<TippedArrowRecipe> TIPPED_ARROW = register(
        new RecipeSerializers.SimpleSerializer<>("crafting_special_tippedarrow", TippedArrowRecipe::new)
    );
    public static final RecipeSerializers.SimpleSerializer<BannerDuplicateRecipe> BANNER_DUPLICATE = register(
        new RecipeSerializers.SimpleSerializer<>("crafting_special_bannerduplicate", BannerDuplicateRecipe::new)
    );
    public static final RecipeSerializers.SimpleSerializer<ShieldDecorationRecipe> SHIELD_DECORATION = register(
        new RecipeSerializers.SimpleSerializer<>("crafting_special_shielddecoration", ShieldDecorationRecipe::new)
    );
    public static final RecipeSerializers.SimpleSerializer<ShulkerBoxColoringRecipe> SHULKER_BOX_COLORING = register(
        new RecipeSerializers.SimpleSerializer<>("crafting_special_shulkerboxcoloring", ShulkerBoxColoringRecipe::new)
    );
    public static final RecipeSerializers.SimpleSerializer<SuspiciousStewRecipe> SUSPICIOUS_STEW = register(
        new RecipeSerializers.SimpleSerializer<>("crafting_special_suspiciousstew", SuspiciousStewRecipe::new)
    );
    public static final RecipeSerializer<FurnaceRecipe> SMELTING = register(new FurnaceRecipe.C_78139962());
    public static final RecipeSerializer<BlastFurnaceRecipe> BLASTING = register(new BlastFurnaceRecipe.C_72477394());
    public static final RecipeSerializer<SmokerRecipe> SMOKING = register(new SmokerRecipe.C_82075588());
    public static final RecipeSerializer<CampfireRecipe> CAMPFIRE = register(new CampfireRecipe.C_13162148());

    public static <S extends RecipeSerializer<T>, T extends Recipe> S register(S recipeSerializer) {
        if (BY_NAME.containsKey(recipeSerializer.getName())) {
            throw new IllegalArgumentException("Duplicate recipe serializer " + recipeSerializer.getName());
        }

        BY_NAME.put(recipeSerializer.getName(), recipeSerializer);
        return recipeSerializer;
    }

    public static Recipe fromJson(Identifier identifier, JsonObject jsonObject) {
        String string = JsonUtils.getString(jsonObject, "type");
        RecipeSerializer<?> recipeSerializer = BY_NAME.get(string);
        if (recipeSerializer == null) {
            throw new JsonSyntaxException("Invalid or unsupported recipe type '" + string + "'");
        } else {
            return recipeSerializer.fromJson(identifier, jsonObject);
        }
    }

    public static Recipe deserialize(PacketByteBuf packetByteBuf) {
        Identifier identifier = packetByteBuf.readIdentifier();
        String string = packetByteBuf.readString(32767);
        RecipeSerializer<?> recipeSerializer = BY_NAME.get(string);
        if (recipeSerializer == null) {
            throw new IllegalArgumentException("Unknown recipe serializer " + string);
        } else {
            return recipeSerializer.deserialize(identifier, packetByteBuf);
        }
    }

    public static <T extends Recipe> void serialize(T recipe, PacketByteBuf packetByteBuf) {
        packetByteBuf.writeIdentifier(recipe.getId());
        packetByteBuf.writeString(recipe.getSerializer().getName());
        RecipeSerializer<T> recipeSerializer = (RecipeSerializer<T>)recipe.getSerializer();
        recipeSerializer.serialize(packetByteBuf, recipe);
    }

    public static final class SimpleSerializer<T extends Recipe> implements RecipeSerializer<T> {
        private final String name;
        private final Function<Identifier, T> factory;

        public SimpleSerializer(String string, Function<Identifier, T> function) {
            this.name = string;
            this.factory = function;
        }

        @Override
        public T fromJson(Identifier identifier, JsonObject jsonObject) {
            return this.factory.apply(identifier);
        }

        @Override
        public T deserialize(Identifier identifier, PacketByteBuf packetByteBuf) {
            return this.factory.apply(identifier);
        }

        @Override
        public void serialize(PacketByteBuf packetByteBuf, T recipe) {
        }

        @Override
        public String getName() {
            return this.name;
        }
    }
}

