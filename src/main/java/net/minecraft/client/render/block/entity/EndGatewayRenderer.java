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
    public void render(EndPortalBlockEntity endPortalBlockEntity, double d, double e, double f, float g, int i, float h) {
        GlStateManager.disableFog();
        EndGatewayBlockEntity endGatewayBlockEntity = (EndGatewayBlockEntity)endPortalBlockEntity;
        if (endGatewayBlockEntity.isSpawning() || endGatewayBlockEntity.isOnCooldown()) {
            GlStateManager.alphaFunc(516, 0.1F);
            this.bindTexture(END_GATEWAY_BEAM_LOCATION);
            float j = endGatewayBlockEntity.isSpawning() ? endGatewayBlockEntity.getSpawningBeamHeight(g) : endGatewayBlockEntity.getCooldownBeamHeight(g);
            double k = endGatewayBlockEntity.isSpawning() ? 256.0 - e : 50.0;
            j = MathHelper.sin(j * (float) Math.PI);
            int l = MathHelper.floor(j * k);
            float[] fs = SheepEntity.getColorRgb(endGatewayBlockEntity.isSpawning() ? DyeColor.MAGENTA : DyeColor.PURPLE);
            BeaconRenderer.renderSection(d, e, f, g, j, endGatewayBlockEntity.getWorld().getTime(), 0, l, fs, 0.15, 0.175);
            BeaconRenderer.renderSection(d, e, f, g, j, endGatewayBlockEntity.getWorld().getTime(), 0, -l, fs, 0.15, 0.175);
        }

        super.render(endPortalBlockEntity, d, e, f, g, i, h);
        GlStateManager.enableFog();
    }

    @Override
    protected int getPasses(double d) {
        return super.getPasses(d) + 1;
    }

    @Override
    protected float getOffset() {
        return 1.0F;
    }
}

