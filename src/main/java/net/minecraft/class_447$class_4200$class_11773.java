package net.minecraft;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.screen.ButtonTextures;
import net.minecraft.client.gui.screen.StatsScreen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.TexturedButtonWidget;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
class class_447$class_4200$class_11773 extends class_447$class_4200$class_11772 {
    private static final Identifier field_62155 = Identifier.ofVanilla("statistics/block_mined");
    private static final Identifier field_62156 = Identifier.ofVanilla("statistics/item_broken");
    private static final Identifier field_62157 = Identifier.ofVanilla("statistics/item_crafted");
    private static final Identifier field_62158 = Identifier.ofVanilla("statistics/item_used");
    private static final Identifier field_62159 = Identifier.ofVanilla("statistics/item_picked_up");
    private static final Identifier field_62160 = Identifier.ofVanilla("statistics/item_dropped");
    private final class_447$class_4200$class_11773.class_11774 field_62161;
    private final class_447$class_4200$class_11773.class_11774 field_62162;
    private final class_447$class_4200$class_11773.class_11774 field_62163;
    private final class_447$class_4200$class_11773.class_11774 field_62164;
    private final class_447$class_4200$class_11773.class_11774 field_62165;
    private final class_447$class_4200$class_11773.class_11774 field_62166;
    private final List<ClickableWidget> field_62167;

    class_447$class_4200$class_11773(final StatsScreen.ItemStatsListWidget param1) {
        this.field_62154 = var1;
        this.field_62167 = new ArrayList<>();
        this.field_62161 = new class_447$class_4200$class_11773.class_11774(0, field_62155);
        this.field_62162 = new class_447$class_4200$class_11773.class_11774(1, field_62156);
        this.field_62163 = new class_447$class_4200$class_11773.class_11774(2, field_62157);
        this.field_62164 = new class_447$class_4200$class_11773.class_11774(3, field_62158);
        this.field_62165 = new class_447$class_4200$class_11773.class_11774(4, field_62159);
        this.field_62166 = new class_447$class_4200$class_11773.class_11774(5, field_62160);
        this.field_62167.addAll(List.of(this.field_62161, this.field_62162, this.field_62163, this.field_62164, this.field_62165, this.field_62166));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, boolean hovered, float deltaTicks) {
        this.field_62161.setPosition(this.getContentX() + this.field_62154.getIconX(0) - 18, this.getContentY() + 1);
        this.field_62161.render(context, mouseX, mouseY, deltaTicks);
        this.field_62162.setPosition(this.getContentX() + this.field_62154.getIconX(1) - 18, this.getContentY() + 1);
        this.field_62162.render(context, mouseX, mouseY, deltaTicks);
        this.field_62163.setPosition(this.getContentX() + this.field_62154.getIconX(2) - 18, this.getContentY() + 1);
        this.field_62163.render(context, mouseX, mouseY, deltaTicks);
        this.field_62164.setPosition(this.getContentX() + this.field_62154.getIconX(3) - 18, this.getContentY() + 1);
        this.field_62164.render(context, mouseX, mouseY, deltaTicks);
        this.field_62165.setPosition(this.getContentX() + this.field_62154.getIconX(4) - 18, this.getContentY() + 1);
        this.field_62165.render(context, mouseX, mouseY, deltaTicks);
        this.field_62166.setPosition(this.getContentX() + this.field_62154.getIconX(5) - 18, this.getContentY() + 1);
        this.field_62166.render(context, mouseX, mouseY, deltaTicks);
        if (this.field_62154.selectedStatType != null) {
            int i = this.field_62154.getIconX(this.field_62154.getHeaderIndex(this.field_62154.selectedStatType)) - 36;
            Identifier identifier = this.field_62154.listOrder == 1 ? StatsScreen.SORT_UP_TEXTURE : StatsScreen.SORT_DOWN_TEXTURE;
            context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, identifier, this.getContentX() + i, this.getContentY() + 1, 18, 18);
        }
    }

    @Override
    public List<? extends Element> children() {
        return this.field_62167;
    }

    @Override
    public List<? extends Selectable> selectableChildren() {
        return this.field_62167;
    }

    @Environment(EnvType.CLIENT)
    class class_11774 extends TexturedButtonWidget {
        private final Identifier field_62168;

        class_11774(final int i, final Identifier identifier) {
            super(
                18,
                18,
                new ButtonTextures(StatsScreen.HEADER_TEXTURE, StatsScreen.SLOT_TEXTURE),
                buttonWidget -> itemStatsListWidget.selectStatType(itemStatsListWidget.getStatType(i)),
                class_447$class_4200$class_11773.this.field_62154.getStatType(i).getName()
            );
            this.field_62168 = identifier;
            this.setTooltip(Tooltip.of(this.getMessage()));
        }

        @Override
        public void renderWidget(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
            Identifier identifier = this.textures.get(this.isInteractable(), this.isSelected());
            context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, identifier, this.getX(), this.getY(), this.width, this.height);
            context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, this.field_62168, this.getX(), this.getY(), this.width, this.height);
        }
    }
}

