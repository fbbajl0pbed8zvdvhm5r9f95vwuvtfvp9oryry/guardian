package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.fishing.FishingHook;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class FishingHookRenderer extends EntityRenderer<FishingHook> {
    private static final ResourceLocation TEXTURE_LOCATION = new ResourceLocation("textures/entity/fishing_hook.png");

    public FishingHookRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    public void render(FishingHook fishingHook, double d, double e, double f, float g, float h) {
        Player player = fishingHook.getOwner();
        if (player != null && !this.solidRender) {
            GlStateManager.pushMatrix();
            GlStateManager.translatef((float)d, (float)e, (float)f);
            GlStateManager.enableRescaleNormal();
            GlStateManager.scalef(0.5F, 0.5F, 0.5F);
            this.bindTexture(fishingHook);
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferBuilder = tesselator.getBuilder();
            float i = 1.0F;
            float j = 0.5F;
            float k = 0.5F;
            GlStateManager.rotatef(180.0F - this.entityRenderDispatcher.playerRotY, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotatef(
                (this.entityRenderDispatcher.options.thirdPersonView == 2 ? -1 : 1) * -this.entityRenderDispatcher.playerRotX, 1.0F, 0.0F, 0.0F
            );
            if (this.solidRender) {
                GlStateManager.enableColorMaterial();
                GlStateManager.setupSolidRenderingTextureCombine(this.getTeamColor(fishingHook));
            }

            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_NORMAL);
            bufferBuilder.vertex(-0.5, -0.5, 0.0).uv(0.0, 1.0).normal(0.0F, 1.0F, 0.0F).endVertex();
            bufferBuilder.vertex(0.5, -0.5, 0.0).uv(1.0, 1.0).normal(0.0F, 1.0F, 0.0F).endVertex();
            bufferBuilder.vertex(0.5, 0.5, 0.0).uv(1.0, 0.0).normal(0.0F, 1.0F, 0.0F).endVertex();
            bufferBuilder.vertex(-0.5, 0.5, 0.0).uv(0.0, 0.0).normal(0.0F, 1.0F, 0.0F).endVertex();
            tesselator.end();
            if (this.solidRender) {
                GlStateManager.tearDownSolidRenderingTextureCombine();
                GlStateManager.disableColorMaterial();
            }

            GlStateManager.disableRescaleNormal();
            GlStateManager.popMatrix();
            int l = player.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
            ItemStack itemStack = player.getMainHandItem();
            if (itemStack.getItem() != Items.FISHING_ROD) {
                l = -l;
            }

            float m = player.getAttackAnim(h);
            float n = Mth.sin(Mth.sqrt(m) * (float) Math.PI);
            float o = Mth.lerp(h, player.yBodyRotO, player.yBodyRot) * (float) (Math.PI / 180.0);
            double p = Mth.sin(o);
            double q = Mth.cos(o);
            double r = l * 0.35;
            double s = 0.8;
            double y;
            double z;
            double ab;
            double bb;
            if ((this.entityRenderDispatcher.options == null || this.entityRenderDispatcher.options.thirdPersonView <= 0)
                && player == Minecraft.getInstance().player) {
                double x = this.entityRenderDispatcher.options.fov;
                x /= 100.0;
                Vec3 vec3 = new Vec3(l * -0.36 * x, -0.045 * x, 0.4);
                vec3 = vec3.xRot(-Mth.lerp(h, player.xRotO, player.xRot) * (float) (Math.PI / 180.0));
                vec3 = vec3.yRot(-Mth.lerp(h, player.yRotO, player.yRot) * (float) (Math.PI / 180.0));
                vec3 = vec3.yRot(n * 0.5F);
                vec3 = vec3.xRot(-n * 0.7F);
                y = Mth.lerp(h, player.xo, player.x) + vec3.x;
                z = Mth.lerp(h, player.yo, player.y) + vec3.y;
                ab = Mth.lerp(h, player.zo, player.z) + vec3.z;
                bb = player.getEyeHeight();
            } else {
                y = Mth.lerp(h, player.xo, player.x) - q * r - p * 0.8;
                z = player.yo + player.getEyeHeight() + (player.y - player.yo) * h - 0.45;
                ab = Mth.lerp(h, player.zo, player.z) - p * r + q * 0.8;
                bb = player.isVisuallySneaking() ? -0.1875 : 0.0;
            }

            double cb = Mth.lerp(h, fishingHook.xo, fishingHook.x);
            double db = Mth.lerp(h, fishingHook.yo, fishingHook.y) + 0.25;
            double eb = Mth.lerp(h, fishingHook.zo, fishingHook.z);
            double fb = (float)(y - cb);
            double gb = (float)(z - db) + bb;
            double hb = (float)(ab - eb);
            GlStateManager.disableTexture();
            GlStateManager.disableLighting();
            bufferBuilder.begin(3, DefaultVertexFormat.POSITION_COLOR);
            int ib = 16;

            for (int jb = 0; jb <= 16; jb++) {
                float kb = jb / 16.0F;
                bufferBuilder.vertex(d + fb * kb, e + gb * (kb * kb + kb) * 0.5 + 0.25, f + hb * kb).color(0, 0, 0, 255).endVertex();
            }

            tesselator.end();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture();
            super.render(fishingHook, d, e, f, g, h);
        }
    }

    protected ResourceLocation getTextureLocation(FishingHook fishingHook) {
        return TEXTURE_LOCATION;
    }
}

