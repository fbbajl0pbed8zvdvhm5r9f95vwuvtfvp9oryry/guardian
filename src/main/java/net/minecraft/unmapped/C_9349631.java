package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.inventory.menu.FurnaceScreen;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class C_9349631 extends FurnaceScreen<C_3882954> {
    private static final Identifier f_1111603 = new Identifier("textures/gui/container/smoker.png");

    public C_9349631(C_3882954 c_3882954, PlayerInventory playerInventory, Text text) {
        super(c_3882954, new C_9854977(), playerInventory, text);
    }

    @Override
    protected Identifier m_6016723() {
        return f_1111603;
    }
}

