package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.inventory.menu.FurnaceScreen;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class C_85226616 extends FurnaceScreen {
    private static final Identifier f_32047657 = new Identifier("textures/gui/container/blast_furnace.png");

    public C_85226616(PlayerInventory playerInventory, Inventory inventory) {
        super(new C_15220194(playerInventory, inventory), new C_28357396(), playerInventory, inventory);
    }

    @Override
    protected Identifier m_76500297() {
        return f_32047657;
    }
}

