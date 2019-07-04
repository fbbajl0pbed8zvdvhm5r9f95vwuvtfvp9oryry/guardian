package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public class C_8673367 {
    private static final int[] f_1701898 = new int[]{0, 10, 70, 150, 250};
    private final C_7594746 f_3396349;
    private final C_2686800 f_5112827;
    private final int f_5949577;

    public C_8673367(C_7594746 c_7594746, C_2686800 c_2686800, int i) {
        this.f_3396349 = c_7594746;
        this.f_5112827 = c_2686800;
        this.f_5949577 = Math.max(1, i);
    }

    public C_8673367(Dynamic<?> dynamic) {
        this(
            Registry.f_0855735.getOrDefault(Identifier.parse(dynamic.get("type").asString(""))),
            Registry.f_6709405.getOrDefault(Identifier.parse(dynamic.get("profession").asString(""))),
            dynamic.get("level").asInt(1)
        );
    }

    public C_7594746 m_8333445() {
        return this.f_3396349;
    }

    public C_2686800 m_9965113() {
        return this.f_5112827;
    }

    public int m_2418892() {
        return this.f_5949577;
    }

    public C_8673367 m_1177841(C_7594746 c_7594746) {
        return new C_8673367(c_7594746, this.f_5112827, this.f_5949577);
    }

    public C_8673367 m_7252422(C_2686800 c_2686800) {
        return new C_8673367(this.f_3396349, c_2686800, this.f_5949577);
    }

    public C_8673367 m_2962569(int i) {
        return new C_8673367(this.f_3396349, this.f_5112827, i);
    }

    public <T> T m_6809710(DynamicOps<T> dynamicOps) {
        return dynamicOps.createMap(
            ImmutableMap.of(
                dynamicOps.createString("type"),
                dynamicOps.createString(Registry.f_0855735.getKey(this.f_3396349).toString()),
                dynamicOps.createString("profession"),
                dynamicOps.createString(Registry.f_6709405.getKey(this.f_5112827).toString()),
                dynamicOps.createString("level"),
                dynamicOps.createInt(this.f_5949577)
            )
        );
    }

    @Environment(EnvType.CLIENT)
    public static int m_0421968(int i) {
        return m_3986103(i) ? f_1701898[i - 1] : 0;
    }

    public static int m_1284589(int i) {
        return m_3986103(i) ? f_1701898[i] : 0;
    }

    public static boolean m_3986103(int i) {
        return i >= 1 && i < 5;
    }
}

