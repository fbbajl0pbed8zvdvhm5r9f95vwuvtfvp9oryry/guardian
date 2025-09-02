package net.minecraft.client.render.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11975;
import net.minecraft.block.entity.VaultBlockEntity;
import net.minecraft.block.vault.VaultClientData;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.state.ItemStackEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

@Environment(EnvType.CLIENT)
public class VaultBlockEntityRenderer implements BlockEntityRenderer<VaultBlockEntity, class_11975> {
    private final ItemModelManager itemModelManager;
    private final Random random = Random.create();

    public VaultBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
        this.itemModelManager = context.itemModelManager();
    }

    public class_11975 method_74335() {
        return new class_11975();
    }

    public void method_74331(
        VaultBlockEntity vaultBlockEntity,
        class_11975 lvt2,
        float f,
        Vec3d vec3d,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        BlockEntityRenderer.super.method_74331(vaultBlockEntity, lvt2, f, vec3d, crumblingOverlayCommand);
        ItemStack itemStack = vaultBlockEntity.getSharedData().getDisplayItem();
        if (VaultBlockEntity.Client.hasDisplayItem(vaultBlockEntity.getSharedData()) && !itemStack.isEmpty() && vaultBlockEntity.getWorld() != null) {
            lvt2.field_62755 = new ItemStackEntityRenderState();
            this.itemModelManager.clearAndUpdate(lvt2.field_62755.itemRenderState, itemStack, ItemDisplayContext.GROUND, vaultBlockEntity.getWorld(), null, 0);
            lvt2.field_62755.renderedAmount = ItemStackEntityRenderState.getRenderedAmount(itemStack.getCount());
            lvt2.field_62755.seed = ItemStackEntityRenderState.getSeed(itemStack);
            VaultClientData vaultClientData = vaultBlockEntity.getClientData();
            lvt2.field_62756 = MathHelper.lerpAngleDegrees(f, vaultClientData.getLastDisplayRotation(), vaultClientData.getDisplayRotation());
        }
    }

    public void render(class_11975 lvt1, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue) {
        if (lvt1.field_62755 != null) {
            matrixStack.push();
            matrixStack.translate(0.5F, 0.4F, 0.5F);
            matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(lvt1.field_62756));
            ItemEntityRenderer.renderStack(matrixStack, orderedRenderCommandQueue, lvt1.field_62676, lvt1.field_62755, this.random);
            matrixStack.pop();
        }
    }
}

