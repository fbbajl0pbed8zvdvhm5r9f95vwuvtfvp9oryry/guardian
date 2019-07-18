package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.unmapped.C_5886288;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.noise.PerlinSimplexNoise;
import net.minecraft.world.gen.structure.MineshaftConfiguration;
import net.minecraft.world.gen.structure.MineshaftStructure;
import net.minecraft.world.gen.structure.OceanRuinConfiguration;
import net.minecraft.world.gen.structure.OceanRuinStructure;
import net.minecraft.world.gen.structure.ShipwreckConfiguration;
import net.minecraft.world.gen.surface.SurfaceBuilder;

public class DeepFrozenOceanBiome extends Biome {
    protected static final PerlinSimplexNoise FROZEN_TEMPERATURE_NOISE = new PerlinSimplexNoise(new Random(3456L), 3);

    public DeepFrozenOceanBiome() {
        super(
            new Biome.Builder()
                .m_6265081(SurfaceBuilder.f_5502787, SurfaceBuilder.f_9995706)
                .setPrecipitation(Biome.Precipitation.RAIN)
                .setBiomeCategory(Biome.BiomeCategory.OCEAN)
                .setDepth(-1.8F)
                .setScale(0.1F)
                .setTemperature(0.5F)
                .setDownfall(0.5F)
                .setWaterColor(3750089)
                .setWaterFogColor(329011)
                .setParent(null)
        );
        this.addStructure(Feature.OCEAN_RUIN, new OceanRuinConfiguration(OceanRuinStructure.Type.COLD, 0.3F, 0.9F));
        this.addStructure(Feature.OCEAN_MONUMENT, Configuration.NONE);
        this.addStructure(Feature.MINESHAFT, new MineshaftConfiguration(0.004, MineshaftStructure.Variant.NORMAL));
        this.addStructure(Feature.SHIPWRECK, new ShipwreckConfiguration(false));
        C_5886288.m_3047353(this);
        C_5886288.m_2771005(this);
        C_5886288.m_8843547(this);
        C_5886288.m_5039013(this);
        C_5886288.m_4258068(this);
        C_5886288.m_6038291(this);
        C_5886288.m_6260185(this);
        C_5886288.m_8708711(this);
        C_5886288.m_0424815(this);
        C_5886288.m_9185337(this);
        C_5886288.m_4178229(this);
        C_5886288.m_1217114(this);
        C_5886288.m_9333235(this);
        C_5886288.m_1859333(this);
        C_5886288.m_9860673(this);
        C_5886288.m_9392421(this);
        this.addSpawnEntry(MobCategory.WATER_CREATURE, new Biome.SpawnEntry(EntityType.SQUID, 1, 1, 4));
        this.addSpawnEntry(MobCategory.WATER_CREATURE, new Biome.SpawnEntry(EntityType.SALMON, 15, 1, 5));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.POLAR_BEAR, 1, 1, 2));
        this.addSpawnEntry(MobCategory.AMBIENT, new Biome.SpawnEntry(EntityType.BAT, 10, 8, 8));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.SPIDER, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ZOMBIE, 95, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.DROWNED, 5, 1, 1));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ZOMBIE_VILLAGER, 5, 1, 1));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.SKELETON, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.CREEPER, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.SLIME, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ENDERMAN, 10, 1, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.WITCH, 5, 1, 1));
    }

    @Override
    protected float getTemperature(BlockPos blockPos) {
        float f = this.getTemperature();
        double d = FROZEN_TEMPERATURE_NOISE.getValue(blockPos.getX() * 0.05, blockPos.getZ() * 0.05);
        double e = FOLIAGE_NOISE.getValue(blockPos.getX() * 0.2, blockPos.getZ() * 0.2);
        double g = d + e;
        if (g < 0.3) {
            double h = FOLIAGE_NOISE.getValue(blockPos.getX() * 0.09, blockPos.getZ() * 0.09);
            if (h < 0.8) {
                f = 0.2F;
            }
        }

        if (blockPos.getY() > 64) {
            float i = (float)(TEMPERATURE_NOISE.getValue(blockPos.getX() / 8.0F, blockPos.getZ() / 8.0F) * 4.0);
            return f - (i + blockPos.getY() - 64.0F) * 0.05F / 30.0F;
        } else {
            return f;
        }
    }
}

