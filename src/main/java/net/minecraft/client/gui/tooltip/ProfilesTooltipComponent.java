package net.minecraft.client.gui.tooltip;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11786;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.item.tooltip.TooltipData;
import net.minecraft.util.Colors;

@Environment(EnvType.CLIENT)
public class ProfilesTooltipComponent implements TooltipComponent {
    private static final int field_52140 = 10;
    private static final int field_52141 = 2;
    private final List<class_11786.class_11787> profiles;

    public ProfilesTooltipComponent(ProfilesTooltipComponent.ProfilesData data) {
        this.profiles = data.profiles();
    }

    @Override
    public int getHeight(TextRenderer textRenderer) {
        return this.profiles.size() * 12 + 2;
    }

    private static String method_73431(class_11786.class_11787 lvt0) {
        return lvt0.method_73502().getName();
    }

    @Override
    public int getWidth(TextRenderer textRenderer) {
        int i = 0;

        for (class_11786.class_11787 lvt4 : this.profiles) {
            int j = textRenderer.getWidth(method_73431(lvt4));
            if (j > i) {
                i = j;
            }
        }

        return i + 10 + 6;
    }

    @Override
    public void drawItems(TextRenderer textRenderer, int x, int y, int width, int height, DrawContext context) {
        for (int i = 0; i < this.profiles.size(); i++) {
            class_11786.class_11787 lvt8 = this.profiles.get(i);
            int j = y + 2 + i * 12;
            PlayerSkinDrawer.draw(context, lvt8.method_73503(), x + 2, j, 10);
            context.drawTextWithShadow(textRenderer, method_73431(lvt8), x + 10 + 4, j + 2, Colors.WHITE);
        }
    }

    @Environment(EnvType.CLIENT)
    public record ProfilesData(List<class_11786.class_11787> profiles) implements TooltipData {
    }
}

