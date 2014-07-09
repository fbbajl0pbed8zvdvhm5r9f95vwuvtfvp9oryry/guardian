package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface EntryListWidget__Entry {
    void renderOutOfBounds(int i, int j, int k);

    void render(int i, int j, int k, int l, int m, int n, int o, boolean bl);

    boolean mouseClicked(int i, int j, int k, int l, int m, int n);

    void mouseReleased(int i, int j, int k, int l, int m, int n);
}

