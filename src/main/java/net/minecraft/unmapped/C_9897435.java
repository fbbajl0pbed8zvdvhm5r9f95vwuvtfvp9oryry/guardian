package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.inventory.menu.FurnaceScreen;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class C_9897435 extends FurnaceScreen<C_8710623> {
    private static final Identifier f_6787792 = new Identifier("textures/gui/container/blast_furnace.png");

    public C_9897435(C_8710623 c_8710623, PlayerInventory playerInventory, Text text) {
        super(c_8710623, new C_1333219(), playerInventory, text);
    }

    @Override
    protected Identifier m_6016723() {
        return f_6787792;
    }
}

