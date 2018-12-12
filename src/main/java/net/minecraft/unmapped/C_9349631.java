package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.inventory.menu.FurnaceScreen;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class C_9349631 extends FurnaceScreen {
    private static final Identifier f_1111603 = new Identifier("textures/gui/container/smoker.png");

    public C_9349631(PlayerInventory playerInventory, Inventory inventory) {
        super(new C_3882954(playerInventory, inventory), new C_9854977(), playerInventory, inventory);
    }

    @Override
    protected Identifier m_6016723() {
        return f_1111603;
    }
}

