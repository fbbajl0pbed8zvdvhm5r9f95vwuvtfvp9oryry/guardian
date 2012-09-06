package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class CarrotOnAStickItem extends Item {
    public CarrotOnAStickItem(int var1) {
        super(var1);
        this.setCreativeModeTab(CreativeModeTab.TRANSPORTATION);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isHandheld() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRotate() {
        return true;
    }
}

