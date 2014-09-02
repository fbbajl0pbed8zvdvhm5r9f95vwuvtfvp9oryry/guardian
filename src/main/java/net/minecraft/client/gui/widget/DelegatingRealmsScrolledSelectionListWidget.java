package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.realms.RealmsScrolledSelectionList;

@Environment(EnvType.CLIENT)
public class DelegatingRealmsScrolledSelectionListWidget extends ListWidget {
    private final RealmsScrolledSelectionList list;

    public DelegatingRealmsScrolledSelectionListWidget(RealmsScrolledSelectionList var1, int var2, int var3, int var4, int var5, int var6) {
        super(MinecraftClient.getInstance(), var2, var3, var4, var5, var6);
        this.list = var1;
    }

    @Override
    protected int getEntryCount() {
        return this.list.getItemCount();
    }

    @Override
    protected void selectEntry(int var1, boolean var2, int var3, int var4) {
        this.list.selectItem(var1, var2, var3, var4);
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return this.list.isSelectedItem(var1);
    }

    @Override
    protected void renderBackground() {
        this.list.renderBackground();
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.list.renderItem(var1, var2, var3, var4, var5, var6);
    }

    public int getWidth() {
        return super.width;
    }

    public int getLastMouseY() {
        return super.lastMouseY;
    }

    public int getLastMouseX() {
        return super.lastMouseX;
    }

    @Override
    protected int getMaxPosition() {
        return this.list.getMaxPosition();
    }

    @Override
    protected int getScrollbarPosition() {
        return this.list.getScrollbarPosition();
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
    }
}

