package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BedBlockEntity;
import net.minecraft.client.render.model.block.entity.BedModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.item.DyeColor;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class BedRenderer extends BlockEntityRenderer<BedBlockEntity> {
    private static final Identifier[] BED_LOCATIONS;
    private BedModel model = new BedModel();
    private int version = this.model.getVersion();

    public void render(BedBlockEntity bedBlockEntity, double d, double e, double f, float g, int i, float h) {
        if (this.version != this.model.getVersion()) {
            this.model = new BedModel();
            this.version = this.model.getVersion();
        }

        boolean bl = bedBlockEntity.getWorld() != null;
        boolean bl2 = bl ? bedBlockEntity.isHead() : true;
        DyeColor dyeColor = bedBlockEntity != null ? bedBlockEntity.getColor() : DyeColor.RED;
        int j = bl ? bedBlockEntity.getBlockMetadata() & 3 : 0;
        if (i >= 0) {
            this.bindTexture(MINING_PROGRESS_LOCATIONS[i]);
            GlStateManager.matrixMode(5890);
            GlStateManager.pushMatrix();
            GlStateManager.scalef(4.0F, 4.0F, 1.0F);
            GlStateManager.translatef(0.0625F, 0.0625F, 0.0625F);
            GlStateManager.matrixMode(5888);
        } else {
            Identifier identifier = BED_LOCATIONS[dyeColor.getId()];
            if (identifier != null) {
                this.bindTexture(identifier);
            }
        }

        if (bl) {
            this.renderPart(bl2, d, e, f, j, h);
        } else {
            GlStateManager.pushMatrix();
            this.renderPart(true, d, e, f, j, h);
            this.renderPart(false, d, e, f - 1.0, j, h);
            GlStateManager.popMatrix();
        }

        if (i >= 0) {
            GlStateManager.matrixMode(5890);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5888);
        }
    }

    private void renderPart(boolean bl, double d, double e, double f, int i, float g) {
        this.model.setVisible(bl);
        GlStateManager.pushMatrix();
        float h = 0.0F;
        float j = 0.0F;
        float k = 0.0F;
        if (i == Direction.NORTH.getIdHorizontal()) {
            h = 0.0F;
        } else if (i == Direction.SOUTH.getIdHorizontal()) {
            h = 180.0F;
            j = 1.0F;
            k = 1.0F;
        } else if (i == Direction.WEST.getIdHorizontal()) {
            h = -90.0F;
            k = 1.0F;
        } else if (i == Direction.EAST.getIdHorizontal()) {
            h = 90.0F;
            j = 1.0F;
        }

        GlStateManager.translatef((float)d + j, (float)e + 0.5625F, (float)f + k);
        GlStateManager.rotatef(90.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotatef(h, 0.0F, 0.0F, 1.0F);
        GlStateManager.enableRescaleNormal();
        GlStateManager.pushMatrix();
        this.model.render();
        GlStateManager.popMatrix();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, g);
        GlStateManager.popMatrix();
    }

    static {
        DyeColor[] dyeColors = DyeColor.values();
        BED_LOCATIONS = new Identifier[dyeColors.length];

        for (DyeColor dyeColor : dyeColors) {
            BED_LOCATIONS[dyeColor.getId()] = new Identifier("textures/entity/bed/" + dyeColor.getKey() + ".png");
        }
    }
}

