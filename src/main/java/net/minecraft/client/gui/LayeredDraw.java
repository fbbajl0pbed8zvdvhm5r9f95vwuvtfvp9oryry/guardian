package net.minecraft.client.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class LayeredDraw {
    public static final float Z_SEPARATION = 200.0F;
    private final List<LayeredDraw.Layer> layers = new ArrayList<>();

    public LayeredDraw add(LayeredDraw.Layer layer) {
        this.layers.add(layer);
        return this;
    }

    public LayeredDraw add(LayeredDraw layeredDraw, BooleanSupplier renderInner) {
        return this.add((guiGraphics, f) -> {
            if (renderInner.getAsBoolean()) {
                layeredDraw.renderInner(guiGraphics, f);
            }
        });
    }

    public void render(GuiGraphics guiGraphics, float partialTick) {
        guiGraphics.pose().pushPose();
        this.renderInner(guiGraphics, partialTick);
        guiGraphics.pose().popPose();
    }

    private void renderInner(GuiGraphics guiGraphics, float partialTick) {
        for (LayeredDraw.Layer layer : this.layers) {
            layer.render(guiGraphics, partialTick);
            guiGraphics.pose().translate(0.0F, 0.0F, 200.0F);
        }
    }

    @Environment(EnvType.CLIENT)
    public interface Layer {
        void render(GuiGraphics guiGraphics, float partialTick);
    }
}

