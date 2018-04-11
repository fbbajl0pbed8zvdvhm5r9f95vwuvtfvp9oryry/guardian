package net.minecraft.entity.living.effect;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.text.StringUtils;
import net.minecraft.util.math.MathHelper;

public final class StatusEffectUtils {
    @Environment(EnvType.CLIENT)
    public static String getDurationText(StatusEffectInstance statusEffectInstance, float f) {
        if (statusEffectInstance.isPermanent()) {
            return "**:**";
        }

        int i = MathHelper.floor(statusEffectInstance.getDuration() * f);
        return StringUtils.getDurationString(i);
    }

    public static boolean hasHaste(LivingEntity livingEntity) {
        return livingEntity.hasStatusEffect(StatusEffects.HASTE) || livingEntity.hasStatusEffect(StatusEffects.CONDUIT_POWER);
    }

    public static int getHasteAmplifier(LivingEntity livingEntity) {
        int i = 0;
        int j = 0;
        if (livingEntity.hasStatusEffect(StatusEffects.HASTE)) {
            i = livingEntity.getEffectInstance(StatusEffects.HASTE).getAmplifier();
        }

        if (livingEntity.hasStatusEffect(StatusEffects.CONDUIT_POWER)) {
            j = livingEntity.getEffectInstance(StatusEffects.CONDUIT_POWER).getAmplifier();
        }

        return Math.max(i, j);
    }

    public static boolean hasWaterBreathing(LivingEntity livingEntity) {
        return livingEntity.hasStatusEffect(StatusEffects.WATER_BREATHING) || livingEntity.hasStatusEffect(StatusEffects.CONDUIT_POWER);
    }
}

