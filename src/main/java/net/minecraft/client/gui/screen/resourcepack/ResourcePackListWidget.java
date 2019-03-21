package net.minecraft.client.gui.screen.resourcepack;

import com.mojang.blaze3d.vertex.Tessellator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public abstract class ResourcePackListWidget extends EntryListWidget<ResourcePackEntry> {
    private final Minecraft minecraft;
    private final Text f_29295691;

    public ResourcePackListWidget(Minecraft minecraft, int i, int j, Text text) {
        super(minecraft, i, j, 32, j - 55 + 4, 36);
        this.minecraft = minecraft;
        this.centerAlongY = false;
        this.setHeader(true, (int)(9.0F * 1.5F));
        this.f_29295691 = text;
    }

    @Override
    protected void renderHeader(int i, int j, Tessellator tessellator) {
        Text text = new LiteralText("").append(this.f_29295691).setFormatting(Formatting.UNDERLINE, Formatting.BOLD);
        this.minecraft
            .textRenderer
            .draw(
                text.getFormattedString(),
                i + this.width / 2 - this.minecraft.textRenderer.getWidth(text.getFormattedString()) / 2,
                Math.min(this.minY + 3, j),
                16777215
            );
    }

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

