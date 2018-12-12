package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.inventory.menu.FurnaceScreen;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class C_9897435 extends FurnaceScreen {
    private static final Identifier f_6787792 = new Identifier("textures/gui/container/blast_furnace.png");

    public C_9897435(PlayerInventory playerInventory, Inventory inventory) {
        super(new C_8710623(playerInventory, inventory), new C_1333219(), playerInventory, inventory);
    }

    @Override
    protected Identifier m_6016723() {
        return f_6787792;
    }
}

