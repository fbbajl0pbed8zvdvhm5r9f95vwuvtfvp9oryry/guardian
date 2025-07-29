package net.minecraft.client.renderer.feature;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeStorage;

@Environment(EnvType.CLIENT)
public class TextFeatureRenderer {
    public void render(SubmitNodeStorage submitNodeStorage, MultiBufferSource.BufferSource bufferSource) {
        Font font = Minecraft.getInstance().font;

        for (SubmitNodeStorage.TextSubmit textSubmit : submitNodeStorage.getTextSubmits()) {
            font.drawInBatch(
                textSubmit.string(),
                textSubmit.x(),
                textSubmit.y(),
                textSubmit.color(),
                textSubmit.dropShadow(),
                textSubmit.pose(),
                bufferSource,
                textSubmit.displayMode(),
                textSubmit.backgroundColor(),
                textSubmit.lightCoords()
            );
        }
    }
}

