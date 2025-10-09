package net.minecraft.client.gui.screen.ingame;

import com.google.common.collect.Ordering;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.widget.TextWidget;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffectUtil;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.MutableText;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Colors;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class StatusEffectsDisplay {
    private static final Identifier field_63532 = Identifier.ofVanilla("container/inventory/effect_background");
    private static final Identifier field_63533 = Identifier.ofVanilla("container/inventory/effect_background_ambient");
    private static final int field_63534 = 18;
    public static final int field_63530 = 7;
    private static final int field_63535 = 32;
    public static final int field_63531 = 32;
    private final HandledScreen<?> parent;
    private final MinecraftClient client;

    public StatusEffectsDisplay(HandledScreen<?> parent) {
        this.parent = parent;
        this.client = MinecraftClient.getInstance();
    }

    public boolean shouldHideStatusEffectHud() {
        int i = this.parent.x + this.parent.backgroundWidth + 2;
        int j = this.parent.width - i;
        return j >= 32;
    }

    public void method_75368(DrawContext drawContext, int i, int j) {
        int k = this.parent.x + this.parent.backgroundWidth + 2;
        int l = this.parent.width - k;
        Collection<StatusEffectInstance> collection = this.client.player.getStatusEffects();
        if (!collection.isEmpty() && l >= 32) {
            int m = l >= 120 ? l - 7 : 32;
            int n = 33;
            if (collection.size() > 5) {
                n = 132 / (collection.size() - 1);
            }

            this.drawStatusEffects(drawContext, collection, k, n, i, j, m);
        }
    }

    private void drawStatusEffects(DrawContext context, Collection<StatusEffectInstance> collection, int i, int j, int k, int l, int m) {
        Iterable<StatusEffectInstance> iterable = Ordering.natural().sortedCopy(collection);
        int n = this.parent.y;
        TextRenderer textRenderer = this.parent.getTextRenderer();

        for (StatusEffectInstance statusEffectInstance : iterable) {
            boolean bl = statusEffectInstance.isAmbient();
            Text text = this.getStatusEffectDescription(statusEffectInstance);
            int o = this.drawStatusEffectBackgrounds(context, textRenderer, text, i, n, bl, m);
            this.method_75369(context, statusEffectInstance, text, textRenderer, i, n, o, j, k, l);
            context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, InGameHud.getEffectTexture(statusEffectInstance.getEffectType()), i + 7, n + 7, 18, 18);
            n += j;
        }
    }

    private int drawStatusEffectBackgrounds(DrawContext context, TextRenderer textRenderer, Text text, int i, int j, boolean bl, int k) {
        int l = Math.min(k, 32 + textRenderer.getWidth(text) + 7);
        context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, bl ? field_63533 : field_63532, i, j, l, 32);
        return l;
    }

    private void method_75369(
        DrawContext drawContext, StatusEffectInstance statusEffectInstance, Text text, TextRenderer textRenderer, int i, int j, int k, int l, int m, int n
    ) {
        int o = i + 32;
        int p = j + 7;
        int q = k - 32 - 7;
        Text text2 = StatusEffectUtil.getDurationText(statusEffectInstance, 1.0F, this.client.world.getTickManager().getTickRate());
        boolean bl2;
        if (q > 0) {
            boolean bl = textRenderer.getWidth(text) > q;
            OrderedText orderedText = bl ? TextWidget.trim(text, textRenderer, q) : text.asOrderedText();
            drawContext.drawTextWithShadow(textRenderer, orderedText, o, p, -1);
            drawContext.drawTextWithShadow(textRenderer, text2, o, p + 9, Colors.GRAY);
            bl2 = bl;
        } else {
            bl2 = true;
        }

        if (bl2 && m >= i && m <= i + k && n >= j && n <= j + l) {
            drawContext.drawTooltip(this.parent.getTextRenderer(), List.of(text, text2), Optional.empty(), m, n);
        }
    }

    private Text getStatusEffectDescription(StatusEffectInstance statusEffect) {
        MutableText mutableText = statusEffect.getEffectType().value().getName().copy();
        if (statusEffect.getAmplifier() >= 1 && statusEffect.getAmplifier() <= 9) {
            mutableText.append(ScreenTexts.SPACE).append(Text.translatable("enchantment.level." + (statusEffect.getAmplifier() + 1)));
        }

        return mutableText;
    }
}

