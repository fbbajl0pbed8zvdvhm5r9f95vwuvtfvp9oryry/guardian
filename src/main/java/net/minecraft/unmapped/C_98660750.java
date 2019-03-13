package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import org.apache.commons.lang3.tuple.Pair;

public class C_98660750 {
    private final int f_53754993;
    private final float f_60367914;
    private final boolean f_90420550;
    private final boolean f_10583667;
    private final boolean f_05766840;
    private final List<Pair<StatusEffectInstance, Float>> f_75175838;

    private C_98660750(int i, float f, boolean bl, boolean bl2, boolean bl3, List<Pair<StatusEffectInstance, Float>> list) {
        this.f_53754993 = i;
        this.f_60367914 = f;
        this.f_90420550 = bl;
        this.f_10583667 = bl2;
        this.f_05766840 = bl3;
        this.f_75175838 = list;
    }

    public int m_57930200() {
        return this.f_53754993;
    }

    public float m_01216436() {
        return this.f_60367914;
    }

    public boolean m_53603012() {
        return this.f_90420550;
    }

    public boolean m_05288318() {
        return this.f_10583667;
    }

    public boolean m_79737743() {
        return this.f_05766840;
    }

    public List<Pair<StatusEffectInstance, Float>> m_64164743() {
        return this.f_75175838;
    }

    public static class C_04603796 {
        private int f_50603265;
        private float f_70073567;
        private boolean f_36657889;
        private boolean f_49056009;
        private boolean f_08323192;
        private final List<Pair<StatusEffectInstance, Float>> f_92347001 = Lists.newArrayList();

        public C_98660750.C_04603796 m_38237481(int i) {
            this.f_50603265 = i;
            return this;
        }

        public C_98660750.C_04603796 m_64846936(float f) {
            this.f_70073567 = f;
            return this;
        }

        public C_98660750.C_04603796 m_90163351() {
            this.f_36657889 = true;
            return this;
        }

        public C_98660750.C_04603796 m_87513248() {
            this.f_49056009 = true;
            return this;
        }

        public C_98660750.C_04603796 m_15151538() {
            this.f_08323192 = true;
            return this;
        }

        public C_98660750.C_04603796 m_36109028(StatusEffectInstance statusEffectInstance, float f) {
            this.f_92347001.add(Pair.of(statusEffectInstance, f));
            return this;
        }

        public C_98660750 m_82137334() {
            return new C_98660750(this.f_50603265, this.f_70073567, this.f_36657889, this.f_49056009, this.f_08323192, this.f_92347001);
        }
    }
}

