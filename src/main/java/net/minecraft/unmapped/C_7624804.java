package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Objects;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;

public class C_7624804 implements C_1106167 {
    private final BlockPos f_6353329;
    private final C_4402181 f_7570001;
    private int f_0468012;
    private final Runnable f_5102182;

    private C_7624804(BlockPos blockPos, C_4402181 c_4402181, int i, Runnable runnable) {
        this.f_6353329 = blockPos.immutable();
        this.f_7570001 = c_4402181;
        this.f_0468012 = i;
        this.f_5102182 = runnable;
    }

    public C_7624804(BlockPos blockPos, C_4402181 c_4402181, Runnable runnable) {
        this(blockPos, c_4402181, c_4402181.m_2136668(), runnable);
    }

    public <T> C_7624804(Dynamic<T> dynamic, Runnable runnable) {
        this(
            dynamic.get("pos").map(BlockPos::m_4163381).orElse(new BlockPos(0, 0, 0)),
            Registry.f_8653272.getOrDefault(new Identifier(dynamic.get("type").asString(""))),
            dynamic.get("free_tickets").asInt(0),
            runnable
        );
    }

    @Override
    public <T> T m_0868415(DynamicOps<T> dynamicOps) {
        return dynamicOps.createMap(
            ImmutableMap.of(
                dynamicOps.createString("pos"),
                this.f_6353329.m_0868415(dynamicOps),
                dynamicOps.createString("type"),
                dynamicOps.createString(Registry.f_8653272.getKey(this.f_7570001).toString()),
                dynamicOps.createString("free_tickets"),
                dynamicOps.createInt(this.f_0468012)
            )
        );
    }

    protected boolean m_0684193() {
        if (this.f_0468012 <= 0) {
            return false;
        }

        this.f_0468012--;
        this.f_5102182.run();
        return true;
    }

    protected boolean m_3206026() {
        if (this.f_0468012 >= this.f_7570001.m_2136668()) {
            return false;
        }

        this.f_0468012++;
        this.f_5102182.run();
        return true;
    }

    public boolean m_8086322() {
        return this.f_0468012 > 0;
    }

    public boolean m_2493225() {
        return this.f_0468012 != this.f_7570001.m_2136668();
    }

    public BlockPos m_9336560() {
        return this.f_6353329;
    }

    public C_4402181 m_2794413() {
        return this.f_7570001;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else {
            return object != null && this.getClass() == object.getClass() ? Objects.equals(this.f_6353329, ((C_7624804)object).f_6353329) : false;
        }
    }

    @Override
    public int hashCode() {
        return this.f_6353329.hashCode();
    }
}

