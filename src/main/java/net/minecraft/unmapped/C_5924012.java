package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.inventory.menu.FurnaceScreen;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class C_5924012 extends FurnaceScreen<C_9208451> {
    private static final Identifier f_0001502 = new Identifier("textures/gui/container/furnace.png");

    public C_5924012(C_9208451 c_9208451, PlayerInventory playerInventory, Text text) {
        super(c_9208451, new C_4180990(), playerInventory, text);
    }

    @Override
    protected Identifier m_6016723() {
        return f_0001502;
    }
}

