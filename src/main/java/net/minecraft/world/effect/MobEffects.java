package net.minecraft.world.effect;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class MobEffects {
    private static final int DARKNESS_EFFECT_FACTOR_PADDING_DURATION_TICKS = 22;
    public static final MobEffect MOVEMENT_SPEED;
    public static final MobEffect MOVEMENT_SLOWDOWN;
    public static final MobEffect DIG_SPEED;
    public static final MobEffect DIG_SLOWDOWN;
    public static final MobEffect DAMAGE_BOOST;
    public static final MobEffect HEAL;
    public static final MobEffect HARM;
    public static final MobEffect JUMP;
    public static final MobEffect CONFUSION;
    public static final MobEffect REGENERATION;
    public static final MobEffect DAMAGE_RESISTANCE;
    public static final MobEffect FIRE_RESISTANCE;
    public static final MobEffect WATER_BREATHING;
    public static final MobEffect INVISIBILITY;
    public static final MobEffect BLINDNESS;
    public static final MobEffect NIGHT_VISION;
    public static final MobEffect HUNGER;
    public static final MobEffect WEAKNESS;
    public static final MobEffect POISON;
    public static final MobEffect WITHER;
    public static final MobEffect HEALTH_BOOST;
    public static final MobEffect ABSORPTION;
    public static final MobEffect SATURATION;
    public static final MobEffect GLOWING;
    public static final MobEffect LEVITATION;
    public static final MobEffect LUCK;
    public static final MobEffect UNLUCK;
    public static final MobEffect SLOW_FALLING;
    public static final MobEffect CONDUIT_POWER;
    public static final MobEffect DOLPHINS_GRACE;
    public static final MobEffect BAD_OMEN;
    public static final MobEffect HERO_OF_THE_VILLAGE;
    public static final MobEffect DARKNESS;

    private static MobEffect register(String string, MobEffect mobEffect) {
        return (MobEffect)Registry.register(BuiltInRegistries.MOB_EFFECT, (String)string, mobEffect);
    }

    static {
        MOVEMENT_SPEED = register("speed", (new MobEffect(MobEffectCategory.BENEFICIAL, 3402751)).addAttributeModifier(Attributes.MOVEMENT_SPEED, "91AEAA56-376B-4498-935B-2F7F68070635", 0.20000000298023224, AttributeModifier.Operation.MULTIPLY_TOTAL));
        MOVEMENT_SLOWDOWN = register("slowness", (new MobEffect(MobEffectCategory.HARMFUL, 9154528)).addAttributeModifier(Attributes.MOVEMENT_SPEED, "7107DE5E-7CE8-4030-940E-514C1F160890", -0.15000000596046448, AttributeModifier.Operation.MULTIPLY_TOTAL));
        DIG_SPEED = register("haste", (new MobEffect(MobEffectCategory.BENEFICIAL, 14270531)).addAttributeModifier(Attributes.ATTACK_SPEED, "AF8B6E3F-3328-4C0A-AA36-5BA2BB9DBEF3", 0.10000000149011612, AttributeModifier.Operation.MULTIPLY_TOTAL));
        DIG_SLOWDOWN = register("mining_fatigue", (new MobEffect(MobEffectCategory.HARMFUL, 4866583)).addAttributeModifier(Attributes.ATTACK_SPEED, "55FCED67-E92A-486E-9800-B47F202C4386", -0.10000000149011612, AttributeModifier.Operation.MULTIPLY_TOTAL));
        DAMAGE_BOOST = register("strength", (new MobEffect(MobEffectCategory.BENEFICIAL, 16762624)).addAttributeModifier(Attributes.ATTACK_DAMAGE, "648D7064-6A60-4F59-8ABE-C2C23A6DD7A9", 3.0, AttributeModifier.Operation.ADDITION));
        HEAL = register("instant_health", new HealOrHarmMobEffect(MobEffectCategory.BENEFICIAL, 16262179, false));
        HARM = register("instant_damage", new HealOrHarmMobEffect(MobEffectCategory.HARMFUL, 11101546, true));
        JUMP = register("jump_boost", new MobEffect(MobEffectCategory.BENEFICIAL, 16646020));
        CONFUSION = register("nausea", new MobEffect(MobEffectCategory.HARMFUL, 5578058));
        REGENERATION = register("regeneration", new RegenerationMobEffect(MobEffectCategory.BENEFICIAL, 13458603));
        DAMAGE_RESISTANCE = register("resistance", new MobEffect(MobEffectCategory.BENEFICIAL, 9520880));
        FIRE_RESISTANCE = register("fire_resistance", new MobEffect(MobEffectCategory.BENEFICIAL, 16750848));
        WATER_BREATHING = register("water_breathing", new MobEffect(MobEffectCategory.BENEFICIAL, 10017472));
        INVISIBILITY = register("invisibility", new MobEffect(MobEffectCategory.BENEFICIAL, 16185078));
        BLINDNESS = register("blindness", new MobEffect(MobEffectCategory.HARMFUL, 2039587));
        NIGHT_VISION = register("night_vision", new MobEffect(MobEffectCategory.BENEFICIAL, 12779366));
        HUNGER = register("hunger", new HungerMobEffect(MobEffectCategory.HARMFUL, 5797459));
        WEAKNESS = register("weakness", (new MobEffect(MobEffectCategory.HARMFUL, 4738376)).addAttributeModifier(Attributes.ATTACK_DAMAGE, "22653B89-116E-49DC-9B6B-9971489B5BE5", -4.0, AttributeModifier.Operation.ADDITION));
        POISON = register("poison", new PoisonMobEffect(MobEffectCategory.HARMFUL, 8889187));
        WITHER = register("wither", new WitherMobEffect(MobEffectCategory.HARMFUL, 7561558));
        HEALTH_BOOST = register("health_boost", (new MobEffect(MobEffectCategory.BENEFICIAL, 16284963)).addAttributeModifier(Attributes.MAX_HEALTH, "5D6F0BA2-1186-46AC-B896-C61C5CEE99CC", 4.0, AttributeModifier.Operation.ADDITION));
        ABSORPTION = register("absorption", (new AbsorptionMobEffect(MobEffectCategory.BENEFICIAL, 2445989)).addAttributeModifier(Attributes.MAX_ABSORPTION, "EAE29CF0-701E-4ED6-883A-96F798F3DAB5", 4.0, AttributeModifier.Operation.ADDITION));
        SATURATION = register("saturation", new SaturationMobEffect(MobEffectCategory.BENEFICIAL, 16262179));
        GLOWING = register("glowing", new MobEffect(MobEffectCategory.NEUTRAL, 9740385));
        LEVITATION = register("levitation", new MobEffect(MobEffectCategory.HARMFUL, 13565951));
        LUCK = register("luck", (new MobEffect(MobEffectCategory.BENEFICIAL, 5882118)).addAttributeModifier(Attributes.LUCK, "03C3C89D-7037-4B42-869F-B146BCB64D2E", 1.0, AttributeModifier.Operation.ADDITION));
        UNLUCK = register("unluck", (new MobEffect(MobEffectCategory.HARMFUL, 12624973)).addAttributeModifier(Attributes.LUCK, "CC5AF142-2BD2-4215-B636-2605AED11727", -1.0, AttributeModifier.Operation.ADDITION));
        SLOW_FALLING = register("slow_falling", new MobEffect(MobEffectCategory.BENEFICIAL, 15978425));
        CONDUIT_POWER = register("conduit_power", new MobEffect(MobEffectCategory.BENEFICIAL, 1950417));
        DOLPHINS_GRACE = register("dolphins_grace", new MobEffect(MobEffectCategory.BENEFICIAL, 8954814));
        BAD_OMEN = register("bad_omen", new BadOmenMobEffect(MobEffectCategory.NEUTRAL, 745784));
        HERO_OF_THE_VILLAGE = register("hero_of_the_village", new MobEffect(MobEffectCategory.BENEFICIAL, 4521796));
        DARKNESS = register("darkness", (new MobEffect(MobEffectCategory.HARMFUL, 2696993)).setFactorDataFactory(() -> {
            return new MobEffectInstance.FactorData(22);
        }));
    }
}

