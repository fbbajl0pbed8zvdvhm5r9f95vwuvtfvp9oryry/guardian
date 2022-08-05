package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix4f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LightningBolt;

@Environment(EnvType.CLIENT)
public class LightningBoltRenderer extends EntityRenderer<LightningBolt> {
    public LightningBoltRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public void render(LightningBolt entity, float entityYaw, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, int packedLight) {
        float[] fs = new float[8];
        float[] gs = new float[8];
        float f = 0.0F;
        float g = 0.0F;
        RandomSource randomSource = RandomSource.create(entity.seed);

        for (int i = 7; i >= 0; i--) {
            fs[i] = f;
            gs[i] = g;
            f += randomSource.nextInt(11) - 5;
            g += randomSource.nextInt(11) - 5;
        }

        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.lightning());
        Matrix4f matrix4f = matrixStack.last().pose();

        for (int j = 0; j < 4; j++) {
            RandomSource randomSource2 = RandomSource.create(entity.seed);

            for (int k = 0; k < 3; k++) {
                int l = 7;
                int m = 0;
                if (k > 0) {
                    l = 7 - k;
                }

                if (k > 0) {
                    m = l - 2;
                }

                float h = fs[l] - f;
                float n = gs[l] - g;

                for (int o = l; o >= m; o--) {
                    float p = h;
                    float q = n;
                    if (k == 0) {
                        h += randomSource2.nextInt(11) - 5;
                        n += randomSource2.nextInt(11) - 5;
                    } else {
                        h += randomSource2.nextInt(31) - 15;
                        n += randomSource2.nextInt(31) - 15;
                    }

                    float r = 0.5F;
                    float s = 0.45F;
                    float t = 0.45F;
                    float u = 0.5F;
                    float v = 0.1F + j * 0.2F;
                    if (k == 0) {
                        v *= o * 0.1F + 1.0F;
                    }

                    float w = 0.1F + j * 0.2F;
                    if (k == 0) {
                        w *= (o - 1.0F) * 0.1F + 1.0F;
                    }

                    quad(matrix4f, vertexConsumer, h, n, o, p, q, 0.45F, 0.45F, 0.5F, v, w, false, false, true, false);
                    quad(matrix4f, vertexConsumer, h, n, o, p, q, 0.45F, 0.45F, 0.5F, v, w, true, false, true, true);
                    quad(matrix4f, vertexConsumer, h, n, o, p, q, 0.45F, 0.45F, 0.5F, v, w, true, true, false, true);
                    quad(matrix4f, vertexConsumer, h, n, o, p, q, 0.45F, 0.45F, 0.5F, v, w, false, true, false, false);
                }
            }
        }
    }

    private static void quad(
        Matrix4f matrix4f,
        VertexConsumer vertexConsumer,
        float f,
        float g,
        int i,
        float h,
        float j,
        float k,
        float l,
        float m,
        float n,
        float o,
        boolean bl,
        boolean bl2,
        boolean bl3,
        boolean bl4
    ) {
        vertexConsumer.vertex(matrix4f, f + (bl ? o : -o), i * 16, g + (bl2 ? o : -o)).color(k, l, m, 0.3F).endVertex();
        vertexConsumer.vertex(matrix4f, h + (bl ? n : -n), (i + 1) * 16, j + (bl2 ? n : -n)).color(k, l, m, 0.3F).endVertex();
        vertexConsumer.vertex(matrix4f, h + (bl3 ? n : -n), (i + 1) * 16, j + (bl4 ? n : -n)).color(k, l, m, 0.3F).endVertex();
        vertexConsumer.vertex(matrix4f, f + (bl3 ? o : -o), i * 16, g + (bl4 ? o : -o)).color(k, l, m, 0.3F).endVertex();
    }

    /**
     * Returns the location of an entity's texture.
     */
    public ResourceLocation getTextureLocation(LightningBolt entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}

