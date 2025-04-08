package net.minecraft.client.gui.render.state;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiLayer;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.texture.TextureSetup;

@Environment(EnvType.CLIENT)
public interface SimpleGuiElementRenderState {
    void setupVertices(VertexConsumer vertices);

    RenderPipeline pipeline();

    TextureSetup textureSetup();

    @Nullable
    ScreenRect scissorArea();

    GuiLayer layer();

    float z();
}

