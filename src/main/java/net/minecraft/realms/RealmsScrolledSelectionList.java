package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.Tessellator;

@Environment(EnvType.CLIENT)
public abstract class RealmsScrolledSelectionList extends ListWidget {
    public RealmsScrolledSelectionList(int var1, int var2, int var3, int var4, int var5) {
        super(MinecraftClient.getInstance(), var1, var2, var3, var4, var5);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        super.render(var1, var2, var3);
    }

    public int width() {
        return super.width;
    }

    public int method_6736() {
        return super.lastMouseY;
    }

    public int method_6737() {
        return super.lastMouseX;
    }

    protected abstract void renderItem(int i, int j, int k, int l, Tezzelator tezzelator, int m, int n);

    @Override
    protected void renderItem(int var1, int var2, int var3, int var4, Tessellator var5, int var6, int var7) {
        this.renderItem(var1, var2, var3, var4, Tezzelator.instance, var6, var7);
    }
}

