package net.minecraft.world.biome;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.unmapped.C_75836281;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.structure.MineshaftConfiguration;
import net.minecraft.world.gen.structure.MineshaftStructure;
import net.minecraft.world.gen.surface.SurfaceBuilder;

public final class SwampHillsBiome extends Biome {
    protected SwampHillsBiome() {
        super(
            new Biome.Builder()
                .m_93942393(SurfaceBuilder.SWAMP, SurfaceBuilder.f_77141475)
                .setPrecipitation(Biome.Precipitation.RAIN)
                .setBiomeCategory(Biome.BiomeCategory.SWAMP)
                .setDepth(-0.1F)
                .setScale(0.3F)
                .setTemperature(0.8F)
                .setDownfall(0.9F)
                .setWaterColor(6388580)
                .setWaterFogColor(2302743)
                .setParent("swamp")
        );
        this.addStructure(Feature.MINESHAFT, new MineshaftConfiguration(0.004, MineshaftStructure.Variant.NORMAL));
        C_75836281.m_99284797(this);
        C_75836281.m_97074534(this);
        C_75836281.m_37302838(this);
        C_75836281.m_47237374(this);
        C_75836281.m_89035766(this);
        C_75836281.m_60936817(this);
        C_75836281.m_76924892(this);
        C_75836281.m_93155970(this);
        C_75836281.m_33546810(this);
        C_75836281.m_76282860(this);
        C_75836281.m_27280983(this);
        C_75836281.m_26107003(this);
        C_75836281.m_94087060(this);
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.SHEEP, 12, 4, 4));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.PIG, 10, 4, 4));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.CHICKEN, 10, 4, 4));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.COW, 8, 4, 4));
        this.addSpawnEntry(MobCategory.AMBIENT, new Biome.SpawnEntry(EntityType.BAT, 10, 8, 8));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.SPIDER, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ZOMBIE, 95, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ZOMBIE_VILLAGER, 5, 1, 1));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.SKELETON, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.CREEPER, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.SLIME, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ENDERMAN, 10, 1, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.WITCH, 5, 1, 1));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.SLIME, 1, 1, 1));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getGrassColor(BlockPos blockPos) {
        double d = FOLIAGE_NOISE.getValue(blockPos.getX() * 0.0225, blockPos.getZ() * 0.0225);
        return d < -0.1 ? 5011004 : 6975545;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getFoliageColor(BlockPos blockPos) {
        return 6975545;
    }
}

