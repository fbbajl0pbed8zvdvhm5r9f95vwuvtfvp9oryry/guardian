package net.minecraft.client.renderer.feature;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeStorage;

@Environment(EnvType.CLIENT)
public class ItemFeatureRenderer {
    private final PoseStack poseStack = new PoseStack();

    public void render(SubmitNodeStorage submitNodeStorage, MultiBufferSource.BufferSource bufferSource) {
        for (SubmitNodeStorage.ItemSubmit itemSubmit : submitNodeStorage.getItemSubmits()) {
            this.poseStack.pushPose();
            this.poseStack.last().set(itemSubmit.pose());
            itemSubmit.state().render(this.poseStack, bufferSource, itemSubmit.lightCoords(), itemSubmit.overlayCoords());
            this.poseStack.popPose();
        }
    }
}

