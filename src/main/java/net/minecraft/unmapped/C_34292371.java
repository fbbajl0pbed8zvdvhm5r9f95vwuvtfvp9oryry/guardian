package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.ints.Int2ObjectAVLTreeMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectSortedMap;
import java.util.List;

public class C_34292371 {
    private final List<C_93278047> f_61170782 = Lists.newArrayList();
    private int f_06538990;

    public C_34292371 m_38997833(int i, float f) {
        this.f_61170782.add(new C_93278047(i, f));
        this.m_48123368();
        return this;
    }

    private void m_48123368() {
        Int2ObjectSortedMap<C_93278047> int2ObjectSortedMap = new Int2ObjectAVLTreeMap<>();
        this.f_61170782.forEach(c_93278047 -> {
            C_93278047 var10000 = int2ObjectSortedMap.put(c_93278047.m_60392568(), c_93278047);
        });
        this.f_61170782.clear();
        this.f_61170782.addAll(int2ObjectSortedMap.values());
        this.f_06538990 = 0;
    }

    public float m_95462784(int i) {
        if (this.f_61170782.size() <= 0) {
            return 0.0F;
        }

        C_93278047 c_93278047 = this.f_61170782.get(this.f_06538990);
        C_93278047 c_932780472 = this.f_61170782.get(this.f_61170782.size() - 1);
        boolean bl = i < c_93278047.m_60392568();
        int j = bl ? 0 : this.f_06538990;
        float f = bl ? c_932780472.m_37118821() : c_93278047.m_37118821();

        for (int k = j; k < this.f_61170782.size(); k++) {
            C_93278047 c_932780473 = this.f_61170782.get(k);
            if (c_932780473.m_60392568() > i) {
                break;
            }

            this.f_06538990 = k;
            f = c_932780473.m_37118821();
        }

        return f;
    }
}

