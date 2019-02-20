package net.minecraft.unmapped;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;

public class C_8688443 {
    public static final C_8688443 f_1903911 = new C_8688443();
    private double f_5599686 = -1.0;
    private boolean f_0310223 = false;
    private boolean f_7918521 = false;
    private boolean f_5087468 = false;
    private boolean f_3112127 = false;
    private boolean f_3773351 = true;
    private Predicate<LivingEntity> f_8757995 = null;

    public C_8688443 m_6070274(double d) {
        this.f_5599686 = d;
        return this;
    }

    public C_8688443 m_4883603() {
        this.f_0310223 = true;
        return this;
    }

    public C_8688443 m_0961017() {
        this.f_7918521 = true;
        return this;
    }

    public C_8688443 m_4720291() {
        this.f_5087468 = true;
        return this;
    }

    public C_8688443 m_5465426() {
        this.f_3112127 = true;
        return this;
    }

    public C_8688443 m_8555275() {
        this.f_3773351 = false;
        return this;
    }

    public C_8688443 m_9525494(@Nullable Predicate<LivingEntity> predicate) {
        this.f_8757995 = predicate;
        return this;
    }

    public boolean m_8200193(@Nullable LivingEntity livingEntity, LivingEntity livingEntity2) {
        if (livingEntity == livingEntity2) {
            return false;
        }

        if (livingEntity2.isSpectator()) {
            return false;
        }

        if (!livingEntity2.isAlive()) {
            return false;
        }

        if (!this.f_0310223 && livingEntity2.isInvulnerable()) {
            return false;
        }

        if (this.f_8757995 != null && !this.f_8757995.test(livingEntity2)) {
            return false;
        }

        if (livingEntity != null) {
            if (!this.f_3112127) {
                if (!livingEntity.m_3954838(livingEntity2)) {
                    return false;
                }

                if (!livingEntity.m_9103913(livingEntity2.getType())) {
                    return false;
                }
            }

            if (!this.f_7918521 && livingEntity.isAlliedTo(livingEntity2)) {
                return false;
            }

            if (this.f_5599686 > 0.0) {
                double d = this.f_3773351 ? livingEntity2.m_1800897(livingEntity) : 1.0;
                double e = this.f_5599686 * d;
                double f = livingEntity.squaredDistanceTo(livingEntity2.x, livingEntity2.y, livingEntity2.z);
                if (f > e * e) {
                    return false;
                }
            }

            if (!this.f_5087468 && livingEntity instanceof MobEntity && !((MobEntity)livingEntity).getMobVisibilityCache().canSee(livingEntity2)) {
                return false;
            }
        }

        return true;
    }
}

