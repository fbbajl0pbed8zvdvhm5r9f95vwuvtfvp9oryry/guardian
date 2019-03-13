package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.AnvilMenu;
import net.minecraft.inventory.menu.BeaconMenu;
import net.minecraft.inventory.menu.BrewingStandMenu;
import net.minecraft.inventory.menu.ChestMenu;
import net.minecraft.inventory.menu.CraftingTableMenu;
import net.minecraft.inventory.menu.DispenserMenu;
import net.minecraft.inventory.menu.EnchantingTableMenu;
import net.minecraft.inventory.menu.HopperMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.ShulkerBoxMenu;
import net.minecraft.inventory.menu.TraderMenu;
import net.minecraft.util.registry.Registry;

public class C_43668050<T extends InventoryMenu> {
    public static final C_43668050<ChestMenu> f_80070632 = m_76994974("generic_9x1", ChestMenu::m_95870873);
    public static final C_43668050<ChestMenu> f_75948734 = m_76994974("generic_9x2", ChestMenu::m_31989703);
    public static final C_43668050<ChestMenu> f_91508518 = m_76994974("generic_9x3", ChestMenu::m_36135825);
    public static final C_43668050<ChestMenu> f_90960867 = m_76994974("generic_9x4", ChestMenu::m_11400142);
    public static final C_43668050<ChestMenu> f_82180523 = m_76994974("generic_9x5", ChestMenu::m_78386658);
    public static final C_43668050<ChestMenu> f_72526479 = m_76994974("generic_9x6", ChestMenu::m_37837748);
    public static final C_43668050<DispenserMenu> f_18762741 = m_76994974("generic_3x3", DispenserMenu::new);
    public static final C_43668050<AnvilMenu> f_15993649 = m_76994974("anvil", AnvilMenu::new);
    public static final C_43668050<BeaconMenu> f_41582328 = m_76994974("beacon", BeaconMenu::new);
    public static final C_43668050<C_15220194> f_87887084 = m_76994974("blast_furnace", C_15220194::new);
    public static final C_43668050<BrewingStandMenu> f_16610469 = m_76994974("brewing_stand", BrewingStandMenu::new);
    public static final C_43668050<CraftingTableMenu> f_59305305 = m_76994974("crafting", CraftingTableMenu::new);
    public static final C_43668050<EnchantingTableMenu> f_80858450 = m_76994974("enchantment", EnchantingTableMenu::new);
    public static final C_43668050<C_55596534> f_06019961 = m_76994974("furnace", C_55596534::new);
    public static final C_43668050<C_05234102> f_06529399 = m_76994974("grindstone", C_05234102::new);
    public static final C_43668050<HopperMenu> f_12105748 = m_76994974("hopper", HopperMenu::new);
    public static final C_43668050<C_78554740> f_08944034 = m_76994974("lectern", (i, playerInventory) -> new C_78554740(i));
    public static final C_43668050<C_50530478> f_49443220 = m_76994974("loom", C_50530478::new);
    public static final C_43668050<TraderMenu> f_36942143 = m_76994974("merchant", TraderMenu::new);
    public static final C_43668050<ShulkerBoxMenu> f_66655799 = m_76994974("shulker_box", ShulkerBoxMenu::new);
    public static final C_43668050<C_85402711> f_80069621 = m_76994974("smoker", C_85402711::new);
    public static final C_43668050<C_78630328> f_24609747 = m_76994974("cartography", C_78630328::new);
    public static final C_43668050<C_98375408> f_88730397 = m_76994974("stonecutter", C_98375408::new);
    private final C_43668050.C_20729986<T> f_85541185;

    private static <T extends InventoryMenu> C_43668050<T> m_76994974(String string, C_43668050.C_20729986<T> c_20729986) {
        return Registry.register(Registry.MENU, string, new C_43668050<>(c_20729986));
    }

    private C_43668050(C_43668050.C_20729986<T> c_20729986) {
        this.f_85541185 = c_20729986;
    }

    @Environment(EnvType.CLIENT)
    public T m_15094041(int i, PlayerInventory playerInventory) {
        return this.f_85541185.m_73979483(i, playerInventory);
    }

    interface C_20729986<T extends InventoryMenu> {
        @Environment(EnvType.CLIENT)
        T m_73979483(int i, PlayerInventory playerInventory);
    }
}

