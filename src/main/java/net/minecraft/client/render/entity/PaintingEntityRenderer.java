package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_4608;
import net.minecraft.block.BlockRenderLayer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.PaintingManager;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.Matrix4f;
import net.minecraft.client.util.math.Vector3f;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.decoration.painting.PaintingMotive;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class PaintingEntityRenderer extends EntityRenderer<PaintingEntity> {
    public PaintingEntityRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    public void method_4075(PaintingEntity paintingEntity, double d, double e, double f, float g, float h, class_4587 lvt10, class_4597 lvt11) {
        lvt10.method_22903();
        lvt10.method_22907(Vector3f.field_20705.method_23214(180.0F - g, true));
        PaintingMotive paintingMotive = paintingEntity.motive;
        float i = 0.0625F;
        lvt10.method_22905(0.0625F, 0.0625F, 0.0625F);
        class_4588 lvt14 = lvt11.getBuffer(BlockRenderLayer.method_23017(this.method_4077(paintingEntity)));
        class_4608.method_23211(lvt14);
        PaintingManager paintingManager = MinecraftClient.getInstance().getPaintingManager();
        this.method_4074(
            lvt10.method_22910(),
            lvt14,
            paintingEntity,
            paintingMotive.getWidth(),
            paintingMotive.getHeight(),
            paintingManager.getPaintingSprite(paintingMotive),
            paintingManager.getBackSprite()
        );
        lvt14.method_22923();
        lvt10.method_22909();
        super.render(paintingEntity, d, e, f, g, h, lvt10, lvt11);
    }

    public Identifier method_4077(PaintingEntity paintingEntity) {
        return SpriteAtlasTexture.PAINTING_ATLAS_TEX;
    }

    private void method_4074(Matrix4f matrix4f, class_4588 lvt2, PaintingEntity paintingEntity, int i, int j, Sprite sprite, Sprite sprite2) {
        float f = -i / 2.0F;
        float g = -j / 2.0F;
        float h = 0.5F;
        float k = sprite2.getMinU();
        float l = sprite2.getMaxU();
        float m = sprite2.getMinV();
        float n = sprite2.getMaxV();
        float o = sprite2.getMinU();
        float p = sprite2.getMaxU();
        float q = sprite2.getMinV();
        float r = sprite2.getV(1.0);
        float s = sprite2.getMinU();
        float t = sprite2.getU(1.0);
        float u = sprite2.getMinV();
        float v = sprite2.getMaxV();
        int w = i / 16;
        int x = j / 16;
        double d = 16.0 / w;
        double e = 16.0 / x;

        for (int y = 0; y < w; y++) {
            for (int z = 0; z < x; z++) {
                float ab = f + (y + 1) * 16;
                float bb = f + y * 16;
                float cb = g + (z + 1) * 16;
                float db = g + z * 16;
                int eb = MathHelper.floor(paintingEntity.x);
                int fb = MathHelper.floor(paintingEntity.y + (cb + db) / 2.0F / 16.0F);
                int gb = MathHelper.floor(paintingEntity.z);
                Direction direction = paintingEntity.getHorizontalFacing();
                if (direction == Direction.NORTH) {
                    eb = MathHelper.floor(paintingEntity.x + (ab + bb) / 2.0F / 16.0F);
                }

                if (direction == Direction.WEST) {
                    gb = MathHelper.floor(paintingEntity.z - (ab + bb) / 2.0F / 16.0F);
                }

                if (direction == Direction.SOUTH) {
                    eb = MathHelper.floor(paintingEntity.x - (ab + bb) / 2.0F / 16.0F);
                }

                if (direction == Direction.EAST) {
                    gb = MathHelper.floor(paintingEntity.z + (ab + bb) / 2.0F / 16.0F);
                }

                int hb = paintingEntity.world.getLightmapIndex(new BlockPos(eb, fb, gb));
                float ib = sprite.getU(d * (w - y));
                float jb = sprite.getU(d * (w - (y + 1)));
                float kb = sprite.getV(e * (x - z));
                float lb = sprite.getV(e * (x - (z + 1)));
                this.method_23188(matrix4f, lvt2, ab, db, jb, kb, -0.5F, 0, 0, -1, hb);
                this.method_23188(matrix4f, lvt2, bb, db, ib, kb, -0.5F, 0, 0, -1, hb);
                this.method_23188(matrix4f, lvt2, bb, cb, ib, lb, -0.5F, 0, 0, -1, hb);
                this.method_23188(matrix4f, lvt2, ab, cb, jb, lb, -0.5F, 0, 0, -1, hb);
                this.method_23188(matrix4f, lvt2, ab, cb, k, m, 0.5F, 0, 0, 1, hb);
                this.method_23188(matrix4f, lvt2, bb, cb, l, m, 0.5F, 0, 0, 1, hb);
                this.method_23188(matrix4f, lvt2, bb, db, l, n, 0.5F, 0, 0, 1, hb);
                this.method_23188(matrix4f, lvt2, ab, db, k, n, 0.5F, 0, 0, 1, hb);
                this.method_23188(matrix4f, lvt2, ab, cb, o, q, -0.5F, 0, 1, 0, hb);
                this.method_23188(matrix4f, lvt2, bb, cb, p, q, -0.5F, 0, 1, 0, hb);
                this.method_23188(matrix4f, lvt2, bb, cb, p, r, 0.5F, 0, 1, 0, hb);
                this.method_23188(matrix4f, lvt2, ab, cb, o, r, 0.5F, 0, 1, 0, hb);
                this.method_23188(matrix4f, lvt2, ab, db, o, q, 0.5F, 0, -1, 0, hb);
                this.method_23188(matrix4f, lvt2, bb, db, p, q, 0.5F, 0, -1, 0, hb);
                this.method_23188(matrix4f, lvt2, bb, db, p, r, -0.5F, 0, -1, 0, hb);
                this.method_23188(matrix4f, lvt2, ab, db, o, r, -0.5F, 0, -1, 0, hb);
                this.method_23188(matrix4f, lvt2, ab, cb, t, u, 0.5F, -1, 0, 0, hb);
                this.method_23188(matrix4f, lvt2, ab, db, t, v, 0.5F, -1, 0, 0, hb);
                this.method_23188(matrix4f, lvt2, ab, db, s, v, -0.5F, -1, 0, 0, hb);
                this.method_23188(matrix4f, lvt2, ab, cb, s, u, -0.5F, -1, 0, 0, hb);
                this.method_23188(matrix4f, lvt2, bb, cb, t, u, -0.5F, 1, 0, 0, hb);
                this.method_23188(matrix4f, lvt2, bb, db, t, v, -0.5F, 1, 0, 0, hb);
                this.method_23188(matrix4f, lvt2, bb, db, s, v, 0.5F, 1, 0, 0, hb);
                this.method_23188(matrix4f, lvt2, bb, cb, s, u, 0.5F, 1, 0, 0, hb);
            }
        }
    }

    private void method_23188(Matrix4f matrix4f, class_4588 lvt2, float f, float g, float h, float i, float j, int k, int l, int m, int n) {
        lvt2.method_22918(matrix4f, f, g, j).color(255, 255, 255, 255).texture(h, i).method_22916(n).method_22914(k, l, m).next();
    }
}

