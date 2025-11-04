package net.minecraft;

import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.Alignment;
import net.minecraft.client.font.TextConsumer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.MessageIndicator;
import net.minecraft.text.OrderedText;
import net.minecraft.util.math.ColorHelper;
import org.joml.Matrix3x2f;

@Environment(EnvType.CLIENT)
class class_338$class_12333 implements ChatHud.Backend {
    private final DrawContext field_64427;
    private final TextConsumer field_64428;
    private TextConsumer.Transformation field_64429;

    public class_338$class_12333(DrawContext drawContext) {
        this.field_64427 = drawContext;
        this.field_64428 = drawContext.getTextConsumer(DrawContext.HoverType.NONE, null);
        this.field_64429 = this.field_64428.getTransformation();
    }

    @Override
    public void updatePose(Consumer<Matrix3x2f> consumer) {
        consumer.accept(this.field_64427.getMatrices());
        this.field_64429 = this.field_64429.withPose(new Matrix3x2f(this.field_64427.getMatrices()));
    }

    @Override
    public void fill(int x1, int y1, int x2, int y2, int color) {
        this.field_64427.fill(x1, y1, x2, y2, color);
    }

    @Override
    public boolean text(int y, float opacity, OrderedText text) {
        this.field_64428.text(Alignment.LEFT, 0, y, this.field_64429.withOpacity(opacity), text);
        return false;
    }

    @Override
    public void indicator(int x1, int y1, int x2, int y2, float opacity, MessageIndicator indicator) {
        int i = ColorHelper.withAlpha(opacity, indicator.indicatorColor());
        this.field_64427.fill(x1, y1, x2, y2, i);
    }

    @Override
    public void indicatorIcon(int left, int bottom, boolean forceDraw, MessageIndicator indicator, MessageIndicator.Icon icon) {
    }
}

