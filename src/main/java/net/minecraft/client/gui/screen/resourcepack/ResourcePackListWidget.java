package net.minecraft.client.gui.screen.resourcepack;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.text.Formatting;

@Environment(EnvType.CLIENT)
public abstract class ResourcePackListWidget extends EntryListWidget {
    protected final Minecraft minecraft;
    protected final List packs;

    public ResourcePackListWidget(Minecraft var1, int var2, int var3, List var4) {
        super(var1, var2, var3, 32, var3 - 55 + 4, 36);
        this.minecraft = var1;
        this.packs = var4;
        this.centerAlongY = false;
        this.setHeader(true, (int)(var1.textRenderer.fontHeight * 1.5F));
    }

    @Override
    protected void renderHeader(int var1, int var2, Tesselator var3) {
        String var4 = Formatting.UNDERLINE + "" + Formatting.BOLD + this.getTitle();
        this.minecraft.textRenderer.draw(var4, var1 + this.width / 2 - this.minecraft.textRenderer.getWidth(var4) / 2, Math.min(this.minY + 3, var2), 16777215);
    }

    protected abstract String getTitle();

    public List getPacks() {
        return this.packs;
    }

    @Override
    protected int size() {
        return this.getPacks().size();
    }

    public ResourcePackEntry getEntry(int var1) {
        return (ResourcePackEntry)this.getPacks().get(var1);
    }

    @Override
    public int getRowWidth() {
        return this.width;
    }

    @Override
    protected int getScrollbarPosition() {
        return this.maxX - 6;
    }
}

