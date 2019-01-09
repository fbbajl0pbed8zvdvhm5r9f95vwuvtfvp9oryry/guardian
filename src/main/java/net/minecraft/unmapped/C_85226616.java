package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.inventory.menu.FurnaceScreen;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class C_85226616 extends FurnaceScreen<C_15220194> {
    private static final Identifier f_32047657 = new Identifier("textures/gui/container/blast_furnace.png");

    public C_85226616(C_15220194 c_15220194, PlayerInventory playerInventory, Text text) {
        super(c_15220194, new C_28357396(), playerInventory, text);
    }

    @Override
    protected Identifier m_76500297() {
        return f_32047657;
    }
}

