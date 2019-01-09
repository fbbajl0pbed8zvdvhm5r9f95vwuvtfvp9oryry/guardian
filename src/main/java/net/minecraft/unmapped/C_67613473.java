package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.inventory.menu.FurnaceScreen;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class C_67613473 extends FurnaceScreen<C_55596534> {
    private static final Identifier f_98289348 = new Identifier("textures/gui/container/furnace.png");

    public C_67613473(C_55596534 c_55596534, PlayerInventory playerInventory, Text text) {
        super(c_55596534, new C_07851555(), playerInventory, text);
    }

    @Override
    protected Identifier m_76500297() {
        return f_98289348;
    }
}

