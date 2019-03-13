package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import org.apache.commons.lang3.tuple.Pair;

public class C_4981337 {
    private final int f_2176660;
    private final float f_7427870;
    private final boolean f_8678901;
    private final boolean f_4360430;
    private final boolean f_1780466;
    private final List<Pair<StatusEffectInstance, Float>> f_5039596;

    private C_4981337(int i, float f, boolean bl, boolean bl2, boolean bl3, List<Pair<StatusEffectInstance, Float>> list) {
        this.f_2176660 = i;
        this.f_7427870 = f;
        this.f_8678901 = bl;
        this.f_4360430 = bl2;
        this.f_1780466 = bl3;
        this.f_5039596 = list;
    }

    public int m_0358586() {
        return this.f_2176660;
    }

    public float m_6938962() {
        return this.f_7427870;
    }

    public boolean m_3399133() {
        return this.f_8678901;
    }

    public boolean m_3708198() {
        return this.f_4360430;
    }

    public boolean m_8063655() {
        return this.f_1780466;
    }

    public List<Pair<StatusEffectInstance, Float>> m_8814342() {
        return this.f_5039596;
    }

    public static class C_5236743 {
        private int f_5381944;
        private float f_2029537;
        private boolean f_6780122;
        private boolean f_6957823;
        private boolean f_7877108;
        private final List<Pair<StatusEffectInstance, Float>> f_0129903 = Lists.newArrayList();

        public C_4981337.C_5236743 m_4722974(int i) {
            this.f_5381944 = i;
            return this;
        }

        public C_4981337.C_5236743 m_1379407(float f) {
            this.f_2029537 = f;
            return this;
        }

        public C_4981337.C_5236743 m_7396156() {
            this.f_6780122 = true;
            return this;
        }

        public C_4981337.C_5236743 m_6622346() {
            this.f_6957823 = true;
            return this;
        }

        public C_4981337.C_5236743 m_2958921() {
            this.f_7877108 = true;
            return this;
        }

        public C_4981337.C_5236743 m_4175569(StatusEffectInstance statusEffectInstance, float f) {
            this.f_0129903.add(Pair.of(statusEffectInstance, f));
            return this;
        }

        public C_4981337 m_4258881() {
            return new C_4981337(this.f_5381944, this.f_2029537, this.f_6780122, this.f_6957823, this.f_7877108, this.f_0129903);
        }
    }
}

