package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.resource.Identifier;

public class C_47293892 extends Item {
    private final int f_66487180;
    private final String f_85682772;

    public C_47293892(int i, String string, Item.Properties properties) {
        super(properties);
        this.f_66487180 = i;
        this.f_85682772 = "textures/entity/horse/armor/horse_armor_" + string + ".png";
    }

    @Environment(EnvType.CLIENT)
    public Identifier m_06029808() {
        return new Identifier(this.f_85682772);
    }

    public int m_34355098() {
        return this.f_66487180;
    }
}

