package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_4608;
import net.minecraft.block.BlockRenderLayer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.Matrix4f;
import net.minecraft.client.util.math.Vector3f;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class FishingBobberEntityRenderer extends EntityRenderer<FishingBobberEntity> {
    private static final Identifier SKIN = new Identifier("textures/entity/fishing_hook.png");

    public FishingBobberEntityRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    public void method_3974(FishingBobberEntity fishingBobberEntity, double d, double e, double f, float g, float h, class_4587 lvt10, class_4597 lvt11) {
        PlayerEntity playerEntity = fishingBobberEntity.getOwner();
        if (playerEntity != null) {
            lvt10.method_22903();
            lvt10.method_22903();
            lvt10.method_22905(0.5F, 0.5F, 0.5F);
            float i = 1.0F;
            float j = 0.5F;
            float k = 0.5F;
            lvt10.method_22907(Vector3f.field_20705.method_23214(180.0F - this.renderManager.cameraYaw, true));
            lvt10.method_22907(
                Vector3f.field_20703.method_23214((this.renderManager.gameOptions.perspective == 2 ? -1 : 1) * -this.renderManager.cameraPitch, true)
            );
            Matrix4f matrix4f = lvt10.method_22910();
            class_4588 lvt17 = lvt11.getBuffer(BlockRenderLayer.method_23017(SKIN));
            class_4608.method_23211(lvt17);
            int l = fishingBobberEntity.getLightmapCoordinates();
            lvt17.method_22918(matrix4f, -0.5F, -0.5F, 0.0F)
                .color(255, 255, 255, 255)
                .texture(0.0F, 1.0F)
                .method_22916(l)
                .method_22914(0.0F, 1.0F, 0.0F)
                .next();
            lvt17.method_22918(matrix4f, 0.5F, -0.5F, 0.0F).color(255, 255, 255, 255).texture(1.0F, 1.0F).method_22916(l).method_22914(0.0F, 1.0F, 0.0F).next();
            lvt17.method_22918(matrix4f, 0.5F, 0.5F, 0.0F).color(255, 255, 255, 255).texture(1.0F, 0.0F).method_22916(l).method_22914(0.0F, 1.0F, 0.0F).next();
            lvt17.method_22918(matrix4f, -0.5F, 0.5F, 0.0F).color(255, 255, 255, 255).texture(0.0F, 0.0F).method_22916(l).method_22914(0.0F, 1.0F, 0.0F).next();
            lvt10.method_22909();
            lvt17.method_22923();
            int m = playerEntity.getMainArm() == Arm.RIGHT ? 1 : -1;
            ItemStack itemStack = playerEntity.getMainHandStack();
            if (itemStack.getItem() != Items.FISHING_ROD) {
                m = -m;
            }

            float n = playerEntity.getHandSwingProgress(h);
            float o = MathHelper.sin(MathHelper.sqrt(n) * (float) Math.PI);
            float p = MathHelper.lerp(h, playerEntity.prevBodyYaw, playerEntity.bodyYaw) * (float) (Math.PI / 180.0);
            double q = MathHelper.sin(p);
            double r = MathHelper.cos(p);
            double s = m * 0.35;
            double t = 0.8;
            double z;
            double ab;
            double bb;
            float cb;
            if ((this.renderManager.gameOptions == null || this.renderManager.gameOptions.perspective <= 0)
                && playerEntity == MinecraftClient.getInstance().player) {
                double y = this.renderManager.gameOptions.fov;
                y /= 100.0;
                Vec3d vec3d = new Vec3d(m * -0.36 * y, -0.045 * y, 0.4);
                vec3d = vec3d.rotateX(-MathHelper.lerp(h, playerEntity.prevPitch, playerEntity.pitch) * (float) (Math.PI / 180.0));
                vec3d = vec3d.rotateY(-MathHelper.lerp(h, playerEntity.prevYaw, playerEntity.yaw) * (float) (Math.PI / 180.0));
                vec3d = vec3d.rotateY(o * 0.5F);
                vec3d = vec3d.rotateX(-o * 0.7F);
                z = MathHelper.lerp(h, playerEntity.prevX, playerEntity.x) + vec3d.x;
                ab = MathHelper.lerp(h, playerEntity.prevY, playerEntity.y) + vec3d.y;
                bb = MathHelper.lerp(h, playerEntity.prevZ, playerEntity.z) + vec3d.z;
                cb = playerEntity.getStandingEyeHeight();
            } else {
                z = MathHelper.lerp(h, playerEntity.prevX, playerEntity.x) - r * s - q * 0.8;
                ab = playerEntity.prevY + playerEntity.getStandingEyeHeight() + (playerEntity.y - playerEntity.prevY) * h - 0.45;
                bb = MathHelper.lerp(h, playerEntity.prevZ, playerEntity.z) - q * s + r * 0.8;
                cb = playerEntity.isInSneakingPose() ? -0.1875F : 0.0F;
            }

            double db = MathHelper.lerp(h, fishingBobberEntity.prevX, fishingBobberEntity.x);
            double eb = MathHelper.lerp(h, fishingBobberEntity.prevY, fishingBobberEntity.y) + 0.25;
            double fb = MathHelper.lerp(h, fishingBobberEntity.prevZ, fishingBobberEntity.z);
            float gb = (float)(z - db);
            float hb = (float)(ab - eb) + cb;
            float ib = (float)(bb - fb);
            class_4588 lvt48 = lvt11.getBuffer(BlockRenderLayer.LINES);
            Matrix4f matrix4f2 = lvt10.method_22910();
            int jb = 16;

            for (int kb = 0; kb < 16; kb++) {
                method_23172(gb, hb, ib, lvt48, matrix4f2, kb / 16);
                method_23172(gb, hb, ib, lvt48, matrix4f2, (kb + 1) / 16);
            }

            lvt10.method_22909();
            super.render(fishingBobberEntity, d, e, f, g, h, lvt10, lvt11);
        }
    }

    private static void method_23172(float f, float g, float h, class_4588 lvt3, Matrix4f matrix4f, float i) {
        lvt3.method_22918(matrix4f, f * i, g * (i * i + i) * 0.5F + 0.25F, h * i).color(0, 0, 0, 255).next();
    }

    public Identifier method_3975(FishingBobberEntity fishingBobberEntity) {
        return SKIN;
    }
}

