package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.block.BlockRenderLayer;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.client.render.entity.model.ShulkerEntityModel;
import net.minecraft.client.render.model.ModelLoader;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.Vector3f;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class ShulkerBoxBlockEntityRenderer extends BlockEntityRenderer<ShulkerBoxBlockEntity> {
    private final ShulkerEntityModel<?> model;

    public ShulkerBoxBlockEntityRenderer(ShulkerEntityModel<?> shulkerEntityModel, BlockEntityRenderDispatcher blockEntityRenderDispatcher) {
        super(blockEntityRenderDispatcher);
        this.model = shulkerEntityModel;
    }

    public void method_3574(ShulkerBoxBlockEntity shulkerBoxBlockEntity, double d, double e, double f, float g, class_4587 lvt9, class_4597 lvt10, int i) {
        Direction direction = Direction.UP;
        if (shulkerBoxBlockEntity.hasWorld()) {
            BlockState blockState = shulkerBoxBlockEntity.getWorld().getBlockState(shulkerBoxBlockEntity.getPos());
            if (blockState.getBlock() instanceof ShulkerBoxBlock) {
                direction = blockState.get(ShulkerBoxBlock.FACING);
            }
        }

        DyeColor dyeColor = shulkerBoxBlockEntity.getColor();
        Identifier identifier;
        if (dyeColor == null) {
            identifier = ModelLoader.field_20845;
        } else {
            identifier = ModelLoader.field_20846.get(dyeColor.getId());
        }

        Sprite sprite = this.method_23082(identifier);
        lvt9.method_22903();
        lvt9.method_22904(0.5, 1.5, 0.5);
        lvt9.method_22905(1.0F, -1.0F, -1.0F);
        lvt9.method_22904(0.0, 1.0, 0.0);
        float h = 0.9995F;
        lvt9.method_22905(0.9995F, 0.9995F, 0.9995F);
        lvt9.method_22907(direction.method_23224());
        lvt9.method_22904(0.0, -1.0, 0.0);
        class_4588 lvt17 = lvt10.getBuffer(BlockRenderLayer.CUTOUT_MIPPED);
        this.model.method_2831().method_22698(lvt9, lvt17, 0.0625F, i, sprite);
        lvt9.method_22904(0.0, -shulkerBoxBlockEntity.getAnimationProgress(g) * 0.5F, 0.0);
        lvt9.method_22907(Vector3f.field_20705.method_23214(270.0F * shulkerBoxBlockEntity.getAnimationProgress(g), true));
        this.model.method_2829().method_22698(lvt9, lvt17, 0.0625F, i, sprite);
        lvt9.method_22909();
    }
}

