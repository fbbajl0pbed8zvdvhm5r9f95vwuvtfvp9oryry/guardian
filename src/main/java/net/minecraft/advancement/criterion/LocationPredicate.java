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
import net.minecraft.world.gen.structure.StructureFeature;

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
    private final StructureFeature<?> structure;
    @Nullable
    private final DimensionType dimension;

    public LocationPredicate(
        NumberPredicate.Floats floats,
        NumberPredicate.Floats floats2,
        NumberPredicate.Floats floats3,
        @Nullable Biome biome,
        @Nullable StructureFeature<?> structureFeature,
        @Nullable DimensionType dimensionType
    ) {
        this.x = floats;
        this.y = floats2;
        this.z = floats3;
        this.biome = biome;
        this.structure = structureFeature;
        this.dimension = dimensionType;
    }

    public static LocationPredicate inBiome(Biome biome) {
        return new LocationPredicate(NumberPredicate.Floats.ANY, NumberPredicate.Floats.ANY, NumberPredicate.Floats.ANY, biome, null, null);
    }

    public static LocationPredicate inDimension(DimensionType dimensionType) {
        return new LocationPredicate(NumberPredicate.Floats.ANY, NumberPredicate.Floats.ANY, NumberPredicate.Floats.ANY, null, null, dimensionType);
    }

    public static LocationPredicate inStructure(StructureFeature<?> structureFeature) {
        return new LocationPredicate(NumberPredicate.Floats.ANY, NumberPredicate.Floats.ANY, NumberPredicate.Floats.ANY, null, structureFeature, null);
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
            : this.structure == null || this.structure.isValid(serverWorld, blockPos);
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
            jsonObject.addProperty("feature", Feature.DEFAULT_SPAWN_ENTRIES.inverse().get(this.structure));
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
            StructureFeature<?> structureFeature = jsonObject.has("feature")
                ? Feature.DEFAULT_SPAWN_ENTRIES.get(JsonUtils.getString(jsonObject, "feature"))
                : null;
            Biome biome = null;
            if (jsonObject.has("biome")) {
                Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "biome"));
                biome = Registry.BIOME.getOrDefault(identifier);
                if (biome == null) {
                    throw new JsonSyntaxException("Unknown biome '" + identifier + "'");
                }
            }

            return new LocationPredicate(floats, floats2, floats3, biome, structureFeature, dimensionType);
        } else {
            return ANY;
        }
    }

    public static class C_33264085 {
        private NumberPredicate.Floats f_68054655 = NumberPredicate.Floats.ANY;
        private NumberPredicate.Floats f_47835968 = NumberPredicate.Floats.ANY;
        private NumberPredicate.Floats f_61462057 = NumberPredicate.Floats.ANY;
        @Nullable
        private Biome f_24551547;
        @Nullable
        private StructureFeature<?> f_63955320;
        @Nullable
        private DimensionType f_73603140;

        public LocationPredicate.C_33264085 m_92365280(@Nullable Biome biome) {
            this.f_24551547 = biome;
            return this;
        }

        public LocationPredicate m_64473847() {
            return new LocationPredicate(this.f_68054655, this.f_47835968, this.f_61462057, this.f_24551547, this.f_63955320, this.f_73603140);
        }
    }
}

