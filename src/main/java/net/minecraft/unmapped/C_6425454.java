package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;

public class C_6425454 {
    private final int f_8977057;
    private final int f_1732670;
    private final int f_6075282;
    private final int f_8109532;
    private final C_6553606.C_2272876 f_9792128;

    public C_6425454(int i, int j, int k, int l, C_6553606.C_2272876 c_2272876) {
        this.f_8977057 = i;
        this.f_1732670 = j;
        this.f_6075282 = k;
        this.f_8109532 = l;
        this.f_9792128 = c_2272876;
    }

    public int m_3638328() {
        return this.f_8977057;
    }

    public int m_2716753() {
        return this.f_1732670;
    }

    public int m_5018070() {
        return this.f_6075282;
    }

    public <T> Dynamic<T> m_8225857(DynamicOps<T> dynamicOps) {
        Builder<T, T> builder = ImmutableMap.builder();
        builder.put(dynamicOps.createString("source_x"), dynamicOps.createInt(this.f_8977057))
            .put(dynamicOps.createString("source_ground_y"), dynamicOps.createInt(this.f_1732670))
            .put(dynamicOps.createString("source_z"), dynamicOps.createInt(this.f_6075282))
            .put(dynamicOps.createString("delta_y"), dynamicOps.createInt(this.f_8109532))
            .put(dynamicOps.createString("dest_proj"), dynamicOps.createString(this.f_9792128.m_4152710()));
        return new Dynamic<>(dynamicOps, dynamicOps.createMap(builder.build()));
    }

    public static <T> C_6425454 m_1664420(Dynamic<T> dynamic) {
        return new C_6425454(
            dynamic.get("source_x").asInt(0),
            dynamic.get("source_ground_y").asInt(0),
            dynamic.get("source_z").asInt(0),
            dynamic.get("delta_y").asInt(0),
            C_6553606.C_2272876.m_3308986(dynamic.get("dest_proj").asString(""))
        );
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object != null && this.getClass() == object.getClass()) {
            C_6425454 c_6425454 = (C_6425454)object;
            if (this.f_8977057 != c_6425454.f_8977057) {
                return false;
            } else if (this.f_6075282 != c_6425454.f_6075282) {
                return false;
            } else {
                return this.f_8109532 != c_6425454.f_8109532 ? false : this.f_9792128 == c_6425454.f_9792128;
            }
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        int i = this.f_8977057;
        i = 31 * i + this.f_1732670;
        i = 31 * i + this.f_6075282;
        i = 31 * i + this.f_8109532;
        return 31 * i + this.f_9792128.hashCode();
    }

    @Override
    public String toString() {
        return "JigsawJunction{sourceX="
            + this.f_8977057
            + ", sourceGroundY="
            + this.f_1732670
            + ", sourceZ="
            + this.f_6075282
            + ", deltaY="
            + this.f_8109532
            + ", destProjection="
            + this.f_9792128
            + '}';
    }
}

