package net.minecraft.advancement.criterion;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import javax.annotation.Nullable;
import net.minecraft.resource.Identifier;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.feature.Feature;

public class LocationPredicate {
    public static final LocationPredicate ANY = new LocationPredicate(NumberPredicate.ANY, NumberPredicate.ANY, NumberPredicate.ANY, null, null, null);
    private final NumberPredicate x;
    private final NumberPredicate y;
    private final NumberPredicate z;
    @Nullable
    final Biome biome;
    @Nullable
    private final String structure;
    @Nullable
    private final DimensionType dimension;

    public LocationPredicate(
        NumberPredicate numberPredicate,
        NumberPredicate numberPredicate2,
        NumberPredicate numberPredicate3,
        @Nullable Biome biome,
        @Nullable String string,
        @Nullable DimensionType dimensionType
    ) {
        this.x = numberPredicate;
        this.y = numberPredicate2;
        this.z = numberPredicate3;
        this.biome = biome;
        this.structure = string;
        this.dimension = dimensionType;
    }

    public boolean matches(ServerWorld serverWorld, double d, double e, double f) {
        return this.matches(serverWorld, (float)d, (float)e, (float)f);
    }

    public boolean matches(ServerWorld serverWorld, float f, float g, float h) {
        if (!this.x.matches(f)) {
            return false;
        }

        if (!this.y.matches(g)) {
            return false;
        }

        if (!this.z.matches(h)) {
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

    public static LocationPredicate fromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "location");
            JsonObject jsonObject2 = JsonUtils.getJsonObjectOrDefault(jsonObject, "position", new JsonObject());
            NumberPredicate numberPredicate = NumberPredicate.fromJson(jsonObject2.get("x"));
            NumberPredicate numberPredicate2 = NumberPredicate.fromJson(jsonObject2.get("y"));
            NumberPredicate numberPredicate3 = NumberPredicate.fromJson(jsonObject2.get("z"));
            DimensionType dimensionType = jsonObject.has("dimension") ? DimensionType.byKey(JsonUtils.getString(jsonObject, "dimension")) : null;
            String string = jsonObject.has("feature") ? JsonUtils.getString(jsonObject, "feature") : null;
            Biome biome = null;
            if (jsonObject.has("biome")) {
                Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "biome"));
                biome = Biome.REGISTRY.get(identifier);
                if (biome == null) {
                    throw new JsonSyntaxException("Unknown biome '" + identifier + "'");
                }
            }

            return new LocationPredicate(numberPredicate, numberPredicate2, numberPredicate3, biome, string, dimensionType);
        } else {
            return ANY;
        }
    }
}

