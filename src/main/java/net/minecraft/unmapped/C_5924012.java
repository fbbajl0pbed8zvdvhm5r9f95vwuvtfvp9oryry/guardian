package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.inventory.menu.FurnaceScreen;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class C_5924012 extends FurnaceScreen {
    private static final Identifier f_0001502 = new Identifier("textures/gui/container/furnace.png");

    public C_5924012(PlayerInventory playerInventory, Inventory inventory) {
        super(new C_9208451(playerInventory, inventory), new C_4180990(), playerInventory, inventory);
    }

    @Override
    protected Identifier m_6016723() {
        return f_0001502;
    }
}

