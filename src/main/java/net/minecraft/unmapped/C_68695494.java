package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;

public class C_68695494 {
    private final int f_05941256;
    private final int f_96377054;
    private final int f_94137028;
    private final int f_01502238;
    private final C_79288707.C_47227365 f_11600061;

    public C_68695494(int i, int j, int k, int l, C_79288707.C_47227365 c_47227365) {
        this.f_05941256 = i;
        this.f_96377054 = j;
        this.f_94137028 = k;
        this.f_01502238 = l;
        this.f_11600061 = c_47227365;
    }

    public int m_76371300() {
        return this.f_05941256;
    }

    public int m_63194268() {
        return this.f_96377054;
    }

    public int m_51404117() {
        return this.f_94137028;
    }

    public <T> Dynamic<T> m_92610335(DynamicOps<T> dynamicOps) {
        Builder<T, T> builder = ImmutableMap.builder();
        builder.put(dynamicOps.createString("source_x"), dynamicOps.createInt(this.f_05941256))
            .put(dynamicOps.createString("source_ground_y"), dynamicOps.createInt(this.f_96377054))
            .put(dynamicOps.createString("source_z"), dynamicOps.createInt(this.f_94137028))
            .put(dynamicOps.createString("delta_y"), dynamicOps.createInt(this.f_01502238))
            .put(dynamicOps.createString("dest_proj"), dynamicOps.createString(this.f_11600061.m_44738987()));
        return new Dynamic<>(dynamicOps, dynamicOps.createMap(builder.build()));
    }

    public static <T> C_68695494 m_87273790(Dynamic<T> dynamic) {
        return new C_68695494(
            dynamic.get("source_x").asInt(0),
            dynamic.get("source_ground_y").asInt(0),
            dynamic.get("source_z").asInt(0),
            dynamic.get("delta_y").asInt(0),
            C_79288707.C_47227365.m_40613316(dynamic.get("dest_proj").asString(""))
        );
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object != null && this.getClass() == object.getClass()) {
            C_68695494 c_68695494 = (C_68695494)object;
            if (this.f_05941256 != c_68695494.f_05941256) {
                return false;
            } else if (this.f_94137028 != c_68695494.f_94137028) {
                return false;
            } else {
                return this.f_01502238 != c_68695494.f_01502238 ? false : this.f_11600061 == c_68695494.f_11600061;
            }
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        int i = this.f_05941256;
        i = 31 * i + this.f_96377054;
        i = 31 * i + this.f_94137028;
        i = 31 * i + this.f_01502238;
        return 31 * i + this.f_11600061.hashCode();
    }

    @Override
    public String toString() {
        return "JigsawJunction{sourceX="
            + this.f_05941256
            + ", sourceGroundY="
            + this.f_96377054
            + ", sourceZ="
            + this.f_94137028
            + ", deltaY="
            + this.f_01502238
            + ", destProjection="
            + this.f_11600061
            + '}';
    }
}

