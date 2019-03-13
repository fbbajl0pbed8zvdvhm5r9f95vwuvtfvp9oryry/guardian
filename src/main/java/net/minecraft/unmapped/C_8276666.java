package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.ints.Int2ObjectAVLTreeMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectSortedMap;
import java.util.List;

public class C_8276666 {
    private final List<C_5728961> f_5974573 = Lists.newArrayList();
    private int f_6017823;

    public C_8276666 m_7738922(int i, float f) {
        this.f_5974573.add(new C_5728961(i, f));
        this.m_7933213();
        return this;
    }

    private void m_7933213() {
        Int2ObjectSortedMap<C_5728961> int2ObjectSortedMap = new Int2ObjectAVLTreeMap<>();
        this.f_5974573.forEach(c_5728961 -> {
            C_5728961 var10000 = int2ObjectSortedMap.put(c_5728961.m_2608352(), c_5728961);
        });
        this.f_5974573.clear();
        this.f_5974573.addAll(int2ObjectSortedMap.values());
        this.f_6017823 = 0;
    }

    public float m_5673510(int i) {
        if (this.f_5974573.size() <= 0) {
            return 0.0F;
        }

        C_5728961 c_5728961 = this.f_5974573.get(this.f_6017823);
        C_5728961 c_57289612 = this.f_5974573.get(this.f_5974573.size() - 1);
        boolean bl = i < c_5728961.m_2608352();
        int j = bl ? 0 : this.f_6017823;
        float f = bl ? c_57289612.m_5123365() : c_5728961.m_5123365();

        for (int k = j; k < this.f_5974573.size(); k++) {
            C_5728961 c_57289613 = this.f_5974573.get(k);
            if (c_57289613.m_2608352() > i) {
                break;
            }

            this.f_6017823 = k;
            f = c_57289613.m_5123365();
        }

        return f;
    }
}

