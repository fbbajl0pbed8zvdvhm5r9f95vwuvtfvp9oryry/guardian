package net.minecraft.advancement.criterion;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import javax.annotation.Nullable;
import net.minecraft.resource.Identifier;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.feature.Feature;

public class LocationPredicate {
    public static final LocationPredicate ANY = new LocationPredicate(
        NumberPredicate.Floats.ANY, NumberPredicate.Floats.ANY, NumberPredicate.Floats.ANY, null, null, null
    );
    private final NumberPredicate.Floats x;
    private final NumberPredicate.Floats y;
    private final NumberPredicate.Floats z;
    @Nullable
    private final Biome biome;
    @Nullable
    private final String structure;
    @Nullable
    private final DimensionType dimension;

    public LocationPredicate(
        NumberPredicate.Floats floats,
        NumberPredicate.Floats floats2,
        NumberPredicate.Floats floats3,
        @Nullable Biome biome,
        @Nullable String string,
        @Nullable DimensionType dimensionType
    ) {
        this.x = floats;
        this.y = floats2;
        this.z = floats3;
        this.biome = biome;
        this.structure = string;
        this.dimension = dimensionType;
    }

    public static LocationPredicate inBiome(Biome biome) {
        return new LocationPredicate(NumberPredicate.Floats.ANY, NumberPredicate.Floats.ANY, NumberPredicate.Floats.ANY, biome, null, null);
    }

    public static LocationPredicate inDimension(DimensionType dimensionType) {
        return new LocationPredicate(NumberPredicate.Floats.ANY, NumberPredicate.Floats.ANY, NumberPredicate.Floats.ANY, null, null, dimensionType);
    }

    public static LocationPredicate inStructure(String string) {
        return new LocationPredicate(NumberPredicate.Floats.ANY, NumberPredicate.Floats.ANY, NumberPredicate.Floats.ANY, null, string, null);
    }

    public boolean matches(ServerWorld serverWorld, double d, double e, double f) {
        return this.matches(serverWorld, (float)d, (float)e, (float)f);
    }

    public boolean matches(ServerWorld serverWorld, float f, float g, float h) {
        if (!this.x.test(f)) {
            return false;
        }

        if (!this.y.test(g)) {
            return false;
        }

        if (!this.z.test(h)) {
            return false;
        }

        if (this.dimension != null && this.dimension != serverWorld.dimension.getType()) {
            return false;
        }

        BlockPos blockPos = new BlockPos(f, g, h);
        return this.biome != null && this.biome != serverWorld.getBiome(blockPos)
            ? false
            : this.structure == null || Feature.isStructureValid(serverWorld, this.structure, blockPos);
    }

    public JsonElement toJson() {
        if (this == ANY) {
            return JsonNull.INSTANCE;
        }

        JsonObject jsonObject = new JsonObject();
        if (!this.x.isAny() || !this.y.isAny() || !this.z.isAny()) {
            JsonObject jsonObject2 = new JsonObject();
            jsonObject2.add("x", this.x.toJson());
            jsonObject2.add("y", this.y.toJson());
            jsonObject2.add("z", this.z.toJson());
            jsonObject.add("position", jsonObject2);
        }

        if (this.dimension != null) {
            jsonObject.addProperty("dimension", DimensionType.getKey(this.dimension).toString());
        }

        if (this.structure != null) {
            jsonObject.addProperty("feature", this.structure);
        }

        if (this.biome != null) {
            jsonObject.addProperty("biome", Registry.BIOME.getKey(this.biome).toString());
        }

        return jsonObject;
    }

    public static LocationPredicate fromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "location");
            JsonObject jsonObject2 = JsonUtils.getJsonObjectOrDefault(jsonObject, "position", new JsonObject());
            NumberPredicate.Floats floats = NumberPredicate.Floats.fromJson(jsonObject2.get("x"));
            NumberPredicate.Floats floats2 = NumberPredicate.Floats.fromJson(jsonObject2.get("y"));
            NumberPredicate.Floats floats3 = NumberPredicate.Floats.fromJson(jsonObject2.get("z"));
            DimensionType dimensionType = jsonObject.has("dimension")
                ? DimensionType.byKey(new Identifier(JsonUtils.getString(jsonObject, "dimension")))
                : null;
            String string = jsonObject.has("feature") ? JsonUtils.getString(jsonObject, "feature") : null;
            Biome biome = null;
            if (jsonObject.has("biome")) {
                Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "biome"));
                biome = Registry.BIOME.get(identifier);
                if (biome == null) {
                    throw new JsonSyntaxException("Unknown biome '" + identifier + "'");
                }
            }

            return new LocationPredicate(floats, floats2, floats3, biome, string, dimensionType);
        } else {
            return ANY;
        }
    }
}

