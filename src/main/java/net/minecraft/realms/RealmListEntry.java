package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.AlwaysSelectedEntryListWidget;

@Environment(EnvType.CLIENT)
public abstract class RealmListEntry extends AlwaysSelectedEntryListWidget.Entry<RealmListEntry> {
    @Override
    public abstract void render(int index, int y, int x, int width, int height, int mouseX, int mouseY, boolean hovering, float delta);

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return false;
    }
}

