package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_4608;
import net.minecraft.block.BlockRenderLayer;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class TntMinecartEntityRenderer extends MinecartEntityRenderer<TntMinecartEntity> {
    public TntMinecartEntityRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    protected void method_4137(TntMinecartEntity tntMinecartEntity, float f, BlockState blockState, class_4587 lvt4, class_4597 lvt5, int i) {
        int j = tntMinecartEntity.getFuseTicks();
        if (j > -1 && j - f + 1.0F < 10.0F) {
            float g = 1.0F - (j - f + 1.0F) / 10.0F;
            g = MathHelper.clamp(g, 0.0F, 1.0F);
            g *= g;
            g *= g;
            float h = 1.0F + g * 0.3F;
            lvt4.method_22905(h, h, h);
        }

        if (j > -1 && j / 5 % 2 == 0) {
            method_23190(blockState, lvt4, lvt5, i);
        } else {
            MinecraftClient.getInstance().getBlockRenderManager().renderDynamic(blockState, lvt4, lvt5, i, 0, 10);
        }
    }

    public static void method_23190(BlockState blockState, class_4587 lvt1, class_4597 lvt2, int i) {
        class_4588 lvt4 = lvt2.getBuffer(BlockRenderLayer.method_23017(SpriteAtlasTexture.BLOCK_ATLAS_TEX));
        lvt4.method_22922(class_4608.method_23210(1.0F), 10);
        MinecraftClient.getInstance()
            .getBlockRenderManager()
            .renderDynamic(blockState, lvt1, blockRenderLayer -> blockRenderLayer == BlockRenderLayer.SOLID ? lvt4 : lvt2.getBuffer(blockRenderLayer), i, 0, 10);
        lvt4.method_22923();
    }
}

