package net.minecraft.client.gui.screen.resourcepack;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.render.Tessellator;
import net.minecraft.util.Formatting;

@Environment(EnvType.CLIENT)
public abstract class ResourcePackListWidget extends EntryListWidget {
    protected final MinecraftClient clientInstance;
    protected final List widgets;

    public ResourcePackListWidget(MinecraftClient var1, int var2, int var3, List var4) {
        super(var1, var2, var3, 32, var3 - 55 + 4, 36);
        this.clientInstance = var1;
        this.widgets = var4;
        this.centerListVertically = false;
        this.setRenderHeader(true, (int)(var1.textRenderer.fontHeight * 1.5F));
    }

    @Override
    protected void renderHeader(int var1, int var2, Tessellator var3) {
        String var4 = Formatting.UNDERLINE + "" + Formatting.BOLD + this.getTitle();
        this.clientInstance
            .textRenderer
            .draw(var4, var1 + this.width / 2 - this.clientInstance.textRenderer.getStringWidth(var4) / 2, Math.min(this.yStart + 3, var2), 16777215);
    }

    protected abstract String getTitle();

    public List getWidgets() {
        return this.widgets;
    }

    @Override
    protected int getItemCount() {
        return this.getWidgets().size();
    }

    public ResourcePackWidget method_6808(int var1) {
        return (ResourcePackWidget)this.getWidgets().get(var1);
    }

    @Override
    public int getRowWidth() {
        return this.width;
    }

    @Override
    protected int getScrollbarPosition() {
        return this.xEnd - 6;
    }
}

