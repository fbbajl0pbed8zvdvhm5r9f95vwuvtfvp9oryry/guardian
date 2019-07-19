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
            GlStateManager.rotatef((float)(this.entityRenderDispatcher.options.thirdPersonView == 2 ? -1 : 1) * -this.entityRenderDispatcher.playerRotX, 1.0F, 0.0F, 0.0F);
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
            float n = Mth.sin(Mth.sqrt(m) * 3.1415927F);
            float o = Mth.lerp(h, player.yBodyRotO, player.yBodyRot) * 0.017453292F;
            double p = (double)Mth.sin(o);
            double q = (double)Mth.cos(o);
            double r = (double)l * 0.35;
            double s = 0.8;
            double y;
            double z;
            double ab;
            double bb;
            double cb;
            if ((this.entityRenderDispatcher.options == null || this.entityRenderDispatcher.options.thirdPersonView <= 0) && player == Minecraft.getInstance().player) {
                cb = this.entityRenderDispatcher.options.fov;
                cb /= 100.0;
                Vec3 vec3 = new Vec3((double)l * -0.36 * cb, -0.045 * cb, 0.4);
                vec3 = vec3.xRot(-Mth.lerp(h, player.xRotO, player.xRot) * 0.017453292F);
                vec3 = vec3.yRot(-Mth.lerp(h, player.yRotO, player.yRot) * 0.017453292F);
                vec3 = vec3.yRot(n * 0.5F);
                vec3 = vec3.xRot(-n * 0.7F);
                y = Mth.lerp((double)h, player.xo, player.x) + vec3.x;
                z = Mth.lerp((double)h, player.yo, player.y) + vec3.y;
                ab = Mth.lerp((double)h, player.zo, player.z) + vec3.z;
                bb = (double)player.getEyeHeight();
            } else {
                y = Mth.lerp((double)h, player.xo, player.x) - q * r - p * 0.8;
                z = player.yo + (double)player.getEyeHeight() + (player.y - player.yo) * (double)h - 0.45;
                ab = Mth.lerp((double)h, player.zo, player.z) - p * r + q * 0.8;
                bb = player.isVisuallySneaking() ? -0.1875 : 0.0;
            }

            cb = Mth.lerp((double)h, fishingHook.xo, fishingHook.x);
            double db = Mth.lerp((double)h, fishingHook.yo, fishingHook.y) + 0.25;
            double eb = Mth.lerp((double)h, fishingHook.zo, fishingHook.z);
            double fb = (double)((float)(y - cb));
            double gb = (double)((float)(z - db)) + bb;
            double hb = (double)((float)(ab - eb));
            GlStateManager.disableTexture();
            GlStateManager.disableLighting();
            bufferBuilder.begin(3, DefaultVertexFormat.POSITION_COLOR);
            int ib = true;

            for(int jb = 0; jb <= 16; ++jb) {
                float kb = (float)jb / 16.0F;
                bufferBuilder.vertex(d + fb * (double)kb, e + gb * (double)(kb * kb + kb) * 0.5 + 0.25, f + hb * (double)kb).color(0, 0, 0, 255).endVertex();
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

