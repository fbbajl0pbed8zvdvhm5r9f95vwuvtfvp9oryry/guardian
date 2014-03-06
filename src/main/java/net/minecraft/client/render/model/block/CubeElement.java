package net.minecraft.client.render.model.block;

import javax.vecmath.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.client.resource.model.BakedQuad;
import net.minecraft.client.resource.model.ModelRotation;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class CubeElement extends BlockElement {
    final boolean shade;

    public CubeElement(Vector3f var1, Vector3f var2, Vector3f var3, Vector3f var4, Vector3f var5, BlockElementFace[] var6, boolean var7) {
        super(BlockModelElementType.CUBE, var1, var2, var3, var4, var5, var6);
        this.shade = var7;
    }

    @Override
    public void bake(BakedModel var1, ModelRotation var2) {
        for (Direction var6 : Direction.values()) {
            Direction var7 = var2.clockwise(var6);
            int var8 = var7.getId();
            BlockElementFace var9 = this.faces[var8];
            Direction var10 = var9.getCull() ? var6 : null;
            float var11 = this.shade ? (Float)BakedModel.f_05216180.get(var6) : 1.0F;
            var1.getQuads(var10)
                .add(
                    new BakedQuad(var7, var9.getUv(), this.from, this.to, var11, var9.getTint(), false, var9.getUv().getFacing())
                        .m_45106507(this.origin, this.rotation, this.scaledRotation)
                );
            if (var9.getOverlay()) {
                var1.getQuads(var10)
                    .add(
                        new BakedQuad(var7, var9.getUv(), this.from, this.to, var11, var9.getTintOverlay(), true, var9.getUv().getFacing())
                            .m_45106507(this.origin, this.rotation, this.scaledRotation)
                    );
            }
        }
    }
}

