package net.minecraft.world.dimension;

import java.util.OptionalLong;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registerable;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.sound.MusicType;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.intprovider.ConstantIntProvider;
import net.minecraft.util.math.intprovider.UniformIntProvider;
import net.minecraft.world.attribute.AmbientSounds;
import net.minecraft.world.attribute.BackgroundMusic;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.biome.OverworldBiomeCreator;

public class DimensionTypeRegistrar {
    public static void bootstrap(Registerable<DimensionType> dimensionTypeRegisterable) {
        EnvironmentAttributeMap environmentAttributeMap = EnvironmentAttributeMap.builder()
            .with(EnvironmentAttributes.FOG_COLOR_VISUAL, -4138753)
            .with(EnvironmentAttributes.SKY_COLOR_VISUAL, OverworldBiomeCreator.getSkyColor(0.8F))
            .with(EnvironmentAttributes.CLOUD_COLOR_VISUAL, ColorHelper.getWhite(0.8F))
            .with(EnvironmentAttributes.CLOUD_HEIGHT_VISUAL, 192.33F)
            .with(EnvironmentAttributes.BACKGROUND_MUSIC_AUDIO, BackgroundMusic.DEFAULT)
            .with(EnvironmentAttributes.BED_RULE_GAMEPLAY, BedRule.OVERWORLD)
            .with(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS_GAMEPLAY, false)
            .with(EnvironmentAttributes.NETHER_PORTAL_SPAWNS_PIGLIN_GAMEPLAY, true)
            .with(EnvironmentAttributes.AMBIENT_SOUNDS_AUDIO, AmbientSounds.CAVE)
            .build();
        dimensionTypeRegisterable.register(
            DimensionTypes.OVERWORLD,
            new DimensionType(
                OptionalLong.empty(),
                true,
                false,
                true,
                1.0,
                -64,
                384,
                384,
                BlockTags.INFINIBURN_OVERWORLD,
                DimensionTypes.OVERWORLD_ID,
                0.0F,
                new DimensionType.MonsterSettings(UniformIntProvider.create(0, 7), 0),
                environmentAttributeMap
            )
        );
        dimensionTypeRegisterable.register(
            DimensionTypes.THE_NETHER,
            new DimensionType(
                OptionalLong.of(18000L),
                false,
                true,
                false,
                8.0,
                0,
                256,
                128,
                BlockTags.INFINIBURN_NETHER,
                DimensionTypes.THE_NETHER_ID,
                0.1F,
                new DimensionType.MonsterSettings(ConstantIntProvider.create(7), 15),
                EnvironmentAttributeMap.builder()
                    .with(EnvironmentAttributes.FOG_START_DISTANCE_VISUAL, 10.0F)
                    .with(EnvironmentAttributes.FOG_END_DISTANCE_VISUAL, 96.0F)
                    .with(EnvironmentAttributes.DEFAULT_DRIPSTONE_PARTICLE_VISUAL, ParticleTypes.DRIPPING_DRIPSTONE_LAVA)
                    .with(EnvironmentAttributes.BED_RULE_GAMEPLAY, BedRule.OTHER_DIMENSION)
                    .with(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS_GAMEPLAY, true)
                    .with(EnvironmentAttributes.WATER_EVAPORATES_GAMEPLAY, true)
                    .with(EnvironmentAttributes.FAST_LAVA_GAMEPLAY, true)
                    .with(EnvironmentAttributes.PIGLINS_ZOMBIFY_GAMEPLAY, false)
                    .with(EnvironmentAttributes.CAN_START_RAID_GAMEPLAY, false)
                    .with(EnvironmentAttributes.SNOW_GOLEM_MELTS_GAMEPLAY, true)
                    .build()
            )
        );
        dimensionTypeRegisterable.register(
            DimensionTypes.THE_END,
            new DimensionType(
                OptionalLong.of(6000L),
                true,
                false,
                false,
                1.0,
                0,
                256,
                256,
                BlockTags.INFINIBURN_END,
                DimensionTypes.THE_END_ID,
                0.25F,
                new DimensionType.MonsterSettings(ConstantIntProvider.create(15), 0),
                EnvironmentAttributeMap.builder()
                    .with(EnvironmentAttributes.FOG_COLOR_VISUAL, -15199464)
                    .with(EnvironmentAttributes.SKY_COLOR_VISUAL, -16777216)
                    .with(EnvironmentAttributes.BACKGROUND_MUSIC_AUDIO, new BackgroundMusic(MusicType.END))
                    .with(EnvironmentAttributes.AMBIENT_SOUNDS_AUDIO, AmbientSounds.CAVE)
                    .with(EnvironmentAttributes.BED_RULE_GAMEPLAY, BedRule.OTHER_DIMENSION)
                    .with(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS_GAMEPLAY, false)
                    .build()
            )
        );
        dimensionTypeRegisterable.register(
            DimensionTypes.OVERWORLD_CAVES,
            new DimensionType(
                OptionalLong.empty(),
                true,
                true,
                true,
                1.0,
                -64,
                384,
                384,
                BlockTags.INFINIBURN_OVERWORLD,
                DimensionTypes.OVERWORLD_ID,
                0.0F,
                new DimensionType.MonsterSettings(UniformIntProvider.create(0, 7), 0),
                environmentAttributeMap
            )
        );
    }
}

