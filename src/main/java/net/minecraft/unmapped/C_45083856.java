package net.minecraft.unmapped;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.RealmListEntry;
import net.minecraft.realms.RealmsObjectSelectionList;

@Environment(EnvType.CLIENT)
public abstract class C_45083856 {
    public final int f_53029991;
    public final int f_99915303;
    public final int f_39457322;
    public final int f_58618263;

    public C_45083856(int i, int j, int k, int l) {
        this.f_53029991 = i;
        this.f_99915303 = j;
        this.f_39457322 = k;
        this.f_58618263 = l;
    }

    public void m_18197583(int i, int j, int k, int l) {
        int m = i + this.f_39457322;
        int n = j + this.f_58618263;
        boolean bl = false;
        if (k >= m && k <= m + this.f_53029991 && l >= n && l <= n + this.f_99915303) {
            bl = true;
        }

        this.m_24473056(m, n, bl);
    }

    protected abstract void m_24473056(int i, int j, boolean bl);

    public int m_76239758() {
        return this.f_39457322 + this.f_53029991;
    }

    public int m_29224716() {
        return this.f_58618263 + this.f_99915303;
    }

    public abstract void m_08566410(int i);

    public static void m_38525418(List<C_45083856> list, RealmsObjectSelectionList realmsObjectSelectionList, int i, int j, int k, int l) {
        for (C_45083856 c_45083856 : list) {
            if (realmsObjectSelectionList.m_34484173() > c_45083856.m_76239758()) {
                c_45083856.m_18197583(i, j, k, l);
            }
        }
    }

    public static void m_67728536(
        RealmsObjectSelectionList realmsObjectSelectionList, RealmListEntry realmListEntry, List<C_45083856> list, int i, double d, double e
    ) {
        if (i == 0) {
            int j = realmsObjectSelectionList.m_13646062().indexOf(realmListEntry);
            if (j > -1) {
                realmsObjectSelectionList.m_14799550(j);
                int k = realmsObjectSelectionList.m_09140019();
                int l = realmsObjectSelectionList.m_60113750(j);
                int m = (int)(d - k);
                int n = (int)(e - l);

                for (C_45083856 c_45083856 : list) {
                    if (m >= c_45083856.f_39457322 && m <= c_45083856.m_76239758() && n >= c_45083856.f_58618263 && n <= c_45083856.m_29224716()) {
                        c_45083856.m_08566410(j);
                    }
                }
            }
        }
    }
}

