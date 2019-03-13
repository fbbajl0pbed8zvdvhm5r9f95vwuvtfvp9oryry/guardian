package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.inventory.menu.AnvilScreen;
import net.minecraft.client.gui.screen.inventory.menu.BeaconScreen;
import net.minecraft.client.gui.screen.inventory.menu.BrewingStandScreen;
import net.minecraft.client.gui.screen.inventory.menu.ChestScreen;
import net.minecraft.client.gui.screen.inventory.menu.CraftingTableScreen;
import net.minecraft.client.gui.screen.inventory.menu.DispenserScreen;
import net.minecraft.client.gui.screen.inventory.menu.EnchantingTableScreen;
import net.minecraft.client.gui.screen.inventory.menu.HopperScreen;
import net.minecraft.client.gui.screen.inventory.menu.ShulkerInventoryScreen;
import net.minecraft.client.gui.screen.inventory.menu.VillagerScreen;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.text.Text;
import net.minecraft.util.registry.Registry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_46236334 {
    private static final Logger f_84894464 = LogManager.getLogger();
    private static final Map<C_43668050<?>, C_46236334.C_78633587<?, ?>> f_28715405 = Maps.newHashMap();

    public static <T extends InventoryMenu> void m_93366123(@Nullable C_43668050<T> c_43668050, Minecraft minecraft, int i, Text text) {
        if (c_43668050 == null) {
            f_84894464.warn("Trying to open invalid screen with name: {}", text.getString());
        } else {
            C_46236334.C_78633587<T, ?> c_78633587 = m_03296000(c_43668050);
            if (c_78633587 == null) {
                f_84894464.warn("Failed to create screen for menu type: {}", Registry.MENU.getKey(c_43668050));
            } else {
                c_78633587.m_63282463(text, c_43668050, minecraft, i);
            }
        }
    }

    @Nullable
    private static <T extends InventoryMenu> C_46236334.C_78633587<T, ?> m_03296000(C_43668050<T> c_43668050) {
        return (C_46236334.C_78633587<T, ?>)f_28715405.get(c_43668050);
    }

    private static <M extends InventoryMenu, U extends Screen & C_20060509<M>> void m_20709210(
        C_43668050<? extends M> c_43668050, C_46236334.C_78633587<M, U> c_78633587
    ) {
        C_46236334.C_78633587<?, ?> c_786335872 = f_28715405.put(c_43668050, c_78633587);
        if (c_786335872 != null) {
            throw new IllegalStateException("Duplicate registration for " + Registry.MENU.getKey(c_43668050));
        }
    }

    public static boolean m_00453105() {
        boolean bl = false;

        for (C_43668050<?> c_43668050 : Registry.MENU) {
            if (!f_28715405.containsKey(c_43668050)) {
                f_84894464.debug("Menu {} has no matching screen", Registry.MENU.getKey(c_43668050));
                bl = true;
            }
        }

        return bl;
    }

    static {
        m_20709210(C_43668050.f_80070632, ChestScreen::new);
        m_20709210(C_43668050.f_75948734, ChestScreen::new);
        m_20709210(C_43668050.f_91508518, ChestScreen::new);
        m_20709210(C_43668050.f_90960867, ChestScreen::new);
        m_20709210(C_43668050.f_82180523, ChestScreen::new);
        m_20709210(C_43668050.f_72526479, ChestScreen::new);
        m_20709210(C_43668050.f_18762741, DispenserScreen::new);
        m_20709210(C_43668050.f_15993649, AnvilScreen::new);
        m_20709210(C_43668050.f_41582328, BeaconScreen::new);
        m_20709210(C_43668050.f_87887084, C_85226616::new);
        m_20709210(C_43668050.f_16610469, BrewingStandScreen::new);
        m_20709210(C_43668050.f_59305305, CraftingTableScreen::new);
        m_20709210(C_43668050.f_80858450, EnchantingTableScreen::new);
        m_20709210(C_43668050.f_06019961, C_67613473::new);
        m_20709210(C_43668050.f_06529399, C_73406004::new);
        m_20709210(C_43668050.f_12105748, HopperScreen::new);
        m_20709210(C_43668050.f_08944034, C_33440622::new);
        m_20709210(C_43668050.f_49443220, C_00947821::new);
        m_20709210(C_43668050.f_36942143, VillagerScreen::new);
        m_20709210(C_43668050.f_66655799, ShulkerInventoryScreen::new);
        m_20709210(C_43668050.f_80069621, C_80044961::new);
        m_20709210(C_43668050.f_24609747, C_29018175::new);
        m_20709210(C_43668050.f_88730397, C_17879228::new);
    }

    @Environment(EnvType.CLIENT)
    interface C_78633587<T extends InventoryMenu, U extends Screen & C_20060509<T>> {
        default void m_63282463(Text text, C_43668050<T> c_43668050, Minecraft minecraft, int i) {
            U screen = this.m_45880543(c_43668050.m_15094041(i, minecraft.player.inventory), minecraft.player.inventory, text);
            minecraft.player.menu = screen.m_74903897();
            minecraft.openScreen(screen);
        }

        U m_45880543(T inventoryMenu, PlayerInventory playerInventory, Text text);
    }
}

