package net.minecraft.client.gui.screen.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.EntryListWidget__Entry;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class ControlsListWidget__CategoryEntry implements EntryListWidget__Entry {
    private final String name;
    private final int nameWidth;

    public ControlsListWidget__CategoryEntry(ControlsListWidget var1, String var2) {
        this.controlListWidget = var1;
        this.name = I18n.translate(var2);
        this.nameWidth = ControlsListWidget.getMinecraftClient(var1).textRenderer.getWidth(this.name);
    }

    @Override
    public void render(int var1, int var2, int var3, int var4, int var5, Tesselator var6, int var7, int var8, boolean var9) {
        ControlsListWidget.getMinecraftClient(this.controlListWidget)
            .textRenderer
            .draw(
                this.name,
                ControlsListWidget.getMinecraftClient(this.controlListWidget).screen.width / 2 - this.nameWidth / 2,
                var3 + var5 - ControlsListWidget.getMinecraftClient(this.controlListWidget).textRenderer.fontHeight - 1,
                16777215
            );
    }

    @Override
    public boolean mouseClicked(int var1, int var2, int var3, int var4, int var5, int var6) {
        return false;
    }

    @Override
    public void mouseReleased(int var1, int var2, int var3, int var4, int var5, int var6) {
    }

    @Override
    public void renderOutOfBounds(int var1, int var2, int var3) {
    }
}

