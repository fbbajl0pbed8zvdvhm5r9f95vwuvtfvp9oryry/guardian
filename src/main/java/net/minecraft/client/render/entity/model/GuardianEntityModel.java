package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.GuardianEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class GuardianEntityModel extends EntityModel {
    private ModelPart body;
    private ModelPart eye;
    private ModelPart[] spikes;
    private ModelPart[] tail;

    public GuardianEntityModel() {
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.spikes = new ModelPart[12];
        this.body = new ModelPart(this);
        this.body.setTextureOffset(0, 0).addCuboid(-6.0F, 10.0F, -8.0F, 12, 12, 16);
        this.body.setTextureOffset(0, 28).addCuboid(-8.0F, 10.0F, -6.0F, 2, 12, 12);
        this.body.setTextureOffset(0, 28).addCuboid(6.0F, 10.0F, -6.0F, 2, 12, 12, true);
        this.body.setTextureOffset(16, 40).addCuboid(-6.0F, 8.0F, -6.0F, 12, 2, 12);
        this.body.setTextureOffset(16, 40).addCuboid(-6.0F, 22.0F, -6.0F, 12, 2, 12);

        for (int var1 = 0; var1 < this.spikes.length; var1++) {
            this.spikes[var1] = new ModelPart(this, 0, 0);
            this.spikes[var1].addCuboid(-1.0F, -4.5F, -1.0F, 2, 9, 2);
            this.body.add(this.spikes[var1]);
        }

        this.eye = new ModelPart(this, 8, 0);
        this.eye.addCuboid(-1.0F, 15.0F, 0.0F, 2, 2, 1);
        this.body.add(this.eye);
        this.tail = new ModelPart[3];
        this.tail[0] = new ModelPart(this, 40, 0);
        this.tail[0].addCuboid(-2.0F, 14.0F, 7.0F, 4, 4, 8);
        this.tail[1] = new ModelPart(this, 0, 54);
        this.tail[1].addCuboid(0.0F, 14.0F, 0.0F, 3, 3, 7);
        this.tail[2] = new ModelPart(this);
        this.tail[2].setTextureOffset(41, 32).addCuboid(0.0F, 14.0F, 0.0F, 2, 2, 6);
        this.tail[2].setTextureOffset(25, 19).addCuboid(1.0F, 10.5F, 3.0F, 1, 9, 9);
        this.body.add(this.tail[0]);
        this.tail[0].add(this.tail[1]);
        this.tail[1].add(this.tail[2]);
    }

    public int method_9635() {
        return 54;
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setAngles(var2, var3, var4, var5, var6, var7, var1);
        this.body.render(var7);
    }

    @Override
    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        GuardianEntity var8 = (GuardianEntity)var7;
        float var9 = var3 - var8.ticksAlive;
        this.body.posY = var4 / (180.0F / (float)Math.PI);
        this.body.posX = var5 / (180.0F / (float)Math.PI);
        float[] var10 = new float[]{1.75F, 0.25F, 0.0F, 0.0F, 0.5F, 0.5F, 0.5F, 0.5F, 1.25F, 0.75F, 0.0F, 0.0F};
        float[] var11 = new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.25F, 1.75F, 1.25F, 0.75F, 0.0F, 0.0F, 0.0F, 0.0F};
        float[] var12 = new float[]{0.0F, 0.0F, 0.25F, 1.75F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.75F, 1.25F};
        float[] var13 = new float[]{0.0F, 0.0F, 8.0F, -8.0F, -8.0F, 8.0F, 8.0F, -8.0F, 0.0F, 0.0F, 8.0F, -8.0F};
        float[] var14 = new float[]{-8.0F, -8.0F, -8.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.0F, 8.0F, 8.0F, 8.0F, 8.0F};
        float[] var15 = new float[]{8.0F, -8.0F, 0.0F, 0.0F, -8.0F, -8.0F, 8.0F, 8.0F, 8.0F, -8.0F, 0.0F, 0.0F};
        float var16 = (1.0F - var8.getTailAngle(var9)) * 0.55F;

        for (int var17 = 0; var17 < 12; var17++) {
            this.spikes[var17].posX = (float) Math.PI * var10[var17];
            this.spikes[var17].posY = (float) Math.PI * var11[var17];
            this.spikes[var17].posZ = (float) Math.PI * var12[var17];
            this.spikes[var17].pivotX = var13[var17] * (1.0F + MathHelper.cos(var3 * 1.5F + var17) * 0.01F - var16);
            this.spikes[var17].pivotY = 16.0F + var14[var17] * (1.0F + MathHelper.cos(var3 * 1.5F + var17) * 0.01F - var16);
            this.spikes[var17].pivotZ = var15[var17] * (1.0F + MathHelper.cos(var3 * 1.5F + var17) * 0.01F - var16);
        }

        this.eye.pivotZ = -8.25F;
        Entity var26 = MinecraftClient.getInstance().getCameraEntity();
        if (var8.hasBeamTarget()) {
            var26 = var8.getBeamTarget();
        }

        if (var26 != null) {
            Vec3d var18 = var26.getCameraPosVec(0.0F);
            Vec3d var19 = var7.getCameraPosVec(0.0F);
            double var20 = var18.y - var19.y;
            if (var20 > 0.0) {
                this.eye.pivotY = 0.0F;
            } else {
                this.eye.pivotY = 1.0F;
            }

            Vec3d var22 = var7.getRotationVector(0.0F);
            var22 = new Vec3d(var22.x, 0.0, var22.z);
            Vec3d var23 = new Vec3d(var19.x - var18.x, 0.0, var19.z - var18.z).normalize().rotateY((float) (Math.PI / 2));
            double var24 = var22.dotProduct(var23);
            this.eye.pivotX = MathHelper.sqrt((float)Math.abs(var24)) * 2.0F * (float)Math.signum(var24);
        }

        this.eye.visible = true;
        float var27 = var8.getSpikesExtension(var9);
        this.tail[0].posY = MathHelper.sin(var27) * (float) Math.PI * 0.05F;
        this.tail[1].posY = MathHelper.sin(var27) * (float) Math.PI * 0.1F;
        this.tail[1].pivotX = -1.5F;
        this.tail[1].pivotY = 0.5F;
        this.tail[1].pivotZ = 14.0F;
        this.tail[2].posY = MathHelper.sin(var27) * (float) Math.PI * 0.15F;
        this.tail[2].pivotX = 0.5F;
        this.tail[2].pivotY = 0.5F;
        this.tail[2].pivotZ = 6.0F;
    }
}

