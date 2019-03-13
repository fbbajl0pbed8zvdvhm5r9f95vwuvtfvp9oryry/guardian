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
public class C_4489993 implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft f_1935484;
    private final Map<String, C_4489993.C_2453804> f_2590162 = Maps.newHashMap();
    private String f_1244838 = null;

    public void m_2960226(C_4489993.C_2453804 c_2453804) {
        this.f_2590162.put(c_2453804.f_8157596, c_2453804);
    }

    public C_4489993(Minecraft minecraft) {
        this.f_1935484 = minecraft;
    }

    @Override
    public void render(long l) {
        this.m_6628148();
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.disableTexture();

        for (C_4489993.C_2453804 c_2453804 : this.f_2590162.values()) {
            if (this.m_7201850(c_2453804)) {
                this.m_6862943(c_2453804);
            }
        }

        GlStateManager.enableDepthTest();
        GlStateManager.enableTexture();
        GlStateManager.popMatrix();
    }

    private void m_6862943(C_4489993.C_2453804 c_2453804) {
        int i = 0;
        this.m_0780307(c_2453804.f_0956863, i, c_2453804.f_0682759, -1, 0.03F);
        i++;

        for (String string : c_2453804.f_4520426) {
            int j = -16711936;
            this.m_0780307(c_2453804.f_0956863, i, string, -16711936, 0.02F);
            i++;
        }

        if (this.m_1590793(c_2453804)) {
            for (String string2 : c_2453804.f_4541236) {
                int k = -3355444;
                this.m_0780307(c_2453804.f_0956863, i, string2, -3355444, 0.02F);
                i++;
            }
        }
    }

    private void m_6628148() {
        Entity entity = this.m_2558131();
        if (entity != null) {
            this.f_1244838 = entity.getUuid().toString();
        }
    }

    private boolean m_1590793(C_4489993.C_2453804 c_2453804) {
        return Objects.equals(this.f_1244838, c_2453804.f_8157596);
    }

    @Nullable
    private Entity m_2558131() {
        Entity entity = this.f_1935484.getCamera();
        if (entity == null) {
            return null;
        }

        this.f_1935484.m_2080361().push("BrainDebugRenderer.getTargetedEntity");

        try {
            int i = 160;
            float f = 1.0F;
            this.f_1935484.crosshairTarget = entity.rayTrace(160.0, 1.0F, false);
            Vec3d vec3d = entity.getEyePosition(1.0F);
            Vec3d vec3d2 = entity.getRotationVec(1.0F);
            Vec3d vec3d3 = vec3d.add(vec3d2.x * 160.0, vec3d2.y * 160.0, vec3d2.z * 160.0);
            float g = 1.0F;
            Box box = entity.getShape().m_1908384(vec3d2.scale(160.0)).grown(1.0, 1.0, 1.0);
            int j = 25600;
            EntityHitResult entityHitResult = ProjectileUtils.m_9196796(
                entity, vec3d, vec3d3, box, entityx -> !entityx.isSpectator() && entityx.hasCollision(), 25600.0
            );
            if (entityHitResult == null) {
                return null;
            }

            Entity entity2 = entityHitResult.getEntity();
            Vec3d vec3d4 = entityHitResult.getFacePos();
            return vec3d.squaredDistanceTo(vec3d4) > 25600.0 ? null : entity2;
        } finally {
            this.f_1935484.m_2080361().pop();
        }
    }

    private boolean m_7201850(C_4489993.C_2453804 c_2453804) {
        PlayerEntity playerEntity = this.f_1935484.player;
        BlockPos blockPos = new BlockPos(playerEntity.x, 0.0, playerEntity.z);
        BlockPos blockPos2 = new BlockPos(c_2453804.f_0956863);
        return blockPos.distanceTo(blockPos2) <= 160.0;
    }

    private void m_0780307(IPosition iPosition, int i, String string, int j, float f) {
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
    public static class C_2453804 {
        public final String f_8157596;
        public final String f_0682759;
        public final IPosition f_0956863;
        public final List<String> f_4520426 = Lists.newArrayList();
        public final List<String> f_4541236 = Lists.newArrayList();

        public C_2453804(String string, String string2, IPosition iPosition) {
            this.f_8157596 = string;
            this.f_0682759 = string2;
            this.f_0956863 = iPosition;
        }
    }
}

