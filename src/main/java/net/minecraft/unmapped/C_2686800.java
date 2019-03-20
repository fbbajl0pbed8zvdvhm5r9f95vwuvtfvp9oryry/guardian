package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public class C_2686800 {
    public static final C_2686800 f_1799754 = m_2110530("none", C_4402181.f_5489341);
    public static final C_2686800 f_3374738 = m_2110530("armorer", C_4402181.f_8902971);
    public static final C_2686800 f_2516148 = m_2110530("butcher", C_4402181.f_0564718);
    public static final C_2686800 f_7645670 = m_2110530("cartographer", C_4402181.f_0174189);
    public static final C_2686800 f_0822461 = m_2110530("cleric", C_4402181.f_3094054);
    public static final C_2686800 f_8752463 = m_8423535(
        "farmer", C_4402181.f_7327299, ImmutableSet.of(Items.WHEAT, Items.WHEAT_SEEDS, Items.BEETROOT_SEEDS), ImmutableSet.of(Blocks.FARMLAND)
    );
    public static final C_2686800 f_3287792 = m_2110530("fisherman", C_4402181.f_7800819);
    public static final C_2686800 f_2651034 = m_2110530("fletcher", C_4402181.f_5524410);
    public static final C_2686800 f_3085493 = m_2110530("leatherworker", C_4402181.f_9752675);
    public static final C_2686800 f_6714482 = m_2110530("librarian", C_4402181.f_8719083);
    public static final C_2686800 f_8216118 = m_2110530("mason", C_4402181.f_5924442);
    public static final C_2686800 f_8773640 = m_2110530("nitwit", C_4402181.f_3814361);
    public static final C_2686800 f_3453380 = m_2110530("shepherd", C_4402181.f_3682543);
    public static final C_2686800 f_8775902 = m_2110530("toolsmith", C_4402181.f_4770199);
    public static final C_2686800 f_5008122 = m_2110530("weaponsmith", C_4402181.f_6375198);
    private final String f_5988509;
    private final C_4402181 f_6241873;
    private final ImmutableSet<Item> f_6977726;
    private final ImmutableSet<Block> f_2730033;

    private C_2686800(String string, C_4402181 c_4402181, ImmutableSet<Item> immutableSet, ImmutableSet<Block> immutableSet2) {
        this.f_5988509 = string;
        this.f_6241873 = c_4402181;
        this.f_6977726 = immutableSet;
        this.f_2730033 = immutableSet2;
    }

    public C_4402181 m_6946054() {
        return this.f_6241873;
    }

    public ImmutableSet<Item> m_8968595() {
        return this.f_6977726;
    }

    public ImmutableSet<Block> m_6959686() {
        return this.f_2730033;
    }

    @Override
    public String toString() {
        return this.f_5988509;
    }

    static C_2686800 m_2110530(String string, C_4402181 c_4402181) {
        return m_8423535(string, c_4402181, ImmutableSet.of(), ImmutableSet.of());
    }

    static C_2686800 m_8423535(String string, C_4402181 c_4402181, ImmutableSet<Item> immutableSet, ImmutableSet<Block> immutableSet2) {
        return Registry.register(Registry.f_6709405, new Identifier(string), new C_2686800(string, c_4402181, immutableSet, immutableSet2));
    }
}

