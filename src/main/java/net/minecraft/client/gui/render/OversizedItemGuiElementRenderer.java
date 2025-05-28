package net.minecraft.client.gui.render;

import java.util.Objects;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.render.state.ItemGuiElementRenderState;
import net.minecraft.client.gui.render.state.special.OversizedItemGuiElementRenderState;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.util.math.MatrixStack;

@Environment(EnvType.CLIENT)
public class OversizedItemGuiElementRenderer extends SpecialGuiElementRenderer<OversizedItemGuiElementRenderState> {
    private boolean field_60989;
    @Nullable
    private Object field_60990;

    public OversizedItemGuiElementRenderer(VertexConsumerProvider.Immediate immediate) {
        super(immediate);
    }

    public boolean method_72115() {
        return this.field_60989;
    }

    public void method_72116() {
        this.field_60989 = false;
    }

    public void method_72117() {
        this.field_60990 = null;
    }

    @Override
    public Class<OversizedItemGuiElementRenderState> getElementClass() {
        return OversizedItemGuiElementRenderState.class;
    }

    protected void render(OversizedItemGuiElementRenderState oversizedItemGuiElementRenderState, MatrixStack matrixStack) {
        matrixStack.scale(1.0F, -1.0F, -1.0F);
        ItemGuiElementRenderState itemGuiElementRenderState = oversizedItemGuiElementRenderState.guiItemRenderState();
        ScreenRect screenRect = itemGuiElementRenderState.method_72125();
        Objects.requireNonNull(screenRect);
        float f = (screenRect.getLeft() + screenRect.getRight()) / 2.0F;
        float g = (screenRect.getTop() + screenRect.getBottom()) / 2.0F;
        float h = itemGuiElementRenderState.method_72122() + 8.0F;
        float i = itemGuiElementRenderState.method_72123() + 8.0F;
        matrixStack.translate((h - f) / 16.0F, (g - i) / 16.0F, 0.0F);
        ItemRenderState itemRenderState = itemGuiElementRenderState.method_72121();
        boolean bl = !itemRenderState.isSideLit();
        if (bl) {
            MinecraftClient.getInstance().gameRenderer.getDiffuseLighting().setShaderLights(DiffuseLighting.Type.ITEMS_FLAT);
        } else {
            MinecraftClient.getInstance().gameRenderer.getDiffuseLighting().setShaderLights(DiffuseLighting.Type.ITEMS_3D);
        }

        itemRenderState.render(matrixStack, this.vertexConsumers, 15728880, OverlayTexture.DEFAULT_UV);
        this.field_60990 = itemRenderState.getModelKey();
    }

    public void method_72114(OversizedItemGuiElementRenderState oversizedItemGuiElementRenderState, GuiRenderState guiRenderState) {
        super.method_72114(oversizedItemGuiElementRenderState, guiRenderState);
        this.field_60989 = true;
    }

    public boolean method_72113(OversizedItemGuiElementRenderState oversizedItemGuiElementRenderState) {
        ItemRenderState itemRenderState = oversizedItemGuiElementRenderState.guiItemRenderState().method_72121();
        return !itemRenderState.isAnimated() && itemRenderState.getModelKey().equals(this.field_60990);
    }

    @Override
    protected float getYOffset(int height, int windowScaleFactor) {
        return height / 2.0F;
    }

    @Override
    protected String getName() {
        return "oversized_item";
    }
}

