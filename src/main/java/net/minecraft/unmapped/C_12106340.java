package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public class C_12106340 {
    public static final C_12106340 NONE = m_66928683("none", C_99937716.UNEMPLOYED);
    public static final C_12106340 ARMORER = m_66928683("armorer", C_99937716.ARMORER);
    public static final C_12106340 BUTCHER = m_66928683("butcher", C_99937716.BUTCHER);
    public static final C_12106340 CARTOGRAPHER = m_66928683("cartographer", C_99937716.CARTOGRAPHER);
    public static final C_12106340 CLERIC = m_66928683("cleric", C_99937716.CLERIC);
    public static final C_12106340 FARMER = m_36215617(
        "farmer", C_99937716.FARMER, ImmutableSet.of(Items.WHEAT, Items.WHEAT_SEEDS, Items.BEETROOT_SEEDS), ImmutableSet.of(Blocks.FARMLAND)
    );
    public static final C_12106340 FISHERMAN = m_66928683("fisherman", C_99937716.FISHERMAN);
    public static final C_12106340 FLETCHER = m_66928683("fletcher", C_99937716.FLETCHER);
    public static final C_12106340 LEATHERWORKER = m_66928683("leatherworker", C_99937716.LEATHERWORKER);
    public static final C_12106340 LIBRARIAN = m_66928683("librarian", C_99937716.LIBRARIAN);
    public static final C_12106340 MASON = m_66928683("mason", C_99937716.MASON);
    public static final C_12106340 NITWIT = m_66928683("nitwit", C_99937716.NITWIT);
    public static final C_12106340 SHEPHERD = m_66928683("shepherd", C_99937716.SHEPHERD);
    public static final C_12106340 TOOLSMITH = m_66928683("toolsmith", C_99937716.TOOLSMITH);
    public static final C_12106340 WEAPONSMITH = m_66928683("weaponsmith", C_99937716.WEAPONSMITH);
    private final String f_73427364;
    private final C_99937716 f_84723813;
    private final ImmutableSet<Item> f_15275652;
    private final ImmutableSet<Block> f_14473697;

    private C_12106340(String string, C_99937716 c_99937716, ImmutableSet<Item> immutableSet, ImmutableSet<Block> immutableSet2) {
        this.f_73427364 = string;
        this.f_84723813 = c_99937716;
        this.f_15275652 = immutableSet;
        this.f_14473697 = immutableSet2;
    }

    public C_99937716 m_64651906() {
        return this.f_84723813;
    }

    public ImmutableSet<Item> m_74806685() {
        return this.f_15275652;
    }

    public ImmutableSet<Block> m_29275362() {
        return this.f_14473697;
    }

    @Override
    public String toString() {
        return this.f_73427364;
    }

    static C_12106340 m_66928683(String string, C_99937716 c_99937716) {
        return m_36215617(string, c_99937716, ImmutableSet.of(), ImmutableSet.of());
    }

    static C_12106340 m_36215617(String string, C_99937716 c_99937716, ImmutableSet<Item> immutableSet, ImmutableSet<Block> immutableSet2) {
        return Registry.register(Registry.VILLAGER_PROFESSION, new Identifier(string), new C_12106340(string, c_99937716, immutableSet, immutableSet2));
    }
}

