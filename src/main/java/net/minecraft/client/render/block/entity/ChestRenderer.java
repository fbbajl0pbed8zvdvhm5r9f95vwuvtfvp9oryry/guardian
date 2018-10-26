package net.minecraft.client.render.block.entity;

import java.util.Calendar;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.Animated;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.TrappedChestBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.ChestType;
import net.minecraft.client.render.model.block.entity.ChestModel;
import net.minecraft.client.render.model.block.entity.LargeChestModel;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class ChestRenderer<T extends BlockEntity & Animated> extends BlockEntityRenderer<T> {
    private static final Identifier TRAPPED_DOUBLE_CHEST_LOCATION = new Identifier("textures/entity/chest/trapped_double.png");
    private static final Identifier CHRISTMAS_DOUBLE_CHEST_LOCATION = new Identifier("textures/entity/chest/christmas_double.png");
    private static final Identifier DOUBLE_CHEST_LOCATION = new Identifier("textures/entity/chest/normal_double.png");
    private static final Identifier TRAPPED_CHEST_LOCATION = new Identifier("textures/entity/chest/trapped.png");
    private static final Identifier CHRISTMAS_CHEST_LOCATION = new Identifier("textures/entity/chest/christmas.png");
    private static final Identifier CHEST_LOCATION = new Identifier("textures/entity/chest/normal.png");
    private static final Identifier ENDER_CHEST_LOCATION = new Identifier("textures/entity/chest/ender.png");
    private final ChestModel singleChestModel = new ChestModel();
    private final ChestModel doubleChestModel = new LargeChestModel();
    private boolean isChristmas;

    public ChestRenderer() {
        Calendar calendar = Calendar.getInstance();
        if (calendar.get(2) + 1 == 12 && calendar.get(5) >= 24 && calendar.get(5) <= 26) {
            this.isChristmas = true;
        }
    }

    @Override
    public void render(T blockEntity, double d, double e, double f, float g, int i) {
        GlStateManager.enableDepthTest();
        GlStateManager.depthFunc(515);
        GlStateManager.depthMask(true);
        BlockState blockState = blockEntity.hasWorld() ? blockEntity.getBlockState() : Blocks.CHEST.defaultState().set(ChestBlock.FACING, Direction.SOUTH);
        ChestType chestType = blockState.m_32529332(ChestBlock.TYPE) ? blockState.get(ChestBlock.TYPE) : ChestType.SINGLE;
        if (chestType != ChestType.LEFT) {
            boolean bl = chestType != ChestType.SINGLE;
            ChestModel chestModel = this.getModelAndBindTexture(blockEntity, i, bl);
            if (i >= 0) {
                GlStateManager.m_76931806(5890);
                GlStateManager.m_55305366();
                GlStateManager.m_77345436(bl ? 8.0F : 4.0F, 4.0F, 1.0F);
                GlStateManager.m_36201038(0.0625F, 0.0625F, 0.0625F);
                GlStateManager.m_76931806(5888);
            } else {
                GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            }

            GlStateManager.m_55305366();
            GlStateManager.enableRescaleNormal();
            GlStateManager.m_36201038((float)d, (float)e + 1.0F, (float)f + 1.0F);
            GlStateManager.m_77345436(1.0F, -1.0F, -1.0F);
            float h = blockState.get(ChestBlock.FACING).getRotation();
            if (Math.abs(h) > 1.0E-5) {
                GlStateManager.m_36201038(0.5F, 0.5F, 0.5F);
                GlStateManager.m_51248307(h, 0.0F, 1.0F, 0.0F);
                GlStateManager.m_36201038(-0.5F, -0.5F, -0.5F);
            }

            this.rotateLid(blockEntity, g, chestModel);
            chestModel.renderParts();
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

    private ChestModel getModelAndBindTexture(T blockEntity, int i, boolean bl) {
        Identifier identifier;
        if (i >= 0) {
            identifier = MINING_PROGRESS_LOCATIONS[i];
        } else if (this.isChristmas) {
            identifier = bl ? CHRISTMAS_DOUBLE_CHEST_LOCATION : CHRISTMAS_CHEST_LOCATION;
        } else if (blockEntity instanceof TrappedChestBlockEntity) {
            identifier = bl ? TRAPPED_DOUBLE_CHEST_LOCATION : TRAPPED_CHEST_LOCATION;
        } else if (blockEntity instanceof EnderChestBlockEntity) {
            identifier = ENDER_CHEST_LOCATION;
        } else {
            identifier = bl ? DOUBLE_CHEST_LOCATION : CHEST_LOCATION;
        }

        this.bindTexture(identifier);
        return bl ? this.doubleChestModel : this.singleChestModel;
    }

    private void rotateLid(T blockEntity, float f, ChestModel chestModel) {
        float g = blockEntity.getAnimationProgress(f);
        g = 1.0F - g;
        g = 1.0F - g * g * g;
        chestModel.getLid().rotationX = -(g * (float) (Math.PI / 2));
    }
}

