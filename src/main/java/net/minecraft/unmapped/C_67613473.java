package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.inventory.menu.FurnaceScreen;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class C_67613473 extends FurnaceScreen {
    private static final Identifier f_98289348 = new Identifier("textures/gui/container/furnace.png");

    public C_67613473(PlayerInventory playerInventory, Inventory inventory) {
        super(new C_55596534(playerInventory, inventory), new C_07851555(), playerInventory, inventory);
    }

    @Override
    protected Identifier m_76500297() {
        return f_98289348;
    }
}

