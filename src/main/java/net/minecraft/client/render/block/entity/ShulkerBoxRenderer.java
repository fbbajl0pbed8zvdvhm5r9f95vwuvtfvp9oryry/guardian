package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.entity.ShulkerRenderer;
import net.minecraft.client.render.model.entity.ShulkerModel;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.item.DyeColor;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class ShulkerBoxRenderer extends BlockEntityRenderer<ShulkerBoxBlockEntity> {
    private final ShulkerModel model;

    public ShulkerBoxRenderer(ShulkerModel shulkerModel) {
        this.model = shulkerModel;
    }

    public void render(ShulkerBoxBlockEntity shulkerBoxBlockEntity, double d, double e, double f, float g, int i) {
        Direction direction = Direction.UP;
        if (shulkerBoxBlockEntity.hasWorld()) {
            BlockState blockState = this.getWorld().getBlockState(shulkerBoxBlockEntity.getPos());
            if (blockState.getBlock() instanceof ShulkerBoxBlock) {
                direction = blockState.get(ShulkerBoxBlock.FACING);
            }
        }

        GlStateManager.enableDepthTest();
        GlStateManager.depthFunc(515);
        GlStateManager.depthMask(true);
        GlStateManager.disableCull();
        if (i >= 0) {
            this.bindTexture(MINING_PROGRESS_LOCATIONS[i]);
            GlStateManager.m_76931806(5890);
            GlStateManager.m_55305366();
            GlStateManager.m_77345436(4.0F, 4.0F, 1.0F);
            GlStateManager.m_36201038(0.0625F, 0.0625F, 0.0625F);
            GlStateManager.m_76931806(5888);
        } else {
            DyeColor dyeColor = shulkerBoxBlockEntity.getColor();
            if (dyeColor == null) {
                this.bindTexture(ShulkerRenderer.DEFAULT_LOCATION);
            } else {
                this.bindTexture(ShulkerRenderer.SHULKER_LOCATIONS[dyeColor.getId()]);
            }
        }

        GlStateManager.m_55305366();
        GlStateManager.enableRescaleNormal();
        if (i < 0) {
            GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
        }

        GlStateManager.m_36201038((float)d + 0.5F, (float)e + 1.5F, (float)f + 0.5F);
        GlStateManager.m_77345436(1.0F, -1.0F, -1.0F);
        GlStateManager.m_36201038(0.0F, 1.0F, 0.0F);
        float h = 0.9995F;
        GlStateManager.m_77345436(0.9995F, 0.9995F, 0.9995F);
        GlStateManager.m_36201038(0.0F, -1.0F, 0.0F);
        switch (direction) {
            case DOWN:
                GlStateManager.m_36201038(0.0F, 2.0F, 0.0F);
                GlStateManager.m_51248307(180.0F, 1.0F, 0.0F, 0.0F);
            case UP:
            default:
                break;
            case NORTH:
                GlStateManager.m_36201038(0.0F, 1.0F, 1.0F);
                GlStateManager.m_51248307(90.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.m_51248307(180.0F, 0.0F, 0.0F, 1.0F);
                break;
            case SOUTH:
                GlStateManager.m_36201038(0.0F, 1.0F, -1.0F);
                GlStateManager.m_51248307(90.0F, 1.0F, 0.0F, 0.0F);
                break;
            case WEST:
                GlStateManager.m_36201038(-1.0F, 1.0F, 0.0F);
                GlStateManager.m_51248307(90.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.m_51248307(-90.0F, 0.0F, 0.0F, 1.0F);
                break;
            case EAST:
                GlStateManager.m_36201038(1.0F, 1.0F, 0.0F);
                GlStateManager.m_51248307(90.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.m_51248307(90.0F, 0.0F, 0.0F, 1.0F);
        }

        this.model.getBase().render(0.0625F);
        GlStateManager.m_36201038(0.0F, -shulkerBoxBlockEntity.getProgress(g) * 0.5F, 0.0F);
        GlStateManager.m_51248307(270.0F * shulkerBoxBlockEntity.getProgress(g), 0.0F, 1.0F, 0.0F);
        this.model.getLid().render(0.0625F);
        GlStateManager.enableCull();
        GlStateManager.disableRescaleNormal();
        GlStateManager.m_23590488();
        GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
        if (i >= 0) {
            GlStateManager.m_76931806(5890);
            GlStateManager.m_23590488();
            GlStateManager.m_76931806(5888);
        }
    }
}

