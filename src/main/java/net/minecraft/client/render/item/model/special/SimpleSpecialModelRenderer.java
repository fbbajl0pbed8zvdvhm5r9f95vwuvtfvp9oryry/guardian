package net.minecraft.client.render.item.model.special;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.command.EntityRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public interface SimpleSpecialModelRenderer extends SpecialModelRenderer<Void> {
    @Nullable
    default Void getData(ItemStack itemStack) {
        return null;
    }

    default void render(
        @Nullable Void void_,
        ItemDisplayContext itemDisplayContext,
        MatrixStack matrixStack,
        EntityRenderCommandQueue entityRenderCommandQueue,
        int i,
        int j,
        boolean bl
    ) {
        this.render(itemDisplayContext, matrixStack, entityRenderCommandQueue, i, j, bl);
    }

    void render(
        ItemDisplayContext displayContext, MatrixStack matrices, EntityRenderCommandQueue entityRenderCommandQueue, int light, int overlay, boolean glint
    );
}

