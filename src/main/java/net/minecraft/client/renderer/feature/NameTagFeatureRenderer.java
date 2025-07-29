package net.minecraft.client.renderer.feature;

import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeStorage;

@Environment(EnvType.CLIENT)
public class NameTagFeatureRenderer {
    public void render(SubmitNodeStorage submitNodeStorage, MultiBufferSource.BufferSource bufferSource, Font font) {
        submitNodeStorage.getNameTagSubmitsSeethrough().sort(Comparator.comparing(SubmitNodeStorage.NameTagSubmit::distanceToCameraSq).reversed());

        for (SubmitNodeStorage.NameTagSubmit nameTagSubmit : submitNodeStorage.getNameTagSubmitsSeethrough()) {
            font.drawInBatch(
                nameTagSubmit.text(),
                nameTagSubmit.x(),
                nameTagSubmit.y(),
                nameTagSubmit.color(),
                false,
                nameTagSubmit.pose(),
                bufferSource,
                Font.DisplayMode.SEE_THROUGH,
                nameTagSubmit.backgroundColor(),
                nameTagSubmit.lightCoords()
            );
        }

        for (SubmitNodeStorage.NameTagSubmit nameTagSubmit2 : submitNodeStorage.getNameTagSubmitsNormal()) {
            font.drawInBatch(
                nameTagSubmit2.text(),
                nameTagSubmit2.x(),
                nameTagSubmit2.y(),
                nameTagSubmit2.color(),
                false,
                nameTagSubmit2.pose(),
                bufferSource,
                Font.DisplayMode.NORMAL,
                nameTagSubmit2.backgroundColor(),
                nameTagSubmit2.lightCoords()
            );
        }
    }
}

