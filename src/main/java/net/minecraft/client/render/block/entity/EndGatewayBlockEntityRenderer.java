package net.minecraft.client.render.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11965;
import net.minecraft.block.entity.EndGatewayBlockEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class EndGatewayBlockEntityRenderer extends EndPortalBlockEntityRenderer<EndGatewayBlockEntity, class_11965> {
    private static final Identifier BEAM_TEXTURE = Identifier.ofVanilla("textures/entity/end_gateway_beam.png");

    public class_11965 method_74335() {
        return new class_11965();
    }

    public void method_74331(
        EndGatewayBlockEntity endGatewayBlockEntity,
        class_11965 lvt2,
        float f,
        Vec3d vec3d,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        super.method_74331(endGatewayBlockEntity, lvt2, f, vec3d, crumblingOverlayCommand);
        World world = endGatewayBlockEntity.getWorld();
        if (endGatewayBlockEntity.isRecentlyGenerated() || endGatewayBlockEntity.needsCooldownBeforeTeleporting() && world != null) {
            lvt2.field_62723 = endGatewayBlockEntity.isRecentlyGenerated()
                ? endGatewayBlockEntity.getRecentlyGeneratedBeamHeight(f)
                : endGatewayBlockEntity.getCooldownBeamHeight(f);
            double d = endGatewayBlockEntity.isRecentlyGenerated() ? endGatewayBlockEntity.getWorld().getTopYInclusive() : 50.0;
            lvt2.field_62723 = MathHelper.sin(lvt2.field_62723 * (float) Math.PI);
            lvt2.field_62722 = MathHelper.floor(lvt2.field_62723 * d);
            lvt2.field_62724 = endGatewayBlockEntity.isRecentlyGenerated() ? DyeColor.MAGENTA.getEntityColor() : DyeColor.PURPLE.getEntityColor();
            lvt2.field_62725 = endGatewayBlockEntity.getWorld() != null ? Math.floorMod(endGatewayBlockEntity.getWorld().getTime(), 40) + f : 0.0F;
        } else {
            lvt2.field_62722 = 0;
        }
    }

    public void render(class_11965 lvt1, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue) {
        if (lvt1.field_62722 > 0) {
            BeaconBlockEntityRenderer.renderBeam(
                matrixStack,
                orderedRenderCommandQueue,
                BEAM_TEXTURE,
                lvt1.field_62723,
                lvt1.field_62725,
                -lvt1.field_62722,
                lvt1.field_62722 * 2,
                lvt1.field_62724,
                0.15F,
                0.175F
            );
        }

        super.render(lvt1, matrixStack, orderedRenderCommandQueue);
    }

    @Override
    protected float getTopYOffset() {
        return 1.0F;
    }

    @Override
    protected float getBottomYOffset() {
        return 0.0F;
    }

    @Override
    protected RenderLayer getLayer() {
        return RenderLayer.getEndGateway();
    }

    @Override
    public int getRenderDistance() {
        return 256;
    }
}

