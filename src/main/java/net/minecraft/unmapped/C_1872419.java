package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.resource.Identifier;

public class C_1872419 extends Item {
    private final int f_8257393;
    private final String f_3966987;

    public C_1872419(int i, String string, Item.Properties properties) {
        super(properties);
        this.f_8257393 = i;
        this.f_3966987 = "textures/entity/horse/armor/horse_armor_" + string + ".png";
    }

    @Environment(EnvType.CLIENT)
    public Identifier m_2775234() {
        return new Identifier(this.f_3966987);
    }

    public int m_6794855() {
        return this.f_8257393;
    }
}

