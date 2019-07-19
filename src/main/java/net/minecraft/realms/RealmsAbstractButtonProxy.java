package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface RealmsAbstractButtonProxy<T extends AbstractRealmsButton<?>> {
    T getButton();

    boolean active();

    void active(boolean var1);

    boolean isVisible();

    void setVisible(boolean var1);
}

