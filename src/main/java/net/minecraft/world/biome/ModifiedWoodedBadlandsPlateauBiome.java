package net.minecraft.world.biome;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.unmapped.C_5886288;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.structure.MineshaftConfiguration;
import net.minecraft.world.gen.structure.MineshaftStructure;
import net.minecraft.world.gen.surface.SurfaceBuilder;

public final class ModifiedWoodedBadlandsPlateauBiome extends Biome {
    public ModifiedWoodedBadlandsPlateauBiome() {
        super(
            new Biome.Builder()
                .m_6265081(SurfaceBuilder.f_1900311, SurfaceBuilder.f_9790035)
                .setPrecipitation(Biome.Precipitation.NONE)
                .setBiomeCategory(Biome.BiomeCategory.BADLANDS)
                .setDepth(0.45F)
                .setScale(0.3F)
                .setTemperature(2.0F)
                .setDownfall(0.0F)
                .setWaterColor(4159204)
                .setWaterFogColor(329011)
                .setParent("wooded_badlands_plateau")
        );
        this.addStructure(Feature.MINESHAFT, new MineshaftConfiguration(0.004, MineshaftStructure.Variant.MESA));
        this.addStructure(Feature.STRONGHOLD, Configuration.NONE);
        C_5886288.m_2466334(this);
        C_5886288.m_2771005(this);
        C_5886288.m_8843547(this);
        C_5886288.m_4258068(this);
        C_5886288.m_6260185(this);
        C_5886288.m_8708711(this);
        C_5886288.m_5403995(this);
        C_5886288.m_0424815(this);
        C_5886288.m_4147943(this);
        C_5886288.m_5108288(this);
        C_5886288.m_9333235(this);
        C_5886288.m_4672061(this);
        C_5886288.m_9860673(this);
        C_5886288.m_9392421(this);
        this.addSpawnEntry(MobCategory.AMBIENT, new Biome.SpawnEntry(EntityType.BAT, 10, 8, 8));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.SPIDER, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ZOMBIE, 95, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ZOMBIE_VILLAGER, 5, 1, 1));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.SKELETON, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.CREEPER, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.SLIME, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ENDERMAN, 10, 1, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.WITCH, 5, 1, 1));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getFoliageColor(BlockPos blockPos) {
        return 10387789;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getGrassColor(BlockPos blockPos) {
        return 9470285;
    }
}

