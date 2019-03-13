package net.minecraft.client.entity.particle;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.unmapped.C_47379217;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class EntityPickupParticle extends Particle {
    private final Entity entity;
    private final Entity collector;
    private int age;
    private final int lifetime;
    private final float offsetY;
    private final EntityRenderDispatcher entityRenderDispatcher = Minecraft.getInstance().getEntityRenderDispatcher();

    public EntityPickupParticle(World world, Entity entity, Entity entity2, float f) {
        this(world, entity, entity2, f, entity.m_94091929());
    }

    private EntityPickupParticle(World world, Entity entity, Entity entity2, float f, Vec3d vec3d) {
        super(world, entity.x, entity.y, entity.z, vec3d.x, vec3d.y, vec3d.z);
        this.entity = entity;
        this.collector = entity2;
        this.lifetime = 3;
        this.offsetY = f;
    }

    @Override
    public C_47379217 m_14529142() {
        return C_47379217.f_59267516;
    }

    @Override
    public void render(BufferBuilder bufferBuilder, Camera camera, float f, float g, float h, float i, float j, float k) {
        float l = (this.age + f) / this.lifetime;
        l *= l;
        double d = this.entity.x;
        double e = this.entity.y;
        double m = this.entity.z;
        double n = MathHelper.m_23874002(f, this.collector.prevX, this.collector.x);
        double o = MathHelper.m_23874002(f, this.collector.prevY, this.collector.y) + this.offsetY;
        double p = MathHelper.m_23874002(f, this.collector.prevZ, this.collector.z);
        double q = MathHelper.m_23874002(l, d, n);
        double r = MathHelper.m_23874002(l, e, o);
        double s = MathHelper.m_23874002(l, m, p);
        int t = this.getLightColor(f);
        int u = t % 65536;
        int v = t / 65536;
        GLX.multiTexCoord(GLX.GL_TEXTURE1, u, v);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        q -= lerpCameraX;
        r -= lerpCameraY;
        s -= lerpCameraZ;
        GlStateManager.enableLighting();
        this.entityRenderDispatcher.render(this.entity, q, r, s, this.entity.yaw, f, false);
    }

    @Override
    public void tick() {
        this.age++;
        if (this.age == this.lifetime) {
            this.remove();
        }
    }
}

