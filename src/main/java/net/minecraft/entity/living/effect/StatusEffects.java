package net.minecraft.entity.living.effect;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.unmapped.C_54359974;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.Difficulty;

public class StatusEffects {
    public static final StatusEffect SPEED = m_74539530(
        1,
        "speed",
        new StatusEffect(C_54359974.BENEFICIAL, 8171462)
            .addModifier(EntityAttributes.MOVEMENT_SPEED, "91AEAA56-376B-4498-935B-2F7F68070635", 0.2F, AttributeModifier.C_61314145.MULTIPLY_TOTAL)
    );
    public static final StatusEffect SLOWNESS = m_74539530(
        2,
        "slowness",
        new StatusEffect(C_54359974.HARMFUL, 5926017)
            .addModifier(EntityAttributes.MOVEMENT_SPEED, "7107DE5E-7CE8-4030-940E-514C1F160890", -0.15F, AttributeModifier.C_61314145.MULTIPLY_TOTAL)
    );
    public static final StatusEffect HASTE = m_74539530(
        3,
        "haste",
        new StatusEffect(C_54359974.BENEFICIAL, 14270531)
            .addModifier(EntityAttributes.ATTACK_SPEED, "AF8B6E3F-3328-4C0A-AA36-5BA2BB9DBEF3", 0.1F, AttributeModifier.C_61314145.MULTIPLY_TOTAL)
    );
    public static final StatusEffect MINING_FATIGUE = m_74539530(
        4,
        "mining_fatigue",
        new StatusEffect(C_54359974.HARMFUL, 4866583)
            .addModifier(EntityAttributes.ATTACK_SPEED, "55FCED67-E92A-486E-9800-B47F202C4386", -0.1F, AttributeModifier.C_61314145.MULTIPLY_TOTAL)
    );
    public static final StatusEffect STRENGTH = m_74539530(
        5,
        "strength",
        new CombatStatusEffect(C_54359974.BENEFICIAL, 9643043, 3.0)
            .addModifier(EntityAttributes.ATTACK_DAMAGE, "648D7064-6A60-4F59-8ABE-C2C23A6DD7A9", 0.0, AttributeModifier.C_61314145.ADDITION)
    );
    public static final StatusEffect INSTANT_HEALTH = m_74539530(6, "instant_health", new InstantStatusEffect(C_54359974.BENEFICIAL, 16262179));
    public static final StatusEffect INSTANT_DAMAGE = m_74539530(7, "instant_damage", new InstantStatusEffect(C_54359974.HARMFUL, 4393481));
    public static final StatusEffect JUMP_BOOST = m_74539530(8, "jump_boost", new StatusEffect(C_54359974.BENEFICIAL, 2293580));
    public static final StatusEffect NAUSEA = m_74539530(9, "nausea", new StatusEffect(C_54359974.HARMFUL, 5578058));
    public static final StatusEffect REGENERATION = m_74539530(10, "regeneration", new StatusEffect(C_54359974.BENEFICIAL, 13458603));
    public static final StatusEffect RESISTANCE = m_74539530(11, "resistance", new StatusEffect(C_54359974.BENEFICIAL, 10044730));
    public static final StatusEffect FIRE_RESISTANCE = m_74539530(12, "fire_resistance", new StatusEffect(C_54359974.BENEFICIAL, 14981690));
    public static final StatusEffect WATER_BREATHING = m_74539530(13, "water_breathing", new StatusEffect(C_54359974.BENEFICIAL, 3035801));
    public static final StatusEffect INVISIBILITY = m_74539530(14, "invisibility", new StatusEffect(C_54359974.BENEFICIAL, 8356754));
    public static final StatusEffect BLINDNESS = m_74539530(15, "blindness", new StatusEffect(C_54359974.HARMFUL, 2039587));
    public static final StatusEffect NIGHT_VISION = m_74539530(16, "night_vision", new StatusEffect(C_54359974.BENEFICIAL, 2039713));
    public static final StatusEffect HUNGER = m_74539530(17, "hunger", new StatusEffect(C_54359974.HARMFUL, 5797459));
    public static final StatusEffect WEAKNESS = m_74539530(
        18,
        "weakness",
        new CombatStatusEffect(C_54359974.HARMFUL, 4738376, -4.0)
            .addModifier(EntityAttributes.ATTACK_DAMAGE, "22653B89-116E-49DC-9B6B-9971489B5BE5", 0.0, AttributeModifier.C_61314145.ADDITION)
    );
    public static final StatusEffect POISON = m_74539530(19, "poison", new StatusEffect(C_54359974.HARMFUL, 5149489));
    public static final StatusEffect WITHER = m_74539530(20, "wither", new StatusEffect(C_54359974.HARMFUL, 3484199));
    public static final StatusEffect HEALTH_BOOST = m_74539530(
        21,
        "health_boost",
        new HealthBoostStatusEffect(C_54359974.BENEFICIAL, 16284963)
            .addModifier(EntityAttributes.MAX_HEALTH, "5D6F0BA2-1186-46AC-B896-C61C5CEE99CC", 4.0, AttributeModifier.C_61314145.ADDITION)
    );
    public static final StatusEffect ABSORPTION = m_74539530(22, "absorption", new AbsorptionStatusEffect(C_54359974.BENEFICIAL, 2445989));
    public static final StatusEffect SATURATION = m_74539530(23, "saturation", new InstantStatusEffect(C_54359974.BENEFICIAL, 16262179));
    public static final StatusEffect GLOWING = m_74539530(24, "glowing", new StatusEffect(C_54359974.NEUTRAL, 9740385));
    public static final StatusEffect LEVITATION = m_74539530(25, "levitation", new StatusEffect(C_54359974.HARMFUL, 13565951));
    public static final StatusEffect LUCK = m_74539530(
        26,
        "luck",
        new StatusEffect(C_54359974.BENEFICIAL, 3381504)
            .addModifier(EntityAttributes.LUCK, "03C3C89D-7037-4B42-869F-B146BCB64D2E", 1.0, AttributeModifier.C_61314145.ADDITION)
    );
    public static final StatusEffect UNLUCK = m_74539530(
        27,
        "unluck",
        new StatusEffect(C_54359974.HARMFUL, 12624973)
            .addModifier(EntityAttributes.LUCK, "CC5AF142-2BD2-4215-B636-2605AED11727", -1.0, AttributeModifier.C_61314145.ADDITION)
    );
    public static final StatusEffect SLOW_FALLING = m_74539530(28, "slow_falling", new StatusEffect(C_54359974.BENEFICIAL, 16773073));
    public static final StatusEffect CONDUIT_POWER = m_74539530(29, "conduit_power", new StatusEffect(C_54359974.BENEFICIAL, 1950417));
    public static final StatusEffect DOLPHINS_GRACE = m_74539530(30, "dolphins_grace", new StatusEffect(C_54359974.BENEFICIAL, 8954814));
    public static final StatusEffect BAD_OMEN = m_74539530(31, "bad_omen", new StatusEffect(C_54359974.NEUTRAL, 745784) {
        @Override
        public boolean shouldApply(int i, int j) {
            return true;
        }

        @Override
        public void apply(LivingEntity livingEntity, int i) {
            if (livingEntity instanceof ServerPlayerEntity && !livingEntity.isSpectator()) {
                ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)livingEntity;
                ServerWorld serverWorld = serverPlayerEntity.getServerWorld();
                if (serverWorld.getDifficulty() == Difficulty.PEACEFUL) {
                    return;
                }

                if (serverWorld.m_26091050(new BlockPos(livingEntity))) {
                    serverWorld.m_19812646().m_46413596(serverPlayerEntity);
                }
            }
        }
    });
    public static final StatusEffect HERO_OF_THE_VILLAGE = m_74539530(32, "hero_of_the_village", new StatusEffect(C_54359974.BENEFICIAL, 4521796));

    private static StatusEffect m_74539530(int i, String string, StatusEffect statusEffect) {
        return Registry.register(Registry.STATUS_EFFECT, i, string, statusEffect);
    }
}

