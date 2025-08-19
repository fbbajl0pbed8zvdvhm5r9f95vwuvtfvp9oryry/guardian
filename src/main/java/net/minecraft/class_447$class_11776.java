package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.gui.screen.StatsScreen;
import net.minecraft.client.gui.tab.GridScreenTab;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
class class_447$class_11776 extends GridScreenTab {
    protected final EntryListWidget<?> field_62171;

    public class_447$class_11776(final StatsScreen param1, final Text text, final EntryListWidget entryListWidget) {
        super(text);
        this.field_62172 = var1;
        this.grid.add(entryListWidget, 1, 1);
        this.field_62171 = entryListWidget;
    }

    @Override
    public void refreshGrid(ScreenRect tabArea) {
        this.field_62171.position(this.field_62172.width, this.field_62172.layout.getContentHeight(), this.field_62172.layout.getHeaderHeight());
        super.refreshGrid(tabArea);
    }
}

