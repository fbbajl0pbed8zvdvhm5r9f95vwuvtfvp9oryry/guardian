package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import it.unimi.dsi.fastutil.HashCommon;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ShelfBlock;
import net.minecraft.world.level.block.entity.ShelfBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class ShelfRenderer implements BlockEntityRenderer<ShelfBlockEntity> {
    private static final float ITEM_SIZE = 0.25F;
    private static final float ALIGN_ITEMS_TO_BOTTOM = -0.125F;
    private final ItemRenderer itemRenderer;

    public ShelfRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.itemRenderer();
    }

    public void submit(
        ShelfBlockEntity shelfBlockEntity,
        float f,
        PoseStack poseStack,
        int i,
        int j,
        Vec3 vec3,
        @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlay,
        SubmitNodeCollector submitNodeCollector
    ) {
        Direction direction = shelfBlockEntity.getBlockState().getValue(ShelfBlock.FACING);
        NonNullList<ItemStack> nonNullList = shelfBlockEntity.getItems();
        int k = HashCommon.long2int(shelfBlockEntity.getBlockPos().asLong());
        float g = direction.getAxis().isHorizontal() ? -direction.toYRot() : 180.0F;

        for (int l = 0; l < nonNullList.size(); l++) {
            ItemStack itemStack = nonNullList.get(l);
            if (!itemStack.isEmpty()) {
                this.submitItem(shelfBlockEntity, poseStack, submitNodeCollector, i, j, l, g, itemStack, k);
            }
        }
    }

    private void submitItem(
        ShelfBlockEntity shelfBlockEntity,
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        int i,
        int j,
        int k,
        float f,
        ItemStack itemStack,
        int l
    ) {
        float g = (k - 1) * 0.3125F;
        boolean bl = shelfBlockEntity.getAlignItemsToBottom();
        Vec3 vec3 = new Vec3(g, bl ? -0.125 : 0.0, -0.25);
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(f));
        poseStack.translate(vec3);
        poseStack.scale(0.25F, 0.25F, 0.25F);
        if (!bl) {
            AABB aABB = this.itemRenderer.getBoundingBox(itemStack, ItemDisplayContext.ON_SHELF, shelfBlockEntity.getLevel(), shelfBlockEntity, l + k);
            poseStack.translate(0.0, -(aABB.maxY - aABB.minY) / 2.0, 0.0);
        }

        this.itemRenderer
            .renderUpwardsFrom(
                ItemOwner.offsetFromOwner(shelfBlockEntity, vec3.yRot(f * (float) (Math.PI / 180.0))),
                itemStack,
                ItemDisplayContext.ON_SHELF,
                poseStack,
                submitNodeCollector,
                shelfBlockEntity.getLevel(),
                i,
                j,
                l + k
            );
        poseStack.popPose();
    }
}

