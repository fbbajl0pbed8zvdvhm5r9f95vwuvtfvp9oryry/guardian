package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.inventory.menu.FurnaceScreen;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class C_80044961 extends FurnaceScreen<C_85402711> {
    private static final Identifier f_01785503 = new Identifier("textures/gui/container/smoker.png");

    public C_80044961(C_85402711 c_85402711, PlayerInventory playerInventory, Text text) {
        super(c_85402711, new C_08988566(), playerInventory, text);
    }

    @Override
    protected Identifier m_76500297() {
        return f_01785503;
    }
}

