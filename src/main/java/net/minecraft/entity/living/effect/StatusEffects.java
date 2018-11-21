package net.minecraft.entity.living.effect;

import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.util.registry.Registry;

public class StatusEffects {
    public static final StatusEffect SPEED = m_74539530(
        1,
        "speed",
        new StatusEffect(false, 8171462)
            .setIcon(0, 0)
            .addModifier(EntityAttributes.MOVEMENT_SPEED, "91AEAA56-376B-4498-935B-2F7F68070635", 0.2F, AttributeModifier.C_61314145.MULTIPLY_TOTAL)
            .setUsable()
    );
    public static final StatusEffect SLOWNESS = m_74539530(
        2,
        "slowness",
        new StatusEffect(true, 5926017)
            .setIcon(1, 0)
            .addModifier(EntityAttributes.MOVEMENT_SPEED, "7107DE5E-7CE8-4030-940E-514C1F160890", -0.15F, AttributeModifier.C_61314145.MULTIPLY_TOTAL)
    );
    public static final StatusEffect HASTE = m_74539530(
        3,
        "haste",
        new StatusEffect(false, 14270531)
            .setIcon(2, 0)
            .setDurationMultiplier(1.5)
            .setUsable()
            .addModifier(EntityAttributes.ATTACK_SPEED, "AF8B6E3F-3328-4C0A-AA36-5BA2BB9DBEF3", 0.1F, AttributeModifier.C_61314145.MULTIPLY_TOTAL)
    );
    public static final StatusEffect MINING_FATIGUE = m_74539530(
        4,
        "mining_fatigue",
        new StatusEffect(true, 4866583)
            .setIcon(3, 0)
            .addModifier(EntityAttributes.ATTACK_SPEED, "55FCED67-E92A-486E-9800-B47F202C4386", -0.1F, AttributeModifier.C_61314145.MULTIPLY_TOTAL)
    );
    public static final StatusEffect STRENGTH = m_74539530(
        5,
        "strength",
        new CombatStatusEffect(false, 9643043, 3.0)
            .setIcon(4, 0)
            .addModifier(EntityAttributes.ATTACK_DAMAGE, "648D7064-6A60-4F59-8ABE-C2C23A6DD7A9", 0.0, AttributeModifier.C_61314145.ADDITION)
            .setUsable()
    );
    public static final StatusEffect INSTANT_HEALTH = m_74539530(6, "instant_health", new InstantStatusEffect(false, 16262179).setUsable());
    public static final StatusEffect INSTANT_DAMAGE = m_74539530(7, "instant_damage", new InstantStatusEffect(true, 4393481).setUsable());
    public static final StatusEffect JUMP_BOOST = m_74539530(8, "jump_boost", new StatusEffect(false, 2293580).setIcon(2, 1).setUsable());
    public static final StatusEffect NAUSEA = m_74539530(9, "nausea", new StatusEffect(true, 5578058).setIcon(3, 1).setDurationMultiplier(0.25));
    public static final StatusEffect REGENERATION = m_74539530(
        10, "regeneration", new StatusEffect(false, 13458603).setIcon(7, 0).setDurationMultiplier(0.25).setUsable()
    );
    public static final StatusEffect RESISTANCE = m_74539530(11, "resistance", new StatusEffect(false, 10044730).setIcon(6, 1).setUsable());
    public static final StatusEffect FIRE_RESISTANCE = m_74539530(12, "fire_resistance", new StatusEffect(false, 14981690).setIcon(7, 1).setUsable());
    public static final StatusEffect WATER_BREATHING = m_74539530(13, "water_breathing", new StatusEffect(false, 3035801).setIcon(0, 2).setUsable());
    public static final StatusEffect INVISIBILITY = m_74539530(14, "invisibility", new StatusEffect(false, 8356754).setIcon(0, 1).setUsable());
    public static final StatusEffect BLINDNESS = m_74539530(15, "blindness", new StatusEffect(true, 2039587).setIcon(5, 1).setDurationMultiplier(0.25));
    public static final StatusEffect NIGHT_VISION = m_74539530(16, "night_vision", new StatusEffect(false, 2039713).setIcon(4, 1).setUsable());
    public static final StatusEffect HUNGER = m_74539530(17, "hunger", new StatusEffect(true, 5797459).setIcon(1, 1));
    public static final StatusEffect WEAKNESS = m_74539530(
        18,
        "weakness",
        new CombatStatusEffect(true, 4738376, -4.0)
            .setIcon(5, 0)
            .addModifier(EntityAttributes.ATTACK_DAMAGE, "22653B89-116E-49DC-9B6B-9971489B5BE5", 0.0, AttributeModifier.C_61314145.ADDITION)
    );
    public static final StatusEffect POISON = m_74539530(19, "poison", new StatusEffect(true, 5149489).setIcon(6, 0).setDurationMultiplier(0.25));
    public static final StatusEffect WITHER = m_74539530(20, "wither", new StatusEffect(true, 3484199).setIcon(1, 2).setDurationMultiplier(0.25));
    public static final StatusEffect HEALTH_BOOST = m_74539530(
        21,
        "health_boost",
        new HealthBoostStatusEffect(false, 16284963)
            .setIcon(7, 2)
            .addModifier(EntityAttributes.MAX_HEALTH, "5D6F0BA2-1186-46AC-B896-C61C5CEE99CC", 4.0, AttributeModifier.C_61314145.ADDITION)
            .setUsable()
    );
    public static final StatusEffect ABSORPTION = m_74539530(22, "absorption", new AbsorptionStatusEffect(false, 2445989).setIcon(2, 2).setUsable());
    public static final StatusEffect SATURATION = m_74539530(23, "saturation", new InstantStatusEffect(false, 16262179).setUsable());
    public static final StatusEffect GLOWING = m_74539530(24, "glowing", new StatusEffect(false, 9740385).setIcon(4, 2));
    public static final StatusEffect LEVITATION = m_74539530(25, "levitation", new StatusEffect(true, 13565951).setIcon(3, 2));
    public static final StatusEffect LUCK = m_74539530(
        26,
        "luck",
        new StatusEffect(false, 3381504)
            .setIcon(5, 2)
            .setUsable()
            .addModifier(EntityAttributes.LUCK, "03C3C89D-7037-4B42-869F-B146BCB64D2E", 1.0, AttributeModifier.C_61314145.ADDITION)
    );
    public static final StatusEffect UNLUCK = m_74539530(
        27,
        "unluck",
        new StatusEffect(true, 12624973)
            .setIcon(6, 2)
            .addModifier(EntityAttributes.LUCK, "CC5AF142-2BD2-4215-B636-2605AED11727", -1.0, AttributeModifier.C_61314145.ADDITION)
    );
    public static final StatusEffect SLOW_FALLING = m_74539530(28, "slow_falling", new StatusEffect(false, 16773073).setIcon(8, 0).setUsable());
    public static final StatusEffect CONDUIT_POWER = m_74539530(29, "conduit_power", new StatusEffect(false, 1950417).setIcon(9, 0).setUsable());
    public static final StatusEffect DOLPHINS_GRACE = m_74539530(30, "dolphins_grace", new StatusEffect(false, 8954814).setIcon(10, 0).setUsable());
    public static final StatusEffect BAD_OMEN = m_74539530(31, "bad_omen", new StatusEffect(false, 745784).setIcon(8, 1));

    private static StatusEffect m_74539530(int i, String string, StatusEffect statusEffect) {
        return Registry.register(Registry.STATUS_EFFECT, i, string, statusEffect);
    }
}

