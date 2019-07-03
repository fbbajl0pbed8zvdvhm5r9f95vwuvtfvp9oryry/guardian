package net.minecraft.unmapped;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.RealmListEntry;
import net.minecraft.realms.RealmsObjectSelectionList;

@Environment(EnvType.CLIENT)
public abstract class C_0324866 {
    public final int f_8556535;
    public final int f_2314791;
    public final int f_3550659;
    public final int f_4845447;

    public C_0324866(int i, int j, int k, int l) {
        this.f_8556535 = i;
        this.f_2314791 = j;
        this.f_3550659 = k;
        this.f_4845447 = l;
    }

    public void m_3665581(int i, int j, int k, int l) {
        int m = i + this.f_3550659;
        int n = j + this.f_4845447;
        boolean bl = false;
        if (k >= m && k <= m + this.f_8556535 && l >= n && l <= n + this.f_2314791) {
            bl = true;
        }

        this.m_8353294(m, n, bl);
    }

    protected abstract void m_8353294(int i, int j, boolean bl);

    public int m_0033774() {
        return this.f_3550659 + this.f_8556535;
    }

    public int m_5242592() {
        return this.f_4845447 + this.f_2314791;
    }

    public abstract void m_8221381(int i);

    public static void m_7059368(List<C_0324866> list, RealmsObjectSelectionList realmsObjectSelectionList, int i, int j, int k, int l) {
        for (C_0324866 c_0324866 : list) {
            if (realmsObjectSelectionList.getRowWidth() > c_0324866.m_0033774()) {
                c_0324866.m_3665581(i, j, k, l);
            }
        }
    }

    public static void m_8603943(
        RealmsObjectSelectionList realmsObjectSelectionList, RealmListEntry realmListEntry, List<C_0324866> list, int i, double d, double e
    ) {
        if (i == 0) {
            int j = realmsObjectSelectionList.children().indexOf(realmListEntry);
            if (j > -1) {
                realmsObjectSelectionList.selectItem(j);
                int k = realmsObjectSelectionList.getRowLeft();
                int l = realmsObjectSelectionList.getRowTop(j);
                int m = (int)(d - k);
                int n = (int)(e - l);

                for (C_0324866 c_0324866 : list) {
                    if (m >= c_0324866.f_3550659 && m <= c_0324866.m_0033774() && n >= c_0324866.f_4845447 && n <= c_0324866.m_5242592()) {
                        c_0324866.m_8221381(j);
                    }
                }
            }
        }
    }
}

