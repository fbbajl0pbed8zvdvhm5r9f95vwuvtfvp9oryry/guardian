package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public class C_56505508 {
    private static final int[] f_64435579 = new int[]{0, 10, 50, 100, 150};
    private final C_21963375 f_95370621;
    private final C_12106340 f_52976728;
    private final int f_31858483;

    public C_56505508(C_21963375 c_21963375, C_12106340 c_12106340, int i) {
        this.f_95370621 = c_21963375;
        this.f_52976728 = c_12106340;
        this.f_31858483 = Math.max(1, i);
    }

    public C_56505508(Dynamic<?> dynamic) {
        this(
            Registry.VILLAGER_TYPE.getOrDefault(Identifier.parse(dynamic.get("type").asString(""))),
            Registry.VILLAGER_PROFESSION.getOrDefault(Identifier.parse(dynamic.get("profession").asString(""))),
            dynamic.get("level").asInt(1)
        );
    }

    public C_21963375 m_46248067() {
        return this.f_95370621;
    }

    public C_12106340 m_90064816() {
        return this.f_52976728;
    }

    public int m_10860073() {
        return this.f_31858483;
    }

    public C_56505508 m_58774715(C_21963375 c_21963375) {
        return new C_56505508(c_21963375, this.f_52976728, this.f_31858483);
    }

    public C_56505508 m_68879866(C_12106340 c_12106340) {
        return new C_56505508(this.f_95370621, c_12106340, this.f_31858483);
    }

    public C_56505508 m_78068933(int i) {
        return new C_56505508(this.f_95370621, this.f_52976728, i);
    }

    public <T> T m_87239259(DynamicOps<T> dynamicOps) {
        return dynamicOps.createMap(
            ImmutableMap.of(
                dynamicOps.createString("type"),
                dynamicOps.createString(Registry.VILLAGER_TYPE.getKey(this.f_95370621).toString()),
                dynamicOps.createString("profession"),
                dynamicOps.createString(Registry.VILLAGER_PROFESSION.getKey(this.f_52976728).toString()),
                dynamicOps.createString("level"),
                dynamicOps.createInt(this.f_31858483)
            )
        );
    }

    @Environment(EnvType.CLIENT)
    public static int m_00832838(int i) {
        return m_47168661(i) ? f_64435579[i - 1] : 0;
    }

    public static int m_24207026(int i) {
        return m_47168661(i) ? f_64435579[i] : 0;
    }

    public static boolean m_47168661(int i) {
        return i >= 1 && i < 5;
    }
}

