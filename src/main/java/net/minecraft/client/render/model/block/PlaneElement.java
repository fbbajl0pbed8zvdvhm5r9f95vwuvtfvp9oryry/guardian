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
public class PlaneElement extends BlockElement {
    private final Direction facing;
    private final boolean twoSided;
    private final float shade;

    public PlaneElement(
        Vector3f var1, Vector3f var2, Vector3d var3, Vector3d var4, Vector3d var5, BlockElementFace var6, float var7, Direction var8, boolean var9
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
        BakedElement var5 = new BakedElement(
            this.facing, this.faces[0].getUv(), this.from, this.to, this.shade, this.faces[0].getTint(), false, this.faces[0].getUv().getFacing(), var3
        );
        var1.getQuads(var4).add(new BakedQuad(var5).m_72477883(this.origin, this.rotation, this.scaledRotation));
        if (this.twoSided) {
            BakedElement var6 = new BakedElement(
                this.facing.getOpposite(),
                this.faces[0].getUv(),
                this.from,
                this.to,
                this.shade,
                this.faces[0].getTint(),
                false,
                this.faces[0].getUv().getFacing(),
                var3
            );
            var1.getQuads(var4).add(new BakedQuad(var6).m_72477883(this.origin, this.rotation, this.scaledRotation));
        }

        if (this.faces[0].getOverlay()) {
            BakedElement var8 = new BakedElement(
                this.facing,
                this.faces[0].getUv(),
                this.from,
                this.to,
                this.shade,
                this.faces[0].getTintOverlay(),
                true,
                this.faces[0].getUv().getFacing(),
                var3
            );
            var1.getQuads(var4).add(new BakedQuad(var8).m_72477883(this.origin, this.rotation, this.scaledRotation));
            if (this.twoSided) {
                BakedElement var7 = new BakedElement(
                    this.facing.getOpposite(),
                    this.faces[0].getUv(),
                    this.from,
                    this.to,
                    this.shade,
                    this.faces[0].getTintOverlay(),
                    true,
                    this.faces[0].getUv().getFacing(),
                    var3
                );
                var1.getQuads(var4).add(new BakedQuad(var7).m_72477883(this.origin, this.rotation, this.scaledRotation));
            }
        }
    }
}

