package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.monster.GuardianEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class GuardianModel extends Model<GuardianEntity> {
    private static final float[] f_59330294 = new float[]{1.75F, 0.25F, 0.0F, 0.0F, 0.5F, 0.5F, 0.5F, 0.5F, 1.25F, 0.75F, 0.0F, 0.0F};
    private static final float[] f_34934939 = new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.25F, 1.75F, 1.25F, 0.75F, 0.0F, 0.0F, 0.0F, 0.0F};
    private static final float[] f_98017996 = new float[]{0.0F, 0.0F, 0.25F, 1.75F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.75F, 1.25F};
    private static final float[] f_65955367 = new float[]{0.0F, 0.0F, 8.0F, -8.0F, -8.0F, 8.0F, 8.0F, -8.0F, 0.0F, 0.0F, 8.0F, -8.0F};
    private static final float[] f_02587962 = new float[]{-8.0F, -8.0F, -8.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.0F, 8.0F, 8.0F, 8.0F, 8.0F};
    private static final float[] f_97144332 = new float[]{8.0F, -8.0F, 0.0F, 0.0F, -8.0F, -8.0F, 8.0F, 8.0F, 8.0F, -8.0F, 0.0F, 0.0F};
    private final ModelPart head;
    private final ModelPart eye;
    private final ModelPart[] spikes;
    private final ModelPart[] tail;

    public GuardianModel() {
        this.f_35376783 = 64;
        this.f_50207596 = 64;
        this.spikes = new ModelPart[12];
        this.head = new ModelPart(this);
        this.head.setTextureCoords(0, 0).addBox(-6.0F, 10.0F, -8.0F, 12, 12, 16);
        this.head.setTextureCoords(0, 28).addBox(-8.0F, 10.0F, -6.0F, 2, 12, 12);
        this.head.setTextureCoords(0, 28).addBox(6.0F, 10.0F, -6.0F, 2, 12, 12, true);
        this.head.setTextureCoords(16, 40).addBox(-6.0F, 8.0F, -6.0F, 12, 2, 12);
        this.head.setTextureCoords(16, 40).addBox(-6.0F, 22.0F, -6.0F, 12, 2, 12);

        for (int i = 0; i < this.spikes.length; i++) {
            this.spikes[i] = new ModelPart(this, 0, 0);
            this.spikes[i].addBox(-1.0F, -4.5F, -1.0F, 2, 9, 2);
            this.head.addChild(this.spikes[i]);
        }

        this.eye = new ModelPart(this, 8, 0);
        this.eye.addBox(-1.0F, 15.0F, 0.0F, 2, 2, 1);
        this.head.addChild(this.eye);
        this.tail = new ModelPart[3];
        this.tail[0] = new ModelPart(this, 40, 0);
        this.tail[0].addBox(-2.0F, 14.0F, 7.0F, 4, 4, 8);
        this.tail[1] = new ModelPart(this, 0, 54);
        this.tail[1].addBox(0.0F, 14.0F, 0.0F, 3, 3, 7);
        this.tail[2] = new ModelPart(this);
        this.tail[2].setTextureCoords(41, 32).addBox(0.0F, 14.0F, 0.0F, 2, 2, 6);
        this.tail[2].setTextureCoords(25, 19).addBox(1.0F, 10.5F, 3.0F, 1, 9, 9);
        this.head.addChild(this.tail[0]);
        this.tail[0].addChild(this.tail[1]);
        this.tail[1].addChild(this.tail[2]);
    }

    public void render(GuardianEntity guardianEntity, float f, float g, float h, float i, float j, float k) {
        this.setup(guardianEntity, f, g, h, i, j, k);
        this.head.render(k);
    }

    public void setup(GuardianEntity guardianEntity, float f, float g, float h, float i, float j, float k) {
        float l = h - guardianEntity.ticks;
        this.head.rotationY = i * (float) (Math.PI / 180.0);
        this.head.rotationX = j * (float) (Math.PI / 180.0);
        float m = (1.0F - guardianEntity.getSpikesExtension(l)) * 0.55F;

        for (int n = 0; n < 12; n++) {
            this.spikes[n].rotationX = (float) Math.PI * f_59330294[n];
            this.spikes[n].rotationY = (float) Math.PI * f_34934939[n];
            this.spikes[n].rotationZ = (float) Math.PI * f_98017996[n];
            this.spikes[n].x = f_65955367[n] * (1.0F + MathHelper.cos(h * 1.5F + n) * 0.01F - m);
            this.spikes[n].y = 16.0F + f_02587962[n] * (1.0F + MathHelper.cos(h * 1.5F + n) * 0.01F - m);
            this.spikes[n].z = f_97144332[n] * (1.0F + MathHelper.cos(h * 1.5F + n) * 0.01F - m);
        }

        this.eye.z = -8.25F;
        Entity entity = Minecraft.getInstance().getCamera();
        if (guardianEntity.hasBeamTarget()) {
            entity = guardianEntity.getLaserTarget();
        }

        if (entity != null) {
            Vec3d vec3d = entity.getEyePosition(0.0F);
            Vec3d vec3d2 = guardianEntity.getEyePosition(0.0F);
            double d = vec3d.y - vec3d2.y;
            if (d > 0.0) {
                this.eye.y = 0.0F;
            } else {
                this.eye.y = 1.0F;
            }

            Vec3d vec3d3 = guardianEntity.getRotationVec(0.0F);
            vec3d3 = new Vec3d(vec3d3.x, 0.0, vec3d3.z);
            Vec3d vec3d4 = new Vec3d(vec3d2.x - vec3d.x, 0.0, vec3d2.z - vec3d.z).normalize().rotateY((float) (Math.PI / 2));
            double e = vec3d3.dot(vec3d4);
            this.eye.x = MathHelper.sqrt((float)Math.abs(e)) * 2.0F * (float)Math.signum(e);
        }

        this.eye.visible = true;
        float o = guardianEntity.getTailAngle(l);
        this.tail[0].rotationY = MathHelper.sin(o) * (float) Math.PI * 0.05F;
        this.tail[1].rotationY = MathHelper.sin(o) * (float) Math.PI * 0.1F;
        this.tail[1].x = -1.5F;
        this.tail[1].y = 0.5F;
        this.tail[1].z = 14.0F;
        this.tail[2].rotationY = MathHelper.sin(o) * (float) Math.PI * 0.15F;
        this.tail[2].x = 0.5F;
        this.tail[2].y = 0.5F;
        this.tail[2].z = 6.0F;
    }
}

