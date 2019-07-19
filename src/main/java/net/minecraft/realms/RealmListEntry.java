package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.ObjectSelectionList;

@Environment(EnvType.CLIENT)
public abstract class RealmListEntry extends ObjectSelectionList.Entry<RealmListEntry> {
    public abstract void render(int var1, int var2, int var3, int var4, int var5, int var6, int var7, boolean var8, float var9);

    public boolean mouseClicked(double d, double e, int i) {
        return false;
    }
}

