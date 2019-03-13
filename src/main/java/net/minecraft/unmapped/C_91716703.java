package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.debug.DebugRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.IPosition;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.EntityHitResult;

@Environment(EnvType.CLIENT)
public class C_91716703 implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft f_31337206;
    private final Map<String, C_91716703.C_78750393> f_65897350 = Maps.newHashMap();
    private String f_73895824 = null;

    public void m_79091941(C_91716703.C_78750393 c_78750393) {
        this.f_65897350.put(c_78750393.f_34258283, c_78750393);
    }

    public C_91716703(Minecraft minecraft) {
        this.f_31337206 = minecraft;
    }

    @Override
    public void render(long l) {
        this.m_10632649();
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.disableBoundTexture();

        for (C_91716703.C_78750393 c_78750393 : this.f_65897350.values()) {
            if (this.m_88487956(c_78750393)) {
                this.m_77641247(c_78750393);
            }
        }

        GlStateManager.enableDepth();
        GlStateManager.enableBoundTexture();
        GlStateManager.popMatrix();
    }

    private void m_77641247(C_91716703.C_78750393 c_78750393) {
        int i = 0;
        this.m_28587572(c_78750393.f_98742217, i, c_78750393.f_13277145, -1, 0.03F);
        i++;

        for (String string : c_78750393.f_05509279) {
            int j = -16711936;
            this.m_28587572(c_78750393.f_98742217, i, string, -16711936, 0.02F);
            i++;
        }

        if (this.m_60269532(c_78750393)) {
            for (String string2 : c_78750393.f_82361731) {
                int k = -3355444;
                this.m_28587572(c_78750393.f_98742217, i, string2, -3355444, 0.02F);
                i++;
            }
        }
    }

    private void m_10632649() {
        Entity entity = this.m_82392922();
        if (entity != null) {
            this.f_73895824 = entity.getUuid().toString();
        }
    }

    private boolean m_60269532(C_91716703.C_78750393 c_78750393) {
        return Objects.equals(this.f_73895824, c_78750393.f_34258283);
    }

    @Nullable
    private Entity m_82392922() {
        Entity entity = this.f_31337206.getCamera();
        if (entity == null) {
            return null;
        }

        this.f_31337206.m_04248554().push("BrainDebugRenderer.getTargetedEntity");

        try {
            int i = 160;
            float f = 1.0F;
            this.f_31337206.crosshairTarget = entity.rayTrace(160.0, 1.0F, false);
            Vec3d vec3d = entity.getEyePosition(1.0F);
            Vec3d vec3d2 = entity.getRotationVec(1.0F);
            Vec3d vec3d3 = vec3d.add(vec3d2.x * 160.0, vec3d2.y * 160.0, vec3d2.z * 160.0);
            float g = 1.0F;
            Box box = entity.getShape().m_78709828(vec3d2.scale(160.0)).grown(1.0, 1.0, 1.0);
            int j = 25600;
            EntityHitResult entityHitResult = ProjectileUtils.m_12875869(
                entity, vec3d, vec3d3, box, entityx -> !entityx.isSpectator() && entityx.hasCollision(), 25600.0
            );
            if (entityHitResult == null) {
                return null;
            }

            Entity entity2 = entityHitResult.getEntity();
            Vec3d vec3d4 = entityHitResult.getFacePos();
            return vec3d.squaredDistanceTo(vec3d4) > 25600.0 ? null : entity2;
        } finally {
            this.f_31337206.m_04248554().pop();
        }
    }

    private boolean m_88487956(C_91716703.C_78750393 c_78750393) {
        PlayerEntity playerEntity = this.f_31337206.player;
        BlockPos blockPos = new BlockPos(playerEntity.x, 0.0, playerEntity.z);
        BlockPos blockPos2 = new BlockPos(c_78750393.f_98742217);
        return blockPos.distanceTo(blockPos2) <= 160.0;
    }

    private void m_28587572(IPosition iPosition, int i, String string, int j, float f) {
        double d = 2.4;
        double e = 0.25;
        float g = 0.5F;
        BlockPos blockPos = new BlockPos(iPosition);
        double h = blockPos.getX() + 0.5;
        double k = iPosition.getY() + 2.4 + i * 0.25;
        double l = blockPos.getZ() + 0.5;
        DebugRenderer.renderText(string, h, k, l, j, f, false, 0.5F, true);
    }

    @Environment(EnvType.CLIENT)
    public static class C_78750393 {
        public final String f_34258283;
        public final String f_13277145;
        public final IPosition f_98742217;
        public final List<String> f_05509279 = Lists.newArrayList();
        public final List<String> f_82361731 = Lists.newArrayList();

        public C_78750393(String string, String string2, IPosition iPosition) {
            this.f_34258283 = string;
            this.f_13277145 = string2;
            this.f_98742217 = iPosition;
        }
    }
}

