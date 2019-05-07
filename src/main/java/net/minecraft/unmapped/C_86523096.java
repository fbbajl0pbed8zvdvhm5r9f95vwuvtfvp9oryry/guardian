package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Objects;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;

public class C_86523096 implements C_32694969 {
    private final BlockPos f_66059657;
    private final C_99937716 f_26796115;
    private int f_54054653;
    private final Runnable f_14342486;

    private C_86523096(BlockPos blockPos, C_99937716 c_99937716, int i, Runnable runnable) {
        this.f_66059657 = blockPos.immutable();
        this.f_26796115 = c_99937716;
        this.f_54054653 = i;
        this.f_14342486 = runnable;
    }

    public C_86523096(BlockPos blockPos, C_99937716 c_99937716, Runnable runnable) {
        this(blockPos, c_99937716, c_99937716.m_09285342(), runnable);
    }

    public <T> C_86523096(Dynamic<T> dynamic, Runnable runnable) {
        this(
            dynamic.get("pos").map(BlockPos::m_48640966).orElse(new BlockPos(0, 0, 0)),
            Registry.POINT_OF_INTEREST_TYPE.getOrDefault(new Identifier(dynamic.get("type").asString(""))),
            dynamic.get("free_tickets").asInt(0),
            runnable
        );
    }

    @Override
    public <T> T m_66868116(DynamicOps<T> dynamicOps) {
        return dynamicOps.createMap(
            ImmutableMap.of(
                dynamicOps.createString("pos"),
                this.f_66059657.m_66868116(dynamicOps),
                dynamicOps.createString("type"),
                dynamicOps.createString(Registry.POINT_OF_INTEREST_TYPE.getKey(this.f_26796115).toString()),
                dynamicOps.createString("free_tickets"),
                dynamicOps.createInt(this.f_54054653)
            )
        );
    }

    protected boolean m_85228693() {
        if (this.f_54054653 <= 0) {
            return false;
        }

        this.f_54054653--;
        this.f_14342486.run();
        return true;
    }

    protected boolean m_27971950() {
        if (this.f_54054653 >= this.f_26796115.m_09285342()) {
            return false;
        }

        this.f_54054653++;
        this.f_14342486.run();
        return true;
    }

    public boolean m_89640993() {
        return this.f_54054653 > 0;
    }

    public boolean m_55940855() {
        return this.f_54054653 != this.f_26796115.m_09285342();
    }

    public BlockPos m_24181449() {
        return this.f_66059657;
    }

    public C_99937716 m_02431525() {
        return this.f_26796115;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else {
            return object != null && this.getClass() == object.getClass() ? Objects.equals(this.f_66059657, ((C_86523096)object).f_66059657) : false;
        }
    }

    @Override
    public int hashCode() {
        return this.f_66059657.hashCode();
    }
}

