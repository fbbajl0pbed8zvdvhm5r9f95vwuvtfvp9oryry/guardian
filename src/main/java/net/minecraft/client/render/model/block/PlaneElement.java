package net.minecraft.client.render.model.block;

import javax.vecmath.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.client.resource.model.BakedQuad;
import net.minecraft.client.resource.model.ModelRotation;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class PlaneElement extends BlockElement {
    private final Direction facing;
    private final boolean twoSided;
    private final float shade;

    public PlaneElement(
        Vector3f var1, Vector3f var2, Vector3f var3, Vector3f var4, Vector3f var5, BlockElementFace var6, float var7, Direction var8, boolean var9
    ) {
        super(BlockModelElementType.PLANE, var1, var2, var3, var4, var5, new BlockElementFace[]{var6});
        this.shade = var7;
        this.facing = var8;
        this.twoSided = var9;
    }

    @Override
    public void bake(BakedModel var1, ModelRotation var2) {
        Direction var3 = var2.clockwise(this.facing);
        Direction var4 = this.faces[0].getCull() ? var3 : null;
        var1.getQuads(var4)
            .add(
                new BakedQuad(
                        this.facing, this.faces[0].getUv(), this.from, this.to, this.shade, this.faces[0].getTint(), false, this.faces[0].getUv().getFacing()
                    )
                    .m_45106507(this.origin, this.rotation, this.scaledRotation)
            );
        if (this.twoSided) {
            var1.getQuads(var4)
                .add(
                    new BakedQuad(
                            this.facing.getOpposite(),
                            this.faces[0].getUv(),
                            this.from,
                            this.to,
                            this.shade,
                            this.faces[0].getTint(),
                            false,
                            this.faces[0].getUv().getFacing()
                        )
                        .m_45106507(this.origin, this.rotation, this.scaledRotation)
                );
        }

        if (this.faces[0].getOverlay()) {
            var1.getQuads(var4)
                .add(
                    new BakedQuad(
                            this.facing,
                            this.faces[0].getUv(),
                            this.from,
                            this.to,
                            this.shade,
                            this.faces[0].getTintOverlay(),
                            true,
                            this.faces[0].getUv().getFacing()
                        )
                        .m_45106507(this.origin, this.rotation, this.scaledRotation)
                );
            if (this.twoSided) {
                var1.getQuads(var4)
                    .add(
                        new BakedQuad(
                                this.facing.getOpposite(),
                                this.faces[0].getUv(),
                                this.from,
                                this.to,
                                this.shade,
                                this.faces[0].getTintOverlay(),
                                true,
                                this.faces[0].getUv().getFacing()
                            )
                            .m_45106507(this.origin, this.rotation, this.scaledRotation)
                    );
            }
        }
    }
}

