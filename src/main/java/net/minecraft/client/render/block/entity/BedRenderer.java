package net.minecraft.client.render.block.entity;

import java.util.Arrays;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BedBlock;
import net.minecraft.block.entity.BedBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.BedPart;
import net.minecraft.client.render.model.block.entity.BedModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.item.DyeColor;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class BedRenderer extends BlockEntityRenderer<BedBlockEntity> {
    private static final Identifier[] BED_LOCATIONS = Arrays.stream(DyeColor.values())
        .sorted(Comparator.comparingInt(DyeColor::getId))
        .map(dyeColor -> new Identifier("textures/entity/bed/" + dyeColor.getKey() + ".png"))
        .toArray(Identifier[]::new);
    private final BedModel model = new BedModel();

    public void render(BedBlockEntity bedBlockEntity, double d, double e, double f, float g, int i) {
        if (i >= 0) {
            this.bindTexture(MINING_PROGRESS_LOCATIONS[i]);
            GlStateManager.matrixMode(5890);
            GlStateManager.pushMatrix();
            GlStateManager.scalef(4.0F, 4.0F, 1.0F);
            GlStateManager.translatef(0.0625F, 0.0625F, 0.0625F);
            GlStateManager.matrixMode(5888);
        } else {
            Identifier identifier = BED_LOCATIONS[bedBlockEntity.getColor().getId()];
            if (identifier != null) {
                this.bindTexture(identifier);
            }
        }

        if (bedBlockEntity.hasWorld()) {
            BlockState blockState = bedBlockEntity.getBlockState();
            this.renderPart(blockState.get(BedBlock.PART) == BedPart.HEAD, d, e, f, blockState.get(BedBlock.FACING));
        } else {
            this.renderPart(true, d, e, f, Direction.SOUTH);
            this.renderPart(false, d, e, f - 1.0, Direction.SOUTH);
        }

        if (i >= 0) {
            GlStateManager.matrixMode(5890);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5888);
        }
    }

    private void renderPart(boolean bl, double d, double e, double f, Direction direction) {
        this.model.setVisible(bl);
        GlStateManager.pushMatrix();
        GlStateManager.translatef((float)d, (float)e + 0.5625F, (float)f);
        GlStateManager.rotatef(90.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.translatef(0.5F, 0.5F, 0.5F);
        GlStateManager.rotatef(180.0F + direction.getRotation(), 0.0F, 0.0F, 1.0F);
        GlStateManager.translatef(-0.5F, -0.5F, -0.5F);
        GlStateManager.enableRescaleNormal();
        this.model.render();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
    }
}

