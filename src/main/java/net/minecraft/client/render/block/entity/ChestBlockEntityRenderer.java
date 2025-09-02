package net.minecraft.client.render.block.entity;

import java.util.Calendar;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11959;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.CopperChestBlock;
import net.minecraft.block.DoubleBlockProperties;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.LidOpenable;
import net.minecraft.block.entity.TrappedChestBlockEntity;
import net.minecraft.block.enums.ChestType;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.TexturedRenderLayers;
import net.minecraft.client.render.block.entity.model.ChestBlockModel;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteHolder;
import net.minecraft.client.util.SpriteIdentifier;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class ChestBlockEntityRenderer<T extends BlockEntity & LidOpenable> implements BlockEntityRenderer<T, class_11959> {
    private final SpriteHolder field_61784;
    private final ChestBlockModel singleChest;
    private final ChestBlockModel doubleChestLeft;
    private final ChestBlockModel doubleChestRight;
    private final boolean christmas;

    public ChestBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
        this.field_61784 = context.materials();
        this.christmas = isAroundChristmas();
        this.singleChest = new ChestBlockModel(context.getLayerModelPart(EntityModelLayers.CHEST));
        this.doubleChestLeft = new ChestBlockModel(context.getLayerModelPart(EntityModelLayers.DOUBLE_CHEST_LEFT));
        this.doubleChestRight = new ChestBlockModel(context.getLayerModelPart(EntityModelLayers.DOUBLE_CHEST_RIGHT));
    }

    public static boolean isAroundChristmas() {
        Calendar calendar = Calendar.getInstance();
        return calendar.get(2) + 1 == 12 && calendar.get(5) >= 24 && calendar.get(5) <= 26;
    }

    public class_11959 method_74335() {
        return new class_11959();
    }

    public void method_74331(
        T blockEntity, class_11959 lvt2, float f, Vec3d vec3d, @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        BlockEntityRenderer.super.method_74331(blockEntity, lvt2, f, vec3d, crumblingOverlayCommand);
        boolean bl = blockEntity.getWorld() != null;
        BlockState blockState = bl ? blockEntity.getCachedState() : Blocks.CHEST.getDefaultState().with(ChestBlock.FACING, Direction.SOUTH);
        lvt2.field_62693 = blockState.contains(ChestBlock.CHEST_TYPE) ? blockState.get(ChestBlock.CHEST_TYPE) : ChestType.SINGLE;
        lvt2.field_62695 = blockState.get(ChestBlock.FACING).getPositiveHorizontalDegrees();
        lvt2.field_62696 = this.method_74366(blockEntity, this.christmas);
        DoubleBlockProperties.PropertySource<? extends ChestBlockEntity> propertySource;
        if (bl && blockState.getBlock() instanceof ChestBlock chestBlock) {
            propertySource = chestBlock.getBlockEntitySource(blockState, blockEntity.getWorld(), blockEntity.getPos(), true);
        } else {
            propertySource = DoubleBlockProperties.PropertyRetriever::getFallback;
        }

        lvt2.field_62694 = propertySource.apply(ChestBlock.getAnimationProgressRetriever(blockEntity)).get(f);
        if (blockState.get(ChestBlock.CHEST_TYPE) == ChestType.SINGLE) {
            lvt2.field_62676 = propertySource.apply(new LightmapCoordinatesRetriever<>()).applyAsInt(lvt2.field_62676);
        }
    }

    public void render(class_11959 lvt1, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue) {
        matrixStack.push();
        matrixStack.translate(0.5F, 0.5F, 0.5F);
        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-lvt1.field_62695));
        matrixStack.translate(-0.5F, -0.5F, -0.5F);
        float f = lvt1.field_62694;
        f = 1.0F - f;
        f = 1.0F - f * f * f;
        SpriteIdentifier spriteIdentifier = TexturedRenderLayers.getChestTextureId(lvt1.field_62696, lvt1.field_62693);
        RenderLayer renderLayer = spriteIdentifier.getRenderLayer(RenderLayer::getEntityCutout);
        Sprite sprite = this.field_61784.getSprite(spriteIdentifier);
        if (lvt1.field_62693 != ChestType.SINGLE) {
            if (lvt1.field_62693 == ChestType.LEFT) {
                orderedRenderCommandQueue.submitModel(
                    this.doubleChestLeft, f, matrixStack, renderLayer, lvt1.field_62676, OverlayTexture.DEFAULT_UV, -1, sprite, 0, lvt1.field_62677
                );
            } else {
                orderedRenderCommandQueue.submitModel(
                    this.doubleChestRight, f, matrixStack, renderLayer, lvt1.field_62676, OverlayTexture.DEFAULT_UV, -1, sprite, 0, lvt1.field_62677
                );
            }
        } else {
            orderedRenderCommandQueue.submitModel(
                this.singleChest, f, matrixStack, renderLayer, lvt1.field_62676, OverlayTexture.DEFAULT_UV, -1, sprite, 0, lvt1.field_62677
            );
        }

        matrixStack.pop();
    }

    private class_11959.class_11960 method_74366(BlockEntity blockEntity, boolean bl) {
        if (blockEntity instanceof EnderChestBlockEntity) {
            return class_11959.class_11960.ENDER_CHEST;
        }

        if (bl) {
            return class_11959.class_11960.CHRISTMAS;
        }

        if (blockEntity instanceof TrappedChestBlockEntity) {
            return class_11959.class_11960.TRAPPED;
        }

        if (blockEntity.getCachedState().getBlock() instanceof CopperChestBlock copperChestBlock) {
            return switch (copperChestBlock.getOxidationLevel()) {
                case UNAFFECTED -> class_11959.class_11960.COPPER_UNAFFECTED;
                case EXPOSED -> class_11959.class_11960.COPPER_EXPOSED;
                case WEATHERED -> class_11959.class_11960.COPPER_WEATHERED;
                case OXIDIZED -> class_11959.class_11960.COPPER_OXIDIZED;
            };
        } else {
            return class_11959.class_11960.REGULAR;
        }
    }
}

