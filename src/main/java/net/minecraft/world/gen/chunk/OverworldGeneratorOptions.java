package net.minecraft.world.gen.chunk;

import com.google.common.annotations.VisibleForTesting;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;

public class OverworldGeneratorOptions {
    public final float coordinateScale;
    public final float heightScale;
    public final float upperLimitScale;
    public final float lowerLimitScale;
    public final float depthNoiseScaleX;
    public final float depthNoiseScaleZ;
    public final float depthNoiseScaleExponent;
    public final float mainNoiseScaleX;
    public final float mainNoiseScaleY;
    public final float mainNoiseScaleZ;
    public final float baseSize;
    public final float stretchY;
    public final float biomeDepthWeight;
    public final float biomeDepthOffset;
    public final float biomeScaleWeight;
    public final float biomeScaleOffset;
    public final int seaLevel;
    public final boolean useCaves;
    public final boolean useDungeons;
    public final int dungeonChance;
    public final boolean useStrongholds;
    public final boolean useVillages;
    public final boolean useMineshafts;
    public final boolean useTemples;
    public final boolean useMonuments;
    public final boolean useMansions;
    public final boolean useRavines;
    public final boolean useWaterLakes;
    public final int waterLakeChance;
    public final boolean useLavaLakes;
    public final int lavaLakeChance;
    public final boolean useLavaOceans;
    public final int fixedBiome;
    public final int biomeSize;
    public final int riverSize;
    public final int dirtSize;
    public final int dirtCount;
    public final int dirtMinHeight;
    public final int dirtMaxHeight;
    public final int gravelSize;
    public final int gravelCount;
    public final int gravelMinHeight;
    public final int gravelMaxHeight;
    public final int graniteSize;
    public final int graniteCount;
    public final int graniteMinHeight;
    public final int graniteMaxHeight;
    public final int dioriteSize;
    public final int dioriteCount;
    public final int dioriteMinHeight;
    public final int dioriteMaxHeight;
    public final int andesiteSize;
    public final int andesiteCount;
    public final int andesiteMinHeight;
    public final int andesiteMaxHeight;
    public final int coalSize;
    public final int coalCount;
    public final int coalMinHeight;
    public final int coalMaxHeight;
    public final int ironSize;
    public final int ironCount;
    public final int ironMinHeight;
    public final int ironMaxHeight;
    public final int goldSize;
    public final int goldCount;
    public final int goldMinHeight;
    public final int goldMaxHeight;
    public final int redstoneSize;
    public final int redstoneCount;
    public final int redstoneMinHeight;
    public final int redstoneMaxHeight;
    public final int diamondSize;
    public final int diamondCount;
    public final int diamondMinHeight;
    public final int diamondMaxHeight;
    public final int lapisSize;
    public final int lapisCount;
    public final int lapisMinHeight;
    public final int lapisMaxHeight;

    private OverworldGeneratorOptions(OverworldGeneratorOptions.Builder builder) {
        this.coordinateScale = builder.coordinateScale;
        this.heightScale = builder.heightScale;
        this.upperLimitScale = builder.upperLimitScale;
        this.lowerLimitScale = builder.lowerLimitScale;
        this.depthNoiseScaleX = builder.depthNoisescaleX;
        this.depthNoiseScaleZ = builder.depthNoiseScaleZ;
        this.depthNoiseScaleExponent = builder.depthNoiseScaleExponent;
        this.mainNoiseScaleX = builder.mainNoiseScaleX;
        this.mainNoiseScaleY = builder.mainNoiseScaleY;
        this.mainNoiseScaleZ = builder.mainNoiseScaleZ;
        this.baseSize = builder.baseSize;
        this.stretchY = builder.stretchY;
        this.biomeDepthWeight = builder.biomeDepthWeight;
        this.biomeDepthOffset = builder.biomeDepthOffset;
        this.biomeScaleWeight = builder.biomeScaleWeight;
        this.biomeScaleOffset = builder.biomeScaleOffset;
        this.seaLevel = builder.seaLevel;
        this.useCaves = builder.useCaves;
        this.useDungeons = builder.useDungeons;
        this.dungeonChance = builder.dungeonChance;
        this.useStrongholds = builder.useStrongholds;
        this.useVillages = builder.useVillages;
        this.useMineshafts = builder.useMineshafts;
        this.useTemples = builder.useTemples;
        this.useMonuments = builder.useMonuments;
        this.useMansions = builder.useMansions;
        this.useRavines = builder.useRavines;
        this.useWaterLakes = builder.useWaterLakes;
        this.waterLakeChance = builder.waterLakeChance;
        this.useLavaLakes = builder.useLavaLakes;
        this.lavaLakeChance = builder.lavaLakeChance;
        this.useLavaOceans = builder.useLavaOceans;
        this.fixedBiome = builder.fixedBiome;
        this.biomeSize = builder.biomeSize;
        this.riverSize = builder.riverSize;
        this.dirtSize = builder.dirtSize;
        this.dirtCount = builder.dirtCount;
        this.dirtMinHeight = builder.dirtMinHeight;
        this.dirtMaxHeight = builder.dirtMaxHeight;
        this.gravelSize = builder.gravelSize;
        this.gravelCount = builder.gravelCount;
        this.gravelMinHeight = builder.gravelMinHeight;
        this.gravelMaxHeight = builder.gravelMaxHeight;
        this.graniteSize = builder.graniteSize;
        this.graniteCount = builder.graniteCount;
        this.graniteMinHeight = builder.graniteMinHeight;
        this.graniteMaxHeight = builder.graniteMaxHeight;
        this.dioriteSize = builder.dioriteSize;
        this.dioriteCount = builder.dioriteCount;
        this.dioriteMinHeight = builder.dioriteMinHeight;
        this.dioriteMaxHeight = builder.dioriteMaxHeight;
        this.andesiteSize = builder.andesiteSize;
        this.andesiteCount = builder.andesiteCount;
        this.andesiteMinHeight = builder.andesiteMinHeight;
        this.andesiteMaxHeight = builder.andesiteMaxHeight;
        this.coalSize = builder.coalSize;
        this.coalCount = builder.coalCount;
        this.coalMinHeight = builder.coalMinHeight;
        this.coalMaxHeight = builder.coalMaxHeight;
        this.ironSize = builder.ironSize;
        this.ironCount = builder.ironCount;
        this.ironMinHeight = builder.ironMinHeight;
        this.ironMaxHeight = builder.ironMaxHeight;
        this.goldSize = builder.goldSize;
        this.goldCount = builder.goldCount;
        this.goldMinHeight = builder.goldMinHeight;
        this.goldMaxHeight = builder.goldMaxHeight;
        this.redstoneSize = builder.redstoneSize;
        this.redstoneCount = builder.redstoneCount;
        this.redstoneMinHeight = builder.redstoneMinHeight;
        this.redstoneMaxHeight = builder.redstoneMaxHeight;
        this.diamondSize = builder.diamondSize;
        this.diamondCount = builder.diamondCount;
        this.diamondMinHeight = builder.diamondMinHeight;
        this.diamondMaxHeight = builder.diamondMaxHeight;
        this.lapisSize = builder.lapisSize;
        this.lapisCount = builder.lapisCount;
        this.lapisMinHeight = builder.lapisMinHeight;
        this.lapisMaxHeight = builder.lapisMaxHeight;
    }

    public static class Builder {
        @VisibleForTesting
        static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(OverworldGeneratorOptions.Builder.class, new OverworldGeneratorOptions.Serializer())
            .create();
        public float coordinateScale = 684.412F;
        public float heightScale = 684.412F;
        public float upperLimitScale = 512.0F;
        public float lowerLimitScale = 512.0F;
        public float depthNoisescaleX = 200.0F;
        public float depthNoiseScaleZ = 200.0F;
        public float depthNoiseScaleExponent = 0.5F;
        public float mainNoiseScaleX = 80.0F;
        public float mainNoiseScaleY = 160.0F;
        public float mainNoiseScaleZ = 80.0F;
        public float baseSize = 8.5F;
        public float stretchY = 12.0F;
        public float biomeDepthWeight = 1.0F;
        public float biomeDepthOffset;
        public float biomeScaleWeight = 1.0F;
        public float biomeScaleOffset;
        public int seaLevel = 63;
        public boolean useCaves = true;
        public boolean useDungeons = true;
        public int dungeonChance = 8;
        public boolean useStrongholds = true;
        public boolean useVillages = true;
        public boolean useMineshafts = true;
        public boolean useTemples = true;
        public boolean useMonuments = true;
        public boolean useMansions = true;
        public boolean useRavines = true;
        public boolean useWaterLakes = true;
        public int waterLakeChance = 4;
        public boolean useLavaLakes = true;
        public int lavaLakeChance = 80;
        public boolean useLavaOceans;
        public int fixedBiome = -1;
        public int biomeSize = 4;
        public int riverSize = 4;
        public int dirtSize = 33;
        public int dirtCount = 10;
        public int dirtMinHeight;
        public int dirtMaxHeight = 256;
        public int gravelSize = 33;
        public int gravelCount = 8;
        public int gravelMinHeight;
        public int gravelMaxHeight = 256;
        public int graniteSize = 33;
        public int graniteCount = 10;
        public int graniteMinHeight;
        public int graniteMaxHeight = 80;
        public int dioriteSize = 33;
        public int dioriteCount = 10;
        public int dioriteMinHeight;
        public int dioriteMaxHeight = 80;
        public int andesiteSize = 33;
        public int andesiteCount = 10;
        public int andesiteMinHeight;
        public int andesiteMaxHeight = 80;
        public int coalSize = 17;
        public int coalCount = 20;
        public int coalMinHeight;
        public int coalMaxHeight = 128;
        public int ironSize = 9;
        public int ironCount = 20;
        public int ironMinHeight;
        public int ironMaxHeight = 64;
        public int goldSize = 9;
        public int goldCount = 2;
        public int goldMinHeight;
        public int goldMaxHeight = 32;
        public int redstoneSize = 8;
        public int redstoneCount = 8;
        public int redstoneMinHeight;
        public int redstoneMaxHeight = 16;
        public int diamondSize = 8;
        public int diamondCount = 1;
        public int diamondMinHeight;
        public int diamondMaxHeight = 16;
        public int lapisSize = 7;
        public int lapisCount = 1;
        public int lapisMinHeight = 16;
        public int lapisMaxHeight = 16;

        public static OverworldGeneratorOptions.Builder fromJson(String string) {
            if (string.isEmpty()) {
                return new OverworldGeneratorOptions.Builder();
            }

            try {
                return JsonUtils.fromJson(GSON, string, OverworldGeneratorOptions.Builder.class);
            } catch (Exception exception) {
                return new OverworldGeneratorOptions.Builder();
            }
        }

        @Override
        public String toString() {
            return GSON.toJson(this);
        }

        public Builder() {
            this.reset();
        }

        public void reset() {
            this.coordinateScale = 684.412F;
            this.heightScale = 684.412F;
            this.upperLimitScale = 512.0F;
            this.lowerLimitScale = 512.0F;
            this.depthNoisescaleX = 200.0F;
            this.depthNoiseScaleZ = 200.0F;
            this.depthNoiseScaleExponent = 0.5F;
            this.mainNoiseScaleX = 80.0F;
            this.mainNoiseScaleY = 160.0F;
            this.mainNoiseScaleZ = 80.0F;
            this.baseSize = 8.5F;
            this.stretchY = 12.0F;
            this.biomeDepthWeight = 1.0F;
            this.biomeDepthOffset = 0.0F;
            this.biomeScaleWeight = 1.0F;
            this.biomeScaleOffset = 0.0F;
            this.seaLevel = 63;
            this.useCaves = true;
            this.useDungeons = true;
            this.dungeonChance = 8;
            this.useStrongholds = true;
            this.useVillages = true;
            this.useMineshafts = true;
            this.useTemples = true;
            this.useMonuments = true;
            this.useMansions = true;
            this.useRavines = true;
            this.useWaterLakes = true;
            this.waterLakeChance = 4;
            this.useLavaLakes = true;
            this.lavaLakeChance = 80;
            this.useLavaOceans = false;
            this.fixedBiome = -1;
            this.biomeSize = 4;
            this.riverSize = 4;
            this.dirtSize = 33;
            this.dirtCount = 10;
            this.dirtMinHeight = 0;
            this.dirtMaxHeight = 256;
            this.gravelSize = 33;
            this.gravelCount = 8;
            this.gravelMinHeight = 0;
            this.gravelMaxHeight = 256;
            this.graniteSize = 33;
            this.graniteCount = 10;
            this.graniteMinHeight = 0;
            this.graniteMaxHeight = 80;
            this.dioriteSize = 33;
            this.dioriteCount = 10;
            this.dioriteMinHeight = 0;
            this.dioriteMaxHeight = 80;
            this.andesiteSize = 33;
            this.andesiteCount = 10;
            this.andesiteMinHeight = 0;
            this.andesiteMaxHeight = 80;
            this.coalSize = 17;
            this.coalCount = 20;
            this.coalMinHeight = 0;
            this.coalMaxHeight = 128;
            this.ironSize = 9;
            this.ironCount = 20;
            this.ironMinHeight = 0;
            this.ironMaxHeight = 64;
            this.goldSize = 9;
            this.goldCount = 2;
            this.goldMinHeight = 0;
            this.goldMaxHeight = 32;
            this.redstoneSize = 8;
            this.redstoneCount = 8;
            this.redstoneMinHeight = 0;
            this.redstoneMaxHeight = 16;
            this.diamondSize = 8;
            this.diamondCount = 1;
            this.diamondMinHeight = 0;
            this.diamondMaxHeight = 16;
            this.lapisSize = 7;
            this.lapisCount = 1;
            this.lapisMinHeight = 16;
            this.lapisMaxHeight = 16;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }

            if (object != null && this.getClass() == object.getClass()) {
                OverworldGeneratorOptions.Builder builder = (OverworldGeneratorOptions.Builder)object;
                if (this.andesiteCount != builder.andesiteCount) {
                    return false;
                } else if (this.andesiteMaxHeight != builder.andesiteMaxHeight) {
                    return false;
                } else if (this.andesiteMinHeight != builder.andesiteMinHeight) {
                    return false;
                } else if (this.andesiteSize != builder.andesiteSize) {
                    return false;
                } else if (Float.compare(builder.baseSize, this.baseSize) != 0) {
                    return false;
                } else if (Float.compare(builder.biomeDepthOffset, this.biomeDepthOffset) != 0) {
                    return false;
                } else if (Float.compare(builder.biomeDepthWeight, this.biomeDepthWeight) != 0) {
                    return false;
                } else if (Float.compare(builder.biomeScaleOffset, this.biomeScaleOffset) != 0) {
                    return false;
                } else if (Float.compare(builder.biomeScaleWeight, this.biomeScaleWeight) != 0) {
                    return false;
                } else if (this.biomeSize != builder.biomeSize) {
                    return false;
                } else if (this.coalCount != builder.coalCount) {
                    return false;
                } else if (this.coalMaxHeight != builder.coalMaxHeight) {
                    return false;
                } else if (this.coalMinHeight != builder.coalMinHeight) {
                    return false;
                } else if (this.coalSize != builder.coalSize) {
                    return false;
                } else if (Float.compare(builder.coordinateScale, this.coordinateScale) != 0) {
                    return false;
                } else if (Float.compare(builder.depthNoiseScaleExponent, this.depthNoiseScaleExponent) != 0) {
                    return false;
                } else if (Float.compare(builder.depthNoisescaleX, this.depthNoisescaleX) != 0) {
                    return false;
                } else if (Float.compare(builder.depthNoiseScaleZ, this.depthNoiseScaleZ) != 0) {
                    return false;
                } else if (this.diamondCount != builder.diamondCount) {
                    return false;
                } else if (this.diamondMaxHeight != builder.diamondMaxHeight) {
                    return false;
                } else if (this.diamondMinHeight != builder.diamondMinHeight) {
                    return false;
                } else if (this.diamondSize != builder.diamondSize) {
                    return false;
                } else if (this.dioriteCount != builder.dioriteCount) {
                    return false;
                } else if (this.dioriteMaxHeight != builder.dioriteMaxHeight) {
                    return false;
                } else if (this.dioriteMinHeight != builder.dioriteMinHeight) {
                    return false;
                } else if (this.dioriteSize != builder.dioriteSize) {
                    return false;
                } else if (this.dirtCount != builder.dirtCount) {
                    return false;
                } else if (this.dirtMaxHeight != builder.dirtMaxHeight) {
                    return false;
                } else if (this.dirtMinHeight != builder.dirtMinHeight) {
                    return false;
                } else if (this.dirtSize != builder.dirtSize) {
                    return false;
                } else if (this.dungeonChance != builder.dungeonChance) {
                    return false;
                } else if (this.fixedBiome != builder.fixedBiome) {
                    return false;
                } else if (this.goldCount != builder.goldCount) {
                    return false;
                } else if (this.goldMaxHeight != builder.goldMaxHeight) {
                    return false;
                } else if (this.goldMinHeight != builder.goldMinHeight) {
                    return false;
                } else if (this.goldSize != builder.goldSize) {
                    return false;
                } else if (this.graniteCount != builder.graniteCount) {
                    return false;
                } else if (this.graniteMaxHeight != builder.graniteMaxHeight) {
                    return false;
                } else if (this.graniteMinHeight != builder.graniteMinHeight) {
                    return false;
                } else if (this.graniteSize != builder.graniteSize) {
                    return false;
                } else if (this.gravelCount != builder.gravelCount) {
                    return false;
                } else if (this.gravelMaxHeight != builder.gravelMaxHeight) {
                    return false;
                } else if (this.gravelMinHeight != builder.gravelMinHeight) {
                    return false;
                } else if (this.gravelSize != builder.gravelSize) {
                    return false;
                } else if (Float.compare(builder.heightScale, this.heightScale) != 0) {
                    return false;
                } else if (this.ironCount != builder.ironCount) {
                    return false;
                } else if (this.ironMaxHeight != builder.ironMaxHeight) {
                    return false;
                } else if (this.ironMinHeight != builder.ironMinHeight) {
                    return false;
                } else if (this.ironSize != builder.ironSize) {
                    return false;
                } else if (this.lapisMinHeight != builder.lapisMinHeight) {
                    return false;
                } else if (this.lapisCount != builder.lapisCount) {
                    return false;
                } else if (this.lapisSize != builder.lapisSize) {
                    return false;
                } else if (this.lapisMaxHeight != builder.lapisMaxHeight) {
                    return false;
                } else if (this.lavaLakeChance != builder.lavaLakeChance) {
                    return false;
                } else if (Float.compare(builder.lowerLimitScale, this.lowerLimitScale) != 0) {
                    return false;
                } else if (Float.compare(builder.mainNoiseScaleX, this.mainNoiseScaleX) != 0) {
                    return false;
                } else if (Float.compare(builder.mainNoiseScaleY, this.mainNoiseScaleY) != 0) {
                    return false;
                } else if (Float.compare(builder.mainNoiseScaleZ, this.mainNoiseScaleZ) != 0) {
                    return false;
                } else if (this.redstoneCount != builder.redstoneCount) {
                    return false;
                } else if (this.redstoneMaxHeight != builder.redstoneMaxHeight) {
                    return false;
                } else if (this.redstoneMinHeight != builder.redstoneMinHeight) {
                    return false;
                } else if (this.redstoneSize != builder.redstoneSize) {
                    return false;
                } else if (this.riverSize != builder.riverSize) {
                    return false;
                } else if (this.seaLevel != builder.seaLevel) {
                    return false;
                } else if (Float.compare(builder.stretchY, this.stretchY) != 0) {
                    return false;
                } else if (Float.compare(builder.upperLimitScale, this.upperLimitScale) != 0) {
                    return false;
                } else if (this.useCaves != builder.useCaves) {
                    return false;
                } else if (this.useDungeons != builder.useDungeons) {
                    return false;
                } else if (this.useLavaLakes != builder.useLavaLakes) {
                    return false;
                } else if (this.useLavaOceans != builder.useLavaOceans) {
                    return false;
                } else if (this.useMineshafts != builder.useMineshafts) {
                    return false;
                } else if (this.useRavines != builder.useRavines) {
                    return false;
                } else if (this.useStrongholds != builder.useStrongholds) {
                    return false;
                } else if (this.useTemples != builder.useTemples) {
                    return false;
                } else if (this.useMonuments != builder.useMonuments) {
                    return false;
                } else if (this.useMansions != builder.useMansions) {
                    return false;
                } else if (this.useVillages != builder.useVillages) {
                    return false;
                } else {
                    return this.useWaterLakes != builder.useWaterLakes ? false : this.waterLakeChance == builder.waterLakeChance;
                }
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            int i = this.coordinateScale == 0.0F ? 0 : Float.floatToIntBits(this.coordinateScale);
            i = 31 * i + (this.heightScale == 0.0F ? 0 : Float.floatToIntBits(this.heightScale));
            i = 31 * i + (this.upperLimitScale == 0.0F ? 0 : Float.floatToIntBits(this.upperLimitScale));
            i = 31 * i + (this.lowerLimitScale == 0.0F ? 0 : Float.floatToIntBits(this.lowerLimitScale));
            i = 31 * i + (this.depthNoisescaleX == 0.0F ? 0 : Float.floatToIntBits(this.depthNoisescaleX));
            i = 31 * i + (this.depthNoiseScaleZ == 0.0F ? 0 : Float.floatToIntBits(this.depthNoiseScaleZ));
            i = 31 * i + (this.depthNoiseScaleExponent == 0.0F ? 0 : Float.floatToIntBits(this.depthNoiseScaleExponent));
            i = 31 * i + (this.mainNoiseScaleX == 0.0F ? 0 : Float.floatToIntBits(this.mainNoiseScaleX));
            i = 31 * i + (this.mainNoiseScaleY == 0.0F ? 0 : Float.floatToIntBits(this.mainNoiseScaleY));
            i = 31 * i + (this.mainNoiseScaleZ == 0.0F ? 0 : Float.floatToIntBits(this.mainNoiseScaleZ));
            i = 31 * i + (this.baseSize == 0.0F ? 0 : Float.floatToIntBits(this.baseSize));
            i = 31 * i + (this.stretchY == 0.0F ? 0 : Float.floatToIntBits(this.stretchY));
            i = 31 * i + (this.biomeDepthWeight == 0.0F ? 0 : Float.floatToIntBits(this.biomeDepthWeight));
            i = 31 * i + (this.biomeDepthOffset == 0.0F ? 0 : Float.floatToIntBits(this.biomeDepthOffset));
            i = 31 * i + (this.biomeScaleWeight == 0.0F ? 0 : Float.floatToIntBits(this.biomeScaleWeight));
            i = 31 * i + (this.biomeScaleOffset == 0.0F ? 0 : Float.floatToIntBits(this.biomeScaleOffset));
            i = 31 * i + this.seaLevel;
            i = 31 * i + (this.useCaves ? 1 : 0);
            i = 31 * i + (this.useDungeons ? 1 : 0);
            i = 31 * i + this.dungeonChance;
            i = 31 * i + (this.useStrongholds ? 1 : 0);
            i = 31 * i + (this.useVillages ? 1 : 0);
            i = 31 * i + (this.useMineshafts ? 1 : 0);
            i = 31 * i + (this.useTemples ? 1 : 0);
            i = 31 * i + (this.useMonuments ? 1 : 0);
            i = 31 * i + (this.useMansions ? 1 : 0);
            i = 31 * i + (this.useRavines ? 1 : 0);
            i = 31 * i + (this.useWaterLakes ? 1 : 0);
            i = 31 * i + this.waterLakeChance;
            i = 31 * i + (this.useLavaLakes ? 1 : 0);
            i = 31 * i + this.lavaLakeChance;
            i = 31 * i + (this.useLavaOceans ? 1 : 0);
            i = 31 * i + this.fixedBiome;
            i = 31 * i + this.biomeSize;
            i = 31 * i + this.riverSize;
            i = 31 * i + this.dirtSize;
            i = 31 * i + this.dirtCount;
            i = 31 * i + this.dirtMinHeight;
            i = 31 * i + this.dirtMaxHeight;
            i = 31 * i + this.gravelSize;
            i = 31 * i + this.gravelCount;
            i = 31 * i + this.gravelMinHeight;
            i = 31 * i + this.gravelMaxHeight;
            i = 31 * i + this.graniteSize;
            i = 31 * i + this.graniteCount;
            i = 31 * i + this.graniteMinHeight;
            i = 31 * i + this.graniteMaxHeight;
            i = 31 * i + this.dioriteSize;
            i = 31 * i + this.dioriteCount;
            i = 31 * i + this.dioriteMinHeight;
            i = 31 * i + this.dioriteMaxHeight;
            i = 31 * i + this.andesiteSize;
            i = 31 * i + this.andesiteCount;
            i = 31 * i + this.andesiteMinHeight;
            i = 31 * i + this.andesiteMaxHeight;
            i = 31 * i + this.coalSize;
            i = 31 * i + this.coalCount;
            i = 31 * i + this.coalMinHeight;
            i = 31 * i + this.coalMaxHeight;
            i = 31 * i + this.ironSize;
            i = 31 * i + this.ironCount;
            i = 31 * i + this.ironMinHeight;
            i = 31 * i + this.ironMaxHeight;
            i = 31 * i + this.goldSize;
            i = 31 * i + this.goldCount;
            i = 31 * i + this.goldMinHeight;
            i = 31 * i + this.goldMaxHeight;
            i = 31 * i + this.redstoneSize;
            i = 31 * i + this.redstoneCount;
            i = 31 * i + this.redstoneMinHeight;
            i = 31 * i + this.redstoneMaxHeight;
            i = 31 * i + this.diamondSize;
            i = 31 * i + this.diamondCount;
            i = 31 * i + this.diamondMinHeight;
            i = 31 * i + this.diamondMaxHeight;
            i = 31 * i + this.lapisSize;
            i = 31 * i + this.lapisCount;
            i = 31 * i + this.lapisMinHeight;
            return 31 * i + this.lapisMaxHeight;
        }

        public OverworldGeneratorOptions build() {
            return new OverworldGeneratorOptions(this);
        }
    }

    public static class Serializer implements JsonDeserializer<OverworldGeneratorOptions.Builder>, JsonSerializer<OverworldGeneratorOptions.Builder> {
        public OverworldGeneratorOptions.Builder deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = jsonElement.getAsJsonObject();
            OverworldGeneratorOptions.Builder builder = new OverworldGeneratorOptions.Builder();

            try {
                builder.coordinateScale = JsonUtils.getFloatOrDefault(jsonObject, "coordinateScale", builder.coordinateScale);
                builder.heightScale = JsonUtils.getFloatOrDefault(jsonObject, "heightScale", builder.heightScale);
                builder.lowerLimitScale = JsonUtils.getFloatOrDefault(jsonObject, "lowerLimitScale", builder.lowerLimitScale);
                builder.upperLimitScale = JsonUtils.getFloatOrDefault(jsonObject, "upperLimitScale", builder.upperLimitScale);
                builder.depthNoisescaleX = JsonUtils.getFloatOrDefault(jsonObject, "depthNoiseScaleX", builder.depthNoisescaleX);
                builder.depthNoiseScaleZ = JsonUtils.getFloatOrDefault(jsonObject, "depthNoiseScaleZ", builder.depthNoiseScaleZ);
                builder.depthNoiseScaleExponent = JsonUtils.getFloatOrDefault(jsonObject, "depthNoiseScaleExponent", builder.depthNoiseScaleExponent);
                builder.mainNoiseScaleX = JsonUtils.getFloatOrDefault(jsonObject, "mainNoiseScaleX", builder.mainNoiseScaleX);
                builder.mainNoiseScaleY = JsonUtils.getFloatOrDefault(jsonObject, "mainNoiseScaleY", builder.mainNoiseScaleY);
                builder.mainNoiseScaleZ = JsonUtils.getFloatOrDefault(jsonObject, "mainNoiseScaleZ", builder.mainNoiseScaleZ);
                builder.baseSize = JsonUtils.getFloatOrDefault(jsonObject, "baseSize", builder.baseSize);
                builder.stretchY = JsonUtils.getFloatOrDefault(jsonObject, "stretchY", builder.stretchY);
                builder.biomeDepthWeight = JsonUtils.getFloatOrDefault(jsonObject, "biomeDepthWeight", builder.biomeDepthWeight);
                builder.biomeDepthOffset = JsonUtils.getFloatOrDefault(jsonObject, "biomeDepthOffset", builder.biomeDepthOffset);
                builder.biomeScaleWeight = JsonUtils.getFloatOrDefault(jsonObject, "biomeScaleWeight", builder.biomeScaleWeight);
                builder.biomeScaleOffset = JsonUtils.getFloatOrDefault(jsonObject, "biomeScaleOffset", builder.biomeScaleOffset);
                builder.seaLevel = JsonUtils.getIntegerOrDefault(jsonObject, "seaLevel", builder.seaLevel);
                builder.useCaves = JsonUtils.getBooleanOrDefault(jsonObject, "useCaves", builder.useCaves);
                builder.useDungeons = JsonUtils.getBooleanOrDefault(jsonObject, "useDungeons", builder.useDungeons);
                builder.dungeonChance = JsonUtils.getIntegerOrDefault(jsonObject, "dungeonChance", builder.dungeonChance);
                builder.useStrongholds = JsonUtils.getBooleanOrDefault(jsonObject, "useStrongholds", builder.useStrongholds);
                builder.useVillages = JsonUtils.getBooleanOrDefault(jsonObject, "useVillages", builder.useVillages);
                builder.useMineshafts = JsonUtils.getBooleanOrDefault(jsonObject, "useMineShafts", builder.useMineshafts);
                builder.useTemples = JsonUtils.getBooleanOrDefault(jsonObject, "useTemples", builder.useTemples);
                builder.useMonuments = JsonUtils.getBooleanOrDefault(jsonObject, "useMonuments", builder.useMonuments);
                builder.useMansions = JsonUtils.getBooleanOrDefault(jsonObject, "useMansions", builder.useMansions);
                builder.useRavines = JsonUtils.getBooleanOrDefault(jsonObject, "useRavines", builder.useRavines);
                builder.useWaterLakes = JsonUtils.getBooleanOrDefault(jsonObject, "useWaterLakes", builder.useWaterLakes);
                builder.waterLakeChance = JsonUtils.getIntegerOrDefault(jsonObject, "waterLakeChance", builder.waterLakeChance);
                builder.useLavaLakes = JsonUtils.getBooleanOrDefault(jsonObject, "useLavaLakes", builder.useLavaLakes);
                builder.lavaLakeChance = JsonUtils.getIntegerOrDefault(jsonObject, "lavaLakeChance", builder.lavaLakeChance);
                builder.useLavaOceans = JsonUtils.getBooleanOrDefault(jsonObject, "useLavaOceans", builder.useLavaOceans);
                builder.fixedBiome = JsonUtils.getIntegerOrDefault(jsonObject, "fixedBiome", builder.fixedBiome);
                if (builder.fixedBiome < 38 && builder.fixedBiome >= -1) {
                    if (builder.fixedBiome >= Biome.getId(Biomes.HELL)) {
                        builder.fixedBiome += 2;
                    }
                } else {
                    builder.fixedBiome = -1;
                }

                builder.biomeSize = JsonUtils.getIntegerOrDefault(jsonObject, "biomeSize", builder.biomeSize);
                builder.riverSize = JsonUtils.getIntegerOrDefault(jsonObject, "riverSize", builder.riverSize);
                builder.dirtSize = JsonUtils.getIntegerOrDefault(jsonObject, "dirtSize", builder.dirtSize);
                builder.dirtCount = JsonUtils.getIntegerOrDefault(jsonObject, "dirtCount", builder.dirtCount);
                builder.dirtMinHeight = JsonUtils.getIntegerOrDefault(jsonObject, "dirtMinHeight", builder.dirtMinHeight);
                builder.dirtMaxHeight = JsonUtils.getIntegerOrDefault(jsonObject, "dirtMaxHeight", builder.dirtMaxHeight);
                builder.gravelSize = JsonUtils.getIntegerOrDefault(jsonObject, "gravelSize", builder.gravelSize);
                builder.gravelCount = JsonUtils.getIntegerOrDefault(jsonObject, "gravelCount", builder.gravelCount);
                builder.gravelMinHeight = JsonUtils.getIntegerOrDefault(jsonObject, "gravelMinHeight", builder.gravelMinHeight);
                builder.gravelMaxHeight = JsonUtils.getIntegerOrDefault(jsonObject, "gravelMaxHeight", builder.gravelMaxHeight);
                builder.graniteSize = JsonUtils.getIntegerOrDefault(jsonObject, "graniteSize", builder.graniteSize);
                builder.graniteCount = JsonUtils.getIntegerOrDefault(jsonObject, "graniteCount", builder.graniteCount);
                builder.graniteMinHeight = JsonUtils.getIntegerOrDefault(jsonObject, "graniteMinHeight", builder.graniteMinHeight);
                builder.graniteMaxHeight = JsonUtils.getIntegerOrDefault(jsonObject, "graniteMaxHeight", builder.graniteMaxHeight);
                builder.dioriteSize = JsonUtils.getIntegerOrDefault(jsonObject, "dioriteSize", builder.dioriteSize);
                builder.dioriteCount = JsonUtils.getIntegerOrDefault(jsonObject, "dioriteCount", builder.dioriteCount);
                builder.dioriteMinHeight = JsonUtils.getIntegerOrDefault(jsonObject, "dioriteMinHeight", builder.dioriteMinHeight);
                builder.dioriteMaxHeight = JsonUtils.getIntegerOrDefault(jsonObject, "dioriteMaxHeight", builder.dioriteMaxHeight);
                builder.andesiteSize = JsonUtils.getIntegerOrDefault(jsonObject, "andesiteSize", builder.andesiteSize);
                builder.andesiteCount = JsonUtils.getIntegerOrDefault(jsonObject, "andesiteCount", builder.andesiteCount);
                builder.andesiteMinHeight = JsonUtils.getIntegerOrDefault(jsonObject, "andesiteMinHeight", builder.andesiteMinHeight);
                builder.andesiteMaxHeight = JsonUtils.getIntegerOrDefault(jsonObject, "andesiteMaxHeight", builder.andesiteMaxHeight);
                builder.coalSize = JsonUtils.getIntegerOrDefault(jsonObject, "coalSize", builder.coalSize);
                builder.coalCount = JsonUtils.getIntegerOrDefault(jsonObject, "coalCount", builder.coalCount);
                builder.coalMinHeight = JsonUtils.getIntegerOrDefault(jsonObject, "coalMinHeight", builder.coalMinHeight);
                builder.coalMaxHeight = JsonUtils.getIntegerOrDefault(jsonObject, "coalMaxHeight", builder.coalMaxHeight);
                builder.ironSize = JsonUtils.getIntegerOrDefault(jsonObject, "ironSize", builder.ironSize);
                builder.ironCount = JsonUtils.getIntegerOrDefault(jsonObject, "ironCount", builder.ironCount);
                builder.ironMinHeight = JsonUtils.getIntegerOrDefault(jsonObject, "ironMinHeight", builder.ironMinHeight);
                builder.ironMaxHeight = JsonUtils.getIntegerOrDefault(jsonObject, "ironMaxHeight", builder.ironMaxHeight);
                builder.goldSize = JsonUtils.getIntegerOrDefault(jsonObject, "goldSize", builder.goldSize);
                builder.goldCount = JsonUtils.getIntegerOrDefault(jsonObject, "goldCount", builder.goldCount);
                builder.goldMinHeight = JsonUtils.getIntegerOrDefault(jsonObject, "goldMinHeight", builder.goldMinHeight);
                builder.goldMaxHeight = JsonUtils.getIntegerOrDefault(jsonObject, "goldMaxHeight", builder.goldMaxHeight);
                builder.redstoneSize = JsonUtils.getIntegerOrDefault(jsonObject, "redstoneSize", builder.redstoneSize);
                builder.redstoneCount = JsonUtils.getIntegerOrDefault(jsonObject, "redstoneCount", builder.redstoneCount);
                builder.redstoneMinHeight = JsonUtils.getIntegerOrDefault(jsonObject, "redstoneMinHeight", builder.redstoneMinHeight);
                builder.redstoneMaxHeight = JsonUtils.getIntegerOrDefault(jsonObject, "redstoneMaxHeight", builder.redstoneMaxHeight);
                builder.diamondSize = JsonUtils.getIntegerOrDefault(jsonObject, "diamondSize", builder.diamondSize);
                builder.diamondCount = JsonUtils.getIntegerOrDefault(jsonObject, "diamondCount", builder.diamondCount);
                builder.diamondMinHeight = JsonUtils.getIntegerOrDefault(jsonObject, "diamondMinHeight", builder.diamondMinHeight);
                builder.diamondMaxHeight = JsonUtils.getIntegerOrDefault(jsonObject, "diamondMaxHeight", builder.diamondMaxHeight);
                builder.lapisSize = JsonUtils.getIntegerOrDefault(jsonObject, "lapisSize", builder.lapisSize);
                builder.lapisCount = JsonUtils.getIntegerOrDefault(jsonObject, "lapisCount", builder.lapisCount);
                builder.lapisMinHeight = JsonUtils.getIntegerOrDefault(jsonObject, "lapisCenterHeight", builder.lapisMinHeight);
                builder.lapisMaxHeight = JsonUtils.getIntegerOrDefault(jsonObject, "lapisSpread", builder.lapisMaxHeight);
            } catch (Exception var7) {
            }

            return builder;
        }

        public JsonElement serialize(OverworldGeneratorOptions.Builder builder, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("coordinateScale", builder.coordinateScale);
            jsonObject.addProperty("heightScale", builder.heightScale);
            jsonObject.addProperty("lowerLimitScale", builder.lowerLimitScale);
            jsonObject.addProperty("upperLimitScale", builder.upperLimitScale);
            jsonObject.addProperty("depthNoiseScaleX", builder.depthNoisescaleX);
            jsonObject.addProperty("depthNoiseScaleZ", builder.depthNoiseScaleZ);
            jsonObject.addProperty("depthNoiseScaleExponent", builder.depthNoiseScaleExponent);
            jsonObject.addProperty("mainNoiseScaleX", builder.mainNoiseScaleX);
            jsonObject.addProperty("mainNoiseScaleY", builder.mainNoiseScaleY);
            jsonObject.addProperty("mainNoiseScaleZ", builder.mainNoiseScaleZ);
            jsonObject.addProperty("baseSize", builder.baseSize);
            jsonObject.addProperty("stretchY", builder.stretchY);
            jsonObject.addProperty("biomeDepthWeight", builder.biomeDepthWeight);
            jsonObject.addProperty("biomeDepthOffset", builder.biomeDepthOffset);
            jsonObject.addProperty("biomeScaleWeight", builder.biomeScaleWeight);
            jsonObject.addProperty("biomeScaleOffset", builder.biomeScaleOffset);
            jsonObject.addProperty("seaLevel", builder.seaLevel);
            jsonObject.addProperty("useCaves", builder.useCaves);
            jsonObject.addProperty("useDungeons", builder.useDungeons);
            jsonObject.addProperty("dungeonChance", builder.dungeonChance);
            jsonObject.addProperty("useStrongholds", builder.useStrongholds);
            jsonObject.addProperty("useVillages", builder.useVillages);
            jsonObject.addProperty("useMineShafts", builder.useMineshafts);
            jsonObject.addProperty("useTemples", builder.useTemples);
            jsonObject.addProperty("useMonuments", builder.useMonuments);
            jsonObject.addProperty("useMansions", builder.useMansions);
            jsonObject.addProperty("useRavines", builder.useRavines);
            jsonObject.addProperty("useWaterLakes", builder.useWaterLakes);
            jsonObject.addProperty("waterLakeChance", builder.waterLakeChance);
            jsonObject.addProperty("useLavaLakes", builder.useLavaLakes);
            jsonObject.addProperty("lavaLakeChance", builder.lavaLakeChance);
            jsonObject.addProperty("useLavaOceans", builder.useLavaOceans);
            jsonObject.addProperty("fixedBiome", builder.fixedBiome);
            jsonObject.addProperty("biomeSize", builder.biomeSize);
            jsonObject.addProperty("riverSize", builder.riverSize);
            jsonObject.addProperty("dirtSize", builder.dirtSize);
            jsonObject.addProperty("dirtCount", builder.dirtCount);
            jsonObject.addProperty("dirtMinHeight", builder.dirtMinHeight);
            jsonObject.addProperty("dirtMaxHeight", builder.dirtMaxHeight);
            jsonObject.addProperty("gravelSize", builder.gravelSize);
            jsonObject.addProperty("gravelCount", builder.gravelCount);
            jsonObject.addProperty("gravelMinHeight", builder.gravelMinHeight);
            jsonObject.addProperty("gravelMaxHeight", builder.gravelMaxHeight);
            jsonObject.addProperty("graniteSize", builder.graniteSize);
            jsonObject.addProperty("graniteCount", builder.graniteCount);
            jsonObject.addProperty("graniteMinHeight", builder.graniteMinHeight);
            jsonObject.addProperty("graniteMaxHeight", builder.graniteMaxHeight);
            jsonObject.addProperty("dioriteSize", builder.dioriteSize);
            jsonObject.addProperty("dioriteCount", builder.dioriteCount);
            jsonObject.addProperty("dioriteMinHeight", builder.dioriteMinHeight);
            jsonObject.addProperty("dioriteMaxHeight", builder.dioriteMaxHeight);
            jsonObject.addProperty("andesiteSize", builder.andesiteSize);
            jsonObject.addProperty("andesiteCount", builder.andesiteCount);
            jsonObject.addProperty("andesiteMinHeight", builder.andesiteMinHeight);
            jsonObject.addProperty("andesiteMaxHeight", builder.andesiteMaxHeight);
            jsonObject.addProperty("coalSize", builder.coalSize);
            jsonObject.addProperty("coalCount", builder.coalCount);
            jsonObject.addProperty("coalMinHeight", builder.coalMinHeight);
            jsonObject.addProperty("coalMaxHeight", builder.coalMaxHeight);
            jsonObject.addProperty("ironSize", builder.ironSize);
            jsonObject.addProperty("ironCount", builder.ironCount);
            jsonObject.addProperty("ironMinHeight", builder.ironMinHeight);
            jsonObject.addProperty("ironMaxHeight", builder.ironMaxHeight);
            jsonObject.addProperty("goldSize", builder.goldSize);
            jsonObject.addProperty("goldCount", builder.goldCount);
            jsonObject.addProperty("goldMinHeight", builder.goldMinHeight);
            jsonObject.addProperty("goldMaxHeight", builder.goldMaxHeight);
            jsonObject.addProperty("redstoneSize", builder.redstoneSize);
            jsonObject.addProperty("redstoneCount", builder.redstoneCount);
            jsonObject.addProperty("redstoneMinHeight", builder.redstoneMinHeight);
            jsonObject.addProperty("redstoneMaxHeight", builder.redstoneMaxHeight);
            jsonObject.addProperty("diamondSize", builder.diamondSize);
            jsonObject.addProperty("diamondCount", builder.diamondCount);
            jsonObject.addProperty("diamondMinHeight", builder.diamondMinHeight);
            jsonObject.addProperty("diamondMaxHeight", builder.diamondMaxHeight);
            jsonObject.addProperty("lapisSize", builder.lapisSize);
            jsonObject.addProperty("lapisCount", builder.lapisCount);
            jsonObject.addProperty("lapisCenterHeight", builder.lapisMinHeight);
            jsonObject.addProperty("lapisSpread", builder.lapisMaxHeight);
            return jsonObject;
        }
    }
}

