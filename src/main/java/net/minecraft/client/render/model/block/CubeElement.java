package net.minecraft.client.render.model.block;

import javax.vecmath.Vector3d;
import javax.vecmath.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.model.BakedElement;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.client.resource.model.BakedQuad;
import net.minecraft.client.resource.model.ModelRotation;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class CubeElement extends BlockElement {
    final boolean shade;

    public CubeElement(Vector3f var1, Vector3f var2, Vector3d var3, Vector3d var4, Vector3d var5, BlockElementFace[] var6, boolean var7) {
        super(BlockModelElementType.CUBE, var1, var2, var3, var4, var5, var6);
        this.shade = var7;
    }

    @Override
    public void bake(BakedModel var1, ModelRotation var2) {
        for (Direction var6 : Direction.values()) {
            Direction var7 = var2.clockwise(var6);
            BlockElementFace var8 = this.faces[var6.getId()];
            if (var8 != null) {
                Direction var9 = null;
                if (var8.getCull()) {
                    var9 = var7;
                    switch (var9) {
                        case DOWN:
                            if (this.from.y > 0.01F) {
                                var9 = null;
                            }
                            break;
                        case UP:
                            if (this.to.y < 15.99F) {
                                var9 = null;
                            }
                            break;
                        case NORTH:
                            if (this.from.z > 0.01F) {
                                var9 = null;
                            }
                            break;
                        case SOUTH:
                            if (this.to.z < 15.99F) {
                                var9 = null;
                            }
                            break;
                        case WEST:
                            if (this.from.x > 0.01F) {
                                var9 = null;
                            }
                            break;
                        case EAST:
                            if (this.to.x < 15.99F) {
                                var9 = null;
                            }
                    }
                }

                float var10 = this.shade ? (Float)BakedModel.f_05216180.get(var2.counterClockwise(var6)) : 1.0F;
                BakedElement var11 = new BakedElement(var6, var8.getUv(), this.from, this.to, var10, var8.getTint(), false, var8.getUv().getFacing(), var7);
                var1.getQuads(var9).add(new BakedQuad(var11).m_72477883(this.origin, this.rotation, this.scaledRotation));
                if (var8.getOverlay()) {
                    BakedElement var12 = new BakedElement(
                        var6, var8.getUv(), this.from, this.to, var10, var8.getTintOverlay(), true, var8.getUv().getFacing(), var7
                    );
                    var1.getQuads(var9).add(new BakedQuad(var12).m_72477883(this.origin, this.rotation, this.scaledRotation));
                }
            }
        }
    }
}

