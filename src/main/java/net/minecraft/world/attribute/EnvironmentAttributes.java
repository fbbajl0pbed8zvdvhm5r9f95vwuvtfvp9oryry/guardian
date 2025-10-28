package net.minecraft.world.attribute;

import com.mojang.serialization.Codec;
import java.util.List;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public interface EnvironmentAttributes {
    EnvironmentAttribute<Integer> FOG_COLOR_VISUAL = register(
        "visual/fog_color", EnvironmentAttribute.builder(EnvironmentAttributeTypes.RGB_COLOR).defaultValue(0).interpolated().synced()
    );
    EnvironmentAttribute<Float> FOG_START_DISTANCE_VISUAL = register(
        "visual/fog_start_distance", EnvironmentAttribute.builder(EnvironmentAttributeTypes.FLOAT).defaultValue(0.0F).interpolated().synced()
    );
    EnvironmentAttribute<Float> FOG_END_DISTANCE_VISUAL = register(
        "visual/fog_end_distance",
        EnvironmentAttribute.builder(EnvironmentAttributeTypes.FLOAT)
            .defaultValue(1024.0F)
            .validator(AttributeValidator.NON_NEGATIVE_FLOAT)
            .interpolated()
            .synced()
    );
    EnvironmentAttribute<Float> SKY_FOG_END_DISTANCE_VISUAL = register(
        "visual/sky_fog_end_distance",
        EnvironmentAttribute.builder(EnvironmentAttributeTypes.FLOAT)
            .defaultValue(512.0F)
            .validator(AttributeValidator.NON_NEGATIVE_FLOAT)
            .interpolated()
            .synced()
    );
    EnvironmentAttribute<Float> CLOUD_FOG_END_DISTANCE_VISUAL = register(
        "visual/cloud_fog_end_distance",
        EnvironmentAttribute.builder(EnvironmentAttributeTypes.FLOAT)
            .defaultValue(2048.0F)
            .validator(AttributeValidator.NON_NEGATIVE_FLOAT)
            .interpolated()
            .synced()
    );
    EnvironmentAttribute<Integer> WATER_FOG_COLOR_VISUAL = register(
        "visual/water_fog_color", EnvironmentAttribute.builder(EnvironmentAttributeTypes.RGB_COLOR).defaultValue(-16448205).interpolated().synced()
    );
    EnvironmentAttribute<Float> WATER_FOG_START_DISTANCE_VISUAL = register(
        "visual/water_fog_start_distance", EnvironmentAttribute.builder(EnvironmentAttributeTypes.FLOAT).defaultValue(-8.0F).interpolated().synced()
    );
    EnvironmentAttribute<Float> WATER_FOG_END_DISTANCE_VISUAL = register(
        "visual/water_fog_end_distance",
        EnvironmentAttribute.builder(EnvironmentAttributeTypes.FLOAT)
            .defaultValue(96.0F)
            .validator(AttributeValidator.NON_NEGATIVE_FLOAT)
            .interpolated()
            .synced()
    );
    EnvironmentAttribute<Integer> SKY_COLOR_VISUAL = register(
        "visual/sky_color", EnvironmentAttribute.builder(EnvironmentAttributeTypes.RGB_COLOR).defaultValue(0).interpolated().synced()
    );
    EnvironmentAttribute<Integer> CLOUD_COLOR_VISUAL = register(
        "visual/cloud_color", EnvironmentAttribute.builder(EnvironmentAttributeTypes.ARGB_COLOR).defaultValue(0).interpolated().synced()
    );
    EnvironmentAttribute<Float> CLOUD_HEIGHT_VISUAL = register(
        "visual/cloud_height", EnvironmentAttribute.builder(EnvironmentAttributeTypes.FLOAT).defaultValue(192.33F).interpolated().synced()
    );
    EnvironmentAttribute<ParticleEffect> DEFAULT_DRIPSTONE_PARTICLE_VISUAL = register(
        "visual/default_dripstone_particle",
        EnvironmentAttribute.builder(EnvironmentAttributeTypes.PARTICLE).defaultValue(ParticleTypes.DRIPPING_DRIPSTONE_WATER).synced()
    );
    EnvironmentAttribute<List<AmbientParticle>> AMBIENT_PARTICLES_VISUAL = register(
        "visual/ambient_particles", EnvironmentAttribute.builder(EnvironmentAttributeTypes.AMBIENT_PARTICLES).defaultValue(List.of()).synced()
    );
    EnvironmentAttribute<BackgroundMusic> BACKGROUND_MUSIC_AUDIO = register(
        "audio/background_music", EnvironmentAttribute.builder(EnvironmentAttributeTypes.BACKGROUND_MUSIC).defaultValue(BackgroundMusic.EMPTY).synced()
    );
    EnvironmentAttribute<Float> MUSIC_VOLUME_AUDIO = register(
        "audio/music_volume",
        EnvironmentAttribute.builder(EnvironmentAttributeTypes.FLOAT).defaultValue(1.0F).validator(AttributeValidator.PROBABILITY).synced()
    );
    EnvironmentAttribute<AmbientSounds> AMBIENT_SOUNDS_AUDIO = register(
        "audio/ambient_sounds", EnvironmentAttribute.builder(EnvironmentAttributeTypes.AMBIENT_SOUNDS).defaultValue(AmbientSounds.DEFAULT).synced()
    );
    EnvironmentAttribute<Boolean> CAN_START_RAID_GAMEPLAY = register(
        "gameplay/can_start_raid", EnvironmentAttribute.builder(EnvironmentAttributeTypes.BOOLEAN).defaultValue(true)
    );
    EnvironmentAttribute<Boolean> WATER_EVAPORATES_GAMEPLAY = register(
        "gameplay/water_evaporates", EnvironmentAttribute.builder(EnvironmentAttributeTypes.BOOLEAN).defaultValue(false).synced()
    );
    EnvironmentAttribute<BedRule> BED_RULE_GAMEPLAY = register(
        "gameplay/bed_rule", EnvironmentAttribute.builder(EnvironmentAttributeTypes.BED_RULE).defaultValue(BedRule.OVERWORLD)
    );
    EnvironmentAttribute<Boolean> RESPAWN_ANCHOR_WORKS_GAMEPLAY = register(
        "gameplay/respawn_anchor_works", EnvironmentAttribute.builder(EnvironmentAttributeTypes.BOOLEAN).defaultValue(false)
    );
    EnvironmentAttribute<Boolean> NETHER_PORTAL_SPAWNS_PIGLIN_GAMEPLAY = register(
        "gameplay/nether_portal_spawns_piglin", EnvironmentAttribute.builder(EnvironmentAttributeTypes.BOOLEAN).defaultValue(false)
    );
    EnvironmentAttribute<Boolean> FAST_LAVA_GAMEPLAY = register(
        "gameplay/fast_lava", EnvironmentAttribute.builder(EnvironmentAttributeTypes.BOOLEAN).defaultValue(false).global().synced()
    );
    EnvironmentAttribute<Boolean> INCREASED_FIRE_BURNOUT_GAMEPLAY = register(
        "gameplay/increased_fire_burnout", EnvironmentAttribute.builder(EnvironmentAttributeTypes.BOOLEAN).defaultValue(false)
    );
    EnvironmentAttribute<Boolean> PIGLINS_ZOMBIFY_GAMEPLAY = register(
        "gameplay/piglins_zombify", EnvironmentAttribute.builder(EnvironmentAttributeTypes.BOOLEAN).defaultValue(true).synced()
    );
    EnvironmentAttribute<Boolean> SNOW_GOLEM_MELTS_GAMEPLAY = register(
        "gameplay/snow_golem_melts", EnvironmentAttribute.builder(EnvironmentAttributeTypes.BOOLEAN).defaultValue(false)
    );
    Codec<EnvironmentAttribute<?>> CODEC = Registries.ENVIRONMENTAL_ATTRIBUTE.getCodec();

    static EnvironmentAttribute<?> registerAndGetDefault(Registry<EnvironmentAttribute<?>> registry) {
        return RESPAWN_ANCHOR_WORKS_GAMEPLAY;
    }

    private static <Value> EnvironmentAttribute<Value> register(String path, EnvironmentAttribute.Builder<Value> builder) {
        EnvironmentAttribute<Value> environmentAttribute = builder.build();
        Registry.register(Registries.ENVIRONMENTAL_ATTRIBUTE, Identifier.ofVanilla(path), environmentAttribute);
        return environmentAttribute;
    }
}

