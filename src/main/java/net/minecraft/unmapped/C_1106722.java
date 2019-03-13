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
public class C_1106722 {
    private static final Logger f_1887757 = LogManager.getLogger();
    private static final Map<C_1533903<?>, C_1106722.C_1917221<?, ?>> f_5484667 = Maps.newHashMap();

    public static <T extends InventoryMenu> void m_5101315(@Nullable C_1533903<T> c_1533903, Minecraft minecraft, int i, Text text) {
        if (c_1533903 == null) {
            f_1887757.warn("Trying to open invalid screen with name: {}", text.getString());
        } else {
            C_1106722.C_1917221<T, ?> c_1917221 = m_0252899(c_1533903);
            if (c_1917221 == null) {
                f_1887757.warn("Failed to create screen for menu type: {}", Registry.f_8491293.getKey(c_1533903));
            } else {
                c_1917221.m_6287100(text, c_1533903, minecraft, i);
            }
        }
    }

    @Nullable
    private static <T extends InventoryMenu> C_1106722.C_1917221<T, ?> m_0252899(C_1533903<T> c_1533903) {
        return (C_1106722.C_1917221<T, ?>)f_5484667.get(c_1533903);
    }

    private static <M extends InventoryMenu, U extends Screen & C_0984390<M>> void m_0095097(
        C_1533903<? extends M> c_1533903, C_1106722.C_1917221<M, U> c_1917221
    ) {
        C_1106722.C_1917221<?, ?> c_19172212 = f_5484667.put(c_1533903, c_1917221);
        if (c_19172212 != null) {
            throw new IllegalStateException("Duplicate registration for " + Registry.f_8491293.getKey(c_1533903));
        }
    }

    public static boolean m_6597348() {
        boolean bl = false;

        for (C_1533903<?> c_1533903 : Registry.f_8491293) {
            if (!f_5484667.containsKey(c_1533903)) {
                f_1887757.debug("Menu {} has no matching screen", Registry.f_8491293.getKey(c_1533903));
                bl = true;
            }
        }

        return bl;
    }

    static {
        m_0095097(C_1533903.f_9105100, ChestScreen::new);
        m_0095097(C_1533903.f_6560232, ChestScreen::new);
        m_0095097(C_1533903.f_9971792, ChestScreen::new);
        m_0095097(C_1533903.f_4177482, ChestScreen::new);
        m_0095097(C_1533903.f_5041386, ChestScreen::new);
        m_0095097(C_1533903.f_4307313, ChestScreen::new);
        m_0095097(C_1533903.f_0583352, DispenserScreen::new);
        m_0095097(C_1533903.f_6242683, AnvilScreen::new);
        m_0095097(C_1533903.f_3810458, BeaconScreen::new);
        m_0095097(C_1533903.f_5900494, C_9897435::new);
        m_0095097(C_1533903.f_2404931, BrewingStandScreen::new);
        m_0095097(C_1533903.f_9034094, CraftingTableScreen::new);
        m_0095097(C_1533903.f_0993817, EnchantingTableScreen::new);
        m_0095097(C_1533903.f_7258191, C_5924012::new);
        m_0095097(C_1533903.f_3555545, C_6412111::new);
        m_0095097(C_1533903.f_1380855, HopperScreen::new);
        m_0095097(C_1533903.f_9995608, C_3887502::new);
        m_0095097(C_1533903.f_4257902, C_7032605::new);
        m_0095097(C_1533903.f_5196998, VillagerScreen::new);
        m_0095097(C_1533903.f_4433999, ShulkerInventoryScreen::new);
        m_0095097(C_1533903.f_4014549, C_9349631::new);
        m_0095097(C_1533903.f_9211856, C_0194897::new);
        m_0095097(C_1533903.f_1157197, C_1043478::new);
    }

    @Environment(EnvType.CLIENT)
    interface C_1917221<T extends InventoryMenu, U extends Screen & C_0984390<T>> {
        default void m_6287100(Text text, C_1533903<T> c_1533903, Minecraft minecraft, int i) {
            U screen = this.create(c_1533903.m_0667897(i, minecraft.player.inventory), minecraft.player.inventory, text);
            minecraft.player.menu = screen.m_6059588();
            minecraft.openScreen(screen);
        }

        U create(T inventoryMenu, PlayerInventory playerInventory, Text text);
    }
}

