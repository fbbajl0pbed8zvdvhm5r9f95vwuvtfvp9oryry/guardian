package net.minecraft.client.gui.screen.resourcepack;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.text.Formatting;

@Environment(EnvType.CLIENT)
public abstract class ResourcePackListWidget extends EntryListWidget<ResourcePackEntry> {
    protected final Minecraft minecraft;

    public ResourcePackListWidget(Minecraft minecraft, int i, int j) {
        super(minecraft, i, j, 32, j - 55 + 4, 36);
        this.minecraft = minecraft;
        this.centerAlongY = false;
        this.setHeader(true, (int)(minecraft.textRenderer.fontHeight * 1.5F));
    }

    @Override
    protected void renderHeader(int i, int j, Tesselator tesselator) {
        String string = Formatting.UNDERLINE + "" + Formatting.BOLD + this.getTitle();
        this.minecraft.textRenderer.draw(string, i + this.width / 2 - this.minecraft.textRenderer.getWidth(string) / 2, Math.min(this.minY + 3, j), 16777215);
    }

    protected abstract String getTitle();

    @Override
    public int getRowWidth() {
        return this.width;
    }

    @Override
    protected int getScrollbarPosition() {
        return this.maxX - 6;
    }

    public void m_37843945(ResourcePackEntry resourcePackEntry) {
        super.add(resourcePackEntry);
    }
}

