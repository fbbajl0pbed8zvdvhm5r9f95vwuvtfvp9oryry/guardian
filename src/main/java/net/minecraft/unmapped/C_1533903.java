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

public class C_1533903<T extends InventoryMenu> {
    public static final C_1533903<ChestMenu> f_9105100 = m_3812201("generic_9x1", ChestMenu::m_5090616);
    public static final C_1533903<ChestMenu> f_6560232 = m_3812201("generic_9x2", ChestMenu::m_8387680);
    public static final C_1533903<ChestMenu> f_9971792 = m_3812201("generic_9x3", ChestMenu::m_3192124);
    public static final C_1533903<ChestMenu> f_4177482 = m_3812201("generic_9x4", ChestMenu::m_2958477);
    public static final C_1533903<ChestMenu> f_5041386 = m_3812201("generic_9x5", ChestMenu::m_8499286);
    public static final C_1533903<ChestMenu> f_4307313 = m_3812201("generic_9x6", ChestMenu::m_5058694);
    public static final C_1533903<DispenserMenu> f_0583352 = m_3812201("generic_3x3", DispenserMenu::new);
    public static final C_1533903<AnvilMenu> f_6242683 = m_3812201("anvil", AnvilMenu::new);
    public static final C_1533903<BeaconMenu> f_3810458 = m_3812201("beacon", BeaconMenu::new);
    public static final C_1533903<C_8710623> f_5900494 = m_3812201("blast_furnace", C_8710623::new);
    public static final C_1533903<BrewingStandMenu> f_2404931 = m_3812201("brewing_stand", BrewingStandMenu::new);
    public static final C_1533903<CraftingTableMenu> f_9034094 = m_3812201("crafting", CraftingTableMenu::new);
    public static final C_1533903<EnchantingTableMenu> f_0993817 = m_3812201("enchantment", EnchantingTableMenu::new);
    public static final C_1533903<C_9208451> f_7258191 = m_3812201("furnace", C_9208451::new);
    public static final C_1533903<C_5741807> f_3555545 = m_3812201("grindstone", C_5741807::new);
    public static final C_1533903<HopperMenu> f_1380855 = m_3812201("hopper", HopperMenu::new);
    public static final C_1533903<C_7635472> f_9995608 = m_3812201("lectern", (i, playerInventory) -> new C_7635472(i));
    public static final C_1533903<C_3067825> f_4257902 = m_3812201("loom", C_3067825::new);
    public static final C_1533903<TraderMenu> f_5196998 = m_3812201("merchant", TraderMenu::new);
    public static final C_1533903<ShulkerBoxMenu> f_4433999 = m_3812201("shulker_box", ShulkerBoxMenu::new);
    public static final C_1533903<C_3882954> f_4014549 = m_3812201("smoker", C_3882954::new);
    public static final C_1533903<C_3644595> f_9211856 = m_3812201("cartography", C_3644595::new);
    public static final C_1533903<C_2284157> f_1157197 = m_3812201("stonecutter", C_2284157::new);
    private final C_1533903.C_3386908<T> f_1401828;

    private static <T extends InventoryMenu> C_1533903<T> m_3812201(String string, C_1533903.C_3386908<T> c_3386908) {
        return Registry.register(Registry.f_8491293, string, new C_1533903<>(c_3386908));
    }

    private C_1533903(C_1533903.C_3386908<T> c_3386908) {
        this.f_1401828 = c_3386908;
    }

    @Environment(EnvType.CLIENT)
    public T m_0667897(int i, PlayerInventory playerInventory) {
        return this.f_1401828.create(i, playerInventory);
    }

    interface C_3386908<T extends InventoryMenu> {
        @Environment(EnvType.CLIENT)
        T create(int i, PlayerInventory playerInventory);
    }
}

