package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.EndGatewayBlockEntity;
import net.minecraft.block.entity.EndPortalBlockEntity;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class EndGatewayRenderer extends EndPortalRenderer {
    private static final Identifier END_GATEWAY_BEAM_LOCATION = new Identifier("textures/entity/end_gateway_beam.png");

    @Override
    public void render(EndPortalBlockEntity endPortalBlockEntity, double d, double e, double f, float g, int i) {
        GlStateManager.disableFog();
        EndGatewayBlockEntity endGatewayBlockEntity = (EndGatewayBlockEntity)endPortalBlockEntity;
        if (endGatewayBlockEntity.isSpawning() || endGatewayBlockEntity.isOnCooldown()) {
            GlStateManager.alphaFunc(516, 0.1F);
            this.bindTexture(END_GATEWAY_BEAM_LOCATION);
            float h = endGatewayBlockEntity.isSpawning() ? endGatewayBlockEntity.getBeamAngleWhileSpawning(g) : endGatewayBlockEntity.getBeamAngle(g);
            double j = endGatewayBlockEntity.isSpawning() ? 256.0 - e : 50.0;
            h = MathHelper.sin(h * (float) Math.PI);
            int k = MathHelper.floor(h * j);
            float[] fs = SheepEntity.getColorRgb(endGatewayBlockEntity.isSpawning() ? DyeColor.MAGENTA : DyeColor.PURPLE);
            BeaconRenderer.renderBeamSection(d, e, f, g, h, endGatewayBlockEntity.getWorld().getTime(), 0, k, fs, 0.15, 0.175);
            BeaconRenderer.renderBeamSection(d, e, f, g, h, endGatewayBlockEntity.getWorld().getTime(), 0, -k, fs, 0.15, 0.175);
        }

        super.render(endPortalBlockEntity, d, e, f, g, i);
        GlStateManager.enableFog();
    }

    @Override
    protected int m_15946924(double d) {
        return super.m_15946924(d) + 1;
    }

    @Override
    protected float m_35731894() {
        return 1.0F;
    }
}

