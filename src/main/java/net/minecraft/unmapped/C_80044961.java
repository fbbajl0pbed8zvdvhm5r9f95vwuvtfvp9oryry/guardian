package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.inventory.menu.FurnaceScreen;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class C_80044961 extends FurnaceScreen {
    private static final Identifier f_01785503 = new Identifier("textures/gui/container/smoker.png");

    public C_80044961(PlayerInventory playerInventory, Inventory inventory) {
        super(new C_85402711(playerInventory, inventory), new C_08988566(), playerInventory, inventory);
    }

    @Override
    protected Identifier m_76500297() {
        return f_01785503;
    }
}

