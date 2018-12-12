package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BellBlockEntity;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_8955144 extends BlockEntityRenderer<BellBlockEntity> {
    private static final Identifier f_3221742 = new Identifier("textures/entity/bell/bell_body.png");
    private final C_6150691 f_7186281 = new C_6150691();

    public void render(BellBlockEntity bellBlockEntity, double d, double e, double f, float g, int i) {
        GlStateManager.pushMatrix();
        GlStateManager.enableRescaleNormal();
        this.bindTexture(f_3221742);
        GlStateManager.translatef((float)d, (float)e, (float)f);
        float h = bellBlockEntity.ringingTime + g;
        float j = 0.0F;
        float k = 0.0F;
        if (bellBlockEntity.ringing) {
            float l = MathHelper.sin(h / (float) Math.PI) / (4.0F + h / 3.0F);
            if (bellBlockEntity.ringingDirection == Direction.NORTH) {
                j = -l;
            } else if (bellBlockEntity.ringingDirection == Direction.SOUTH) {
                j = l;
            } else if (bellBlockEntity.ringingDirection == Direction.EAST) {
                k = -l;
            } else if (bellBlockEntity.ringingDirection == Direction.WEST) {
                k = l;
            }
        }

        this.f_7186281.m_6285355(j, k, 0.0625F);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
    }
}

