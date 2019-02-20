package net.minecraft.unmapped;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;

public class C_33411697 {
    public static final C_33411697 f_36661685 = new C_33411697();
    private double f_25158006 = -1.0;
    private boolean f_07569662 = false;
    private boolean f_07212352 = false;
    private boolean f_86075319 = false;
    private boolean f_71446818 = false;
    private boolean f_30146227 = true;
    private Predicate<LivingEntity> f_85870842 = null;

    public C_33411697 m_19840068(double d) {
        this.f_25158006 = d;
        return this;
    }

    public C_33411697 m_43016773() {
        this.f_07569662 = true;
        return this;
    }

    public C_33411697 m_80974451() {
        this.f_07212352 = true;
        return this;
    }

    public C_33411697 m_64308598() {
        this.f_86075319 = true;
        return this;
    }

    public C_33411697 m_02999360() {
        this.f_71446818 = true;
        return this;
    }

    public C_33411697 m_04264265() {
        this.f_30146227 = false;
        return this;
    }

    public C_33411697 m_83486930(@Nullable Predicate<LivingEntity> predicate) {
        this.f_85870842 = predicate;
        return this;
    }

    public boolean m_86801959(@Nullable LivingEntity livingEntity, LivingEntity livingEntity2) {
        if (livingEntity == livingEntity2) {
            return false;
        }

        if (livingEntity2.isSpectator()) {
            return false;
        }

        if (!livingEntity2.isAlive()) {
            return false;
        }

        if (!this.f_07569662 && livingEntity2.isInvulnerable()) {
            return false;
        }

        if (this.f_85870842 != null && !this.f_85870842.test(livingEntity2)) {
            return false;
        }

        if (livingEntity != null) {
            if (!this.f_71446818) {
                if (!livingEntity.m_86340949(livingEntity2)) {
                    return false;
                }

                if (!livingEntity.m_33497769(livingEntity2.getType())) {
                    return false;
                }
            }

            if (!this.f_07212352 && livingEntity.isAlliedTo(livingEntity2)) {
                return false;
            }

            if (this.f_25158006 > 0.0) {
                double d = this.f_30146227 ? livingEntity2.m_92334041(livingEntity) : 1.0;
                double e = this.f_25158006 * d;
                double f = livingEntity.squaredDistanceTo(livingEntity2.x, livingEntity2.y, livingEntity2.z);
                if (f > e * e) {
                    return false;
                }
            }

            if (!this.f_86075319 && livingEntity instanceof MobEntity && !((MobEntity)livingEntity).getMobVisibilityCache().canSee(livingEntity2)) {
                return false;
            }
        }

        return true;
    }
}

