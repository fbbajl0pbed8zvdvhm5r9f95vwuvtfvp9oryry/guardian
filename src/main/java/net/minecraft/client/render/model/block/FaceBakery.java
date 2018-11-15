package net.minecraft.client.render.model.block;

import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.BlockFace;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.resource.model.BakedQuad;
import net.minecraft.client.resource.model.ModelRotation;
import net.minecraft.unmapped.C_40247566;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;

@Environment(EnvType.CLIENT)
public class FaceBakery {
    private static final float SCALE_22_5_DEGREES = 1.0F / (float)Math.cos((float) (Math.PI / 8)) - 1.0F;
    private static final float SCALE_45_DEGREES = 1.0F / (float)Math.cos((float) (Math.PI / 4)) - 1.0F;
    private static final FaceBakery.CoordinateFixup[] FIXUPS = new FaceBakery.CoordinateFixup[ModelRotation.values().length * Direction.values().length];
    private static final FaceBakery.CoordinateFixup ROTATE_0 = new FaceBakery.CoordinateFixup() {
        @Override
        BlockElementTexture apply(float f, float g, float h, float i) {
            return new BlockElementTexture(new float[]{f, g, h, i}, 0);
        }
    };
    private static final FaceBakery.CoordinateFixup ROTATE_90 = new FaceBakery.CoordinateFixup() {
        @Override
        BlockElementTexture apply(float f, float g, float h, float i) {
            return new BlockElementTexture(new float[]{i, 16.0F - f, g, 16.0F - h}, 270);
        }
    };
    private static final FaceBakery.CoordinateFixup ROTATE_180 = new FaceBakery.CoordinateFixup() {
        @Override
        BlockElementTexture apply(float f, float g, float h, float i) {
            return new BlockElementTexture(new float[]{16.0F - f, 16.0F - g, 16.0F - h, 16.0F - i}, 0);
        }
    };
    private static final FaceBakery.CoordinateFixup ROTATE_270 = new FaceBakery.CoordinateFixup() {
        @Override
        BlockElementTexture apply(float f, float g, float h, float i) {
            return new BlockElementTexture(new float[]{16.0F - g, h, 16.0F - i, f}, 90);
        }
    };

    public BakedQuad bakeQuad(
        Vector3f vector3f,
        Vector3f vector3f2,
        BlockElementFace blockElementFace,
        TextureAtlasSprite textureAtlasSprite,
        Direction direction,
        ModelState modelState,
        @Nullable BlockElementRotation blockElementRotation,
        boolean bl
    ) {
        BlockElementTexture blockElementTexture = blockElementFace.textureCoords;
        if (modelState.isUvLocked()) {
            blockElementTexture = this.applyFixup(blockElementFace.textureCoords, direction, modelState.getRotation());
        }

        float[] fs = new float[blockElementTexture.coordinates.length];
        System.arraycopy(blockElementTexture.coordinates, 0, fs, 0, fs.length);
        float f = textureAtlasSprite.getWidth() / (textureAtlasSprite.getUMax() - textureAtlasSprite.getUMin());
        float g = textureAtlasSprite.getHeight() / (textureAtlasSprite.getVMax() - textureAtlasSprite.getVMin());
        float h = 4.0F / Math.max(g, f);
        float i = (
                blockElementTexture.coordinates[0]
                    + blockElementTexture.coordinates[0]
                    + blockElementTexture.coordinates[2]
                    + blockElementTexture.coordinates[2]
            )
            / 4.0F;
        float j = (
                blockElementTexture.coordinates[1]
                    + blockElementTexture.coordinates[1]
                    + blockElementTexture.coordinates[3]
                    + blockElementTexture.coordinates[3]
            )
            / 4.0F;
        blockElementTexture.coordinates[0] = MathHelper.m_59757993(h, blockElementTexture.coordinates[0], i);
        blockElementTexture.coordinates[2] = MathHelper.m_59757993(h, blockElementTexture.coordinates[2], i);
        blockElementTexture.coordinates[1] = MathHelper.m_59757993(h, blockElementTexture.coordinates[1], j);
        blockElementTexture.coordinates[3] = MathHelper.m_59757993(h, blockElementTexture.coordinates[3], j);
        int[] is = this.bakeVertices(
            blockElementTexture, textureAtlasSprite, direction, this.getShape(vector3f, vector3f2), modelState.getRotation(), blockElementRotation, bl
        );
        Direction direction2 = getFacing(is);
        System.arraycopy(fs, 0, blockElementTexture.coordinates, 0, fs.length);
        if (blockElementRotation == null) {
            this.calculateWinding(is, direction2);
        }

        return new BakedQuad(is, blockElementFace.tintIndex, direction2, textureAtlasSprite);
    }

    private BlockElementTexture applyFixup(BlockElementTexture blockElementTexture, Direction direction, ModelRotation modelRotation) {
        return FIXUPS[calcFixupIndex(modelRotation, direction)].apply(blockElementTexture);
    }

    private int[] bakeVertices(
        BlockElementTexture blockElementTexture,
        TextureAtlasSprite textureAtlasSprite,
        Direction direction,
        float[] fs,
        ModelRotation modelRotation,
        @Nullable BlockElementRotation blockElementRotation,
        boolean bl
    ) {
        int[] is = new int[28];

        for (int i = 0; i < 4; i++) {
            this.bakeVertex(is, i, direction, blockElementTexture, fs, textureAtlasSprite, modelRotation, blockElementRotation, bl);
        }

        return is;
    }

    private int getShadeValue(Direction direction) {
        float f = this.getShade(direction);
        int i = MathHelper.clamp((int)(f * 255.0F), 0, 255);
        return 0xFF000000 | i << 16 | i << 8 | i;
    }

    private float getShade(Direction direction) {
        switch (direction) {
            case DOWN:
                return 0.5F;
            case UP:
                return 1.0F;
            case NORTH:
            case SOUTH:
                return 0.8F;
            case WEST:
            case EAST:
                return 0.6F;
            default:
                return 1.0F;
        }
    }

    private float[] getShape(Vector3f vector3f, Vector3f vector3f2) {
        float[] fs = new float[Direction.values().length];
        fs[BlockFace.Constants.MIN_X] = vector3f.x() / 16.0F;
        fs[BlockFace.Constants.MIN_Y] = vector3f.y() / 16.0F;
        fs[BlockFace.Constants.MIN_Z] = vector3f.z() / 16.0F;
        fs[BlockFace.Constants.MAX_X] = vector3f2.x() / 16.0F;
        fs[BlockFace.Constants.MAX_Y] = vector3f2.y() / 16.0F;
        fs[BlockFace.Constants.MAX_Z] = vector3f2.z() / 16.0F;
        return fs;
    }

    private void bakeVertex(
        int[] is,
        int i,
        Direction direction,
        BlockElementTexture blockElementTexture,
        float[] fs,
        TextureAtlasSprite textureAtlasSprite,
        ModelRotation modelRotation,
        @Nullable BlockElementRotation blockElementRotation,
        boolean bl
    ) {
        Direction direction2 = modelRotation.clockwise(direction);
        int j = bl ? this.getShadeValue(direction2) : -1;
        BlockFace.Vertex vertex = BlockFace.byDirection(direction).getVertex(i);
        Vector3f vector3f = new Vector3f(fs[vertex.x], fs[vertex.y], fs[vertex.z]);
        this.applyElementRotation(vector3f, blockElementRotation);
        int k = this.applyModelRotation(vector3f, direction, i, modelRotation);
        this.fillVertex(is, k, i, vector3f, j, textureAtlasSprite, blockElementTexture);
    }

    private void fillVertex(int[] is, int i, int j, Vector3f vector3f, int k, TextureAtlasSprite textureAtlasSprite, BlockElementTexture blockElementTexture) {
        int l = i * 7;
        is[l] = Float.floatToRawIntBits(vector3f.x());
        is[l + 1] = Float.floatToRawIntBits(vector3f.y());
        is[l + 2] = Float.floatToRawIntBits(vector3f.z());
        is[l + 3] = k;
        is[l + 4] = Float.floatToRawIntBits(textureAtlasSprite.getU(blockElementTexture.getU(j)));
        is[l + 4 + 1] = Float.floatToRawIntBits(textureAtlasSprite.getV(blockElementTexture.getV(j)));
    }

    private void applyElementRotation(Vector3f vector3f, @Nullable BlockElementRotation blockElementRotation) {
        if (blockElementRotation != null) {
            Vector3f vector3f2;
            Vector3f vector3f3;
            switch (blockElementRotation.axis) {
                case X:
                    vector3f2 = new Vector3f(1.0F, 0.0F, 0.0F);
                    vector3f3 = new Vector3f(0.0F, 1.0F, 1.0F);
                    break;
                case Y:
                    vector3f2 = new Vector3f(0.0F, 1.0F, 0.0F);
                    vector3f3 = new Vector3f(1.0F, 0.0F, 1.0F);
                    break;
                case Z:
                    vector3f2 = new Vector3f(0.0F, 0.0F, 1.0F);
                    vector3f3 = new Vector3f(1.0F, 1.0F, 0.0F);
                    break;
                default:
                    throw new IllegalArgumentException("There are only 3 axes");
            }

            Quaternion quaternion = new Quaternion(vector3f2, blockElementRotation.angle, true);
            if (blockElementRotation.rescale) {
                if (Math.abs(blockElementRotation.angle) == 22.5F) {
                    vector3f3.mul(SCALE_22_5_DEGREES);
                } else {
                    vector3f3.mul(SCALE_45_DEGREES);
                }

                vector3f3.add(1.0F, 1.0F, 1.0F);
            } else {
                vector3f3.set(1.0F, 1.0F, 1.0F);
            }

            this.rotateVertex(vector3f, new Vector3f(blockElementRotation.origin), quaternion, vector3f3);
        }
    }

    public int applyModelRotation(Vector3f vector3f, Direction direction, int i, ModelRotation modelRotation) {
        if (modelRotation == ModelRotation.X0_Y0) {
            return i;
        }

        this.rotateVertex(vector3f, new Vector3f(0.5F, 0.5F, 0.5F), modelRotation.getRotationVector(), new Vector3f(1.0F, 1.0F, 1.0F));
        return modelRotation.apply(direction, i);
    }

    private void rotateVertex(Vector3f vector3f, Vector3f vector3f2, Quaternion quaternion, Vector3f vector3f3) {
        C_40247566 c_40247566 = new C_40247566(vector3f.x() - vector3f2.x(), vector3f.y() - vector3f2.y(), vector3f.z() - vector3f2.z(), 1.0F);
        c_40247566.m_48283536(quaternion);
        c_40247566.m_84152655(vector3f3);
        vector3f.set(c_40247566.m_13957956() + vector3f2.x(), c_40247566.m_66172208() + vector3f2.y(), c_40247566.m_82678253() + vector3f2.z());
    }

    public static Direction getFacing(int[] is) {
        Vector3f vector3f = new Vector3f(Float.intBitsToFloat(is[0]), Float.intBitsToFloat(is[1]), Float.intBitsToFloat(is[2]));
        Vector3f vector3f2 = new Vector3f(Float.intBitsToFloat(is[7]), Float.intBitsToFloat(is[8]), Float.intBitsToFloat(is[9]));
        Vector3f vector3f3 = new Vector3f(Float.intBitsToFloat(is[14]), Float.intBitsToFloat(is[15]), Float.intBitsToFloat(is[16]));
        Vector3f vector3f4 = new Vector3f(vector3f);
        vector3f4.sub(vector3f2);
        Vector3f vector3f5 = new Vector3f(vector3f3);
        vector3f5.sub(vector3f2);
        Vector3f vector3f6 = new Vector3f(vector3f5);
        vector3f6.cross(vector3f4);
        vector3f6.normalize();
        Direction direction = null;
        float f = 0.0F;

        for (Direction direction2 : Direction.values()) {
            Vec3i vec3i = direction2.getNormal();
            Vector3f vector3f7 = new Vector3f(vec3i.getX(), vec3i.getY(), vec3i.getZ());
            float g = vector3f6.dot(vector3f7);
            if (g >= 0.0F && g > f) {
                f = g;
                direction = direction2;
            }
        }

        return direction == null ? Direction.UP : direction;
    }

    private void calculateWinding(int[] is, Direction direction) {
        int[] js = new int[is.length];
        System.arraycopy(is, 0, js, 0, is.length);
        float[] fs = new float[Direction.values().length];
        fs[BlockFace.Constants.MIN_X] = 999.0F;
        fs[BlockFace.Constants.MIN_Y] = 999.0F;
        fs[BlockFace.Constants.MIN_Z] = 999.0F;
        fs[BlockFace.Constants.MAX_X] = -999.0F;
        fs[BlockFace.Constants.MAX_Y] = -999.0F;
        fs[BlockFace.Constants.MAX_Z] = -999.0F;

        for (int i = 0; i < 4; i++) {
            int j = 7 * i;
            float f = Float.intBitsToFloat(js[j]);
            float g = Float.intBitsToFloat(js[j + 1]);
            float h = Float.intBitsToFloat(js[j + 2]);
            if (f < fs[BlockFace.Constants.MIN_X]) {
                fs[BlockFace.Constants.MIN_X] = f;
            }

            if (g < fs[BlockFace.Constants.MIN_Y]) {
                fs[BlockFace.Constants.MIN_Y] = g;
            }

            if (h < fs[BlockFace.Constants.MIN_Z]) {
                fs[BlockFace.Constants.MIN_Z] = h;
            }

            if (f > fs[BlockFace.Constants.MAX_X]) {
                fs[BlockFace.Constants.MAX_X] = f;
            }

            if (g > fs[BlockFace.Constants.MAX_Y]) {
                fs[BlockFace.Constants.MAX_Y] = g;
            }

            if (h > fs[BlockFace.Constants.MAX_Z]) {
                fs[BlockFace.Constants.MAX_Z] = h;
            }
        }

        BlockFace blockFace = BlockFace.byDirection(direction);

        for (int k = 0; k < 4; k++) {
            int l = 7 * k;
            BlockFace.Vertex vertex = blockFace.getVertex(k);
            float m = fs[vertex.x];
            float n = fs[vertex.y];
            float o = fs[vertex.z];
            is[l] = Float.floatToRawIntBits(m);
            is[l + 1] = Float.floatToRawIntBits(n);
            is[l + 2] = Float.floatToRawIntBits(o);

            for (int p = 0; p < 4; p++) {
                int q = 7 * p;
                float r = Float.intBitsToFloat(js[q]);
                float s = Float.intBitsToFloat(js[q + 1]);
                float t = Float.intBitsToFloat(js[q + 2]);
                if (MathHelper.equalsApproximate(m, r) && MathHelper.equalsApproximate(n, s) && MathHelper.equalsApproximate(o, t)) {
                    is[l + 4] = js[q + 4];
                    is[l + 4 + 1] = js[q + 4 + 1];
                }
            }
        }
    }

    private static void setupFixup(ModelRotation modelRotation, Direction direction, FaceBakery.CoordinateFixup coordinateFixup) {
        FIXUPS[calcFixupIndex(modelRotation, direction)] = coordinateFixup;
    }

    private static int calcFixupIndex(ModelRotation modelRotation, Direction direction) {
        return ModelRotation.values().length * direction.ordinal() + modelRotation.ordinal();
    }

    static {
        setupFixup(ModelRotation.X0_Y0, Direction.DOWN, ROTATE_0);
        setupFixup(ModelRotation.X0_Y0, Direction.EAST, ROTATE_0);
        setupFixup(ModelRotation.X0_Y0, Direction.NORTH, ROTATE_0);
        setupFixup(ModelRotation.X0_Y0, Direction.SOUTH, ROTATE_0);
        setupFixup(ModelRotation.X0_Y0, Direction.UP, ROTATE_0);
        setupFixup(ModelRotation.X0_Y0, Direction.WEST, ROTATE_0);
        setupFixup(ModelRotation.X0_Y90, Direction.EAST, ROTATE_0);
        setupFixup(ModelRotation.X0_Y90, Direction.NORTH, ROTATE_0);
        setupFixup(ModelRotation.X0_Y90, Direction.SOUTH, ROTATE_0);
        setupFixup(ModelRotation.X0_Y90, Direction.WEST, ROTATE_0);
        setupFixup(ModelRotation.X0_Y180, Direction.EAST, ROTATE_0);
        setupFixup(ModelRotation.X0_Y180, Direction.NORTH, ROTATE_0);
        setupFixup(ModelRotation.X0_Y180, Direction.SOUTH, ROTATE_0);
        setupFixup(ModelRotation.X0_Y180, Direction.WEST, ROTATE_0);
        setupFixup(ModelRotation.X0_Y270, Direction.EAST, ROTATE_0);
        setupFixup(ModelRotation.X0_Y270, Direction.NORTH, ROTATE_0);
        setupFixup(ModelRotation.X0_Y270, Direction.SOUTH, ROTATE_0);
        setupFixup(ModelRotation.X0_Y270, Direction.WEST, ROTATE_0);
        setupFixup(ModelRotation.X90_Y0, Direction.DOWN, ROTATE_0);
        setupFixup(ModelRotation.X90_Y0, Direction.SOUTH, ROTATE_0);
        setupFixup(ModelRotation.X90_Y90, Direction.DOWN, ROTATE_0);
        setupFixup(ModelRotation.X90_Y180, Direction.DOWN, ROTATE_0);
        setupFixup(ModelRotation.X90_Y180, Direction.NORTH, ROTATE_0);
        setupFixup(ModelRotation.X90_Y270, Direction.DOWN, ROTATE_0);
        setupFixup(ModelRotation.X180_Y0, Direction.DOWN, ROTATE_0);
        setupFixup(ModelRotation.X180_Y0, Direction.UP, ROTATE_0);
        setupFixup(ModelRotation.X270_Y0, Direction.SOUTH, ROTATE_0);
        setupFixup(ModelRotation.X270_Y0, Direction.UP, ROTATE_0);
        setupFixup(ModelRotation.X270_Y90, Direction.UP, ROTATE_0);
        setupFixup(ModelRotation.X270_Y180, Direction.NORTH, ROTATE_0);
        setupFixup(ModelRotation.X270_Y180, Direction.UP, ROTATE_0);
        setupFixup(ModelRotation.X270_Y270, Direction.UP, ROTATE_0);
        setupFixup(ModelRotation.X0_Y270, Direction.UP, ROTATE_90);
        setupFixup(ModelRotation.X0_Y90, Direction.DOWN, ROTATE_90);
        setupFixup(ModelRotation.X90_Y0, Direction.WEST, ROTATE_90);
        setupFixup(ModelRotation.X90_Y90, Direction.WEST, ROTATE_90);
        setupFixup(ModelRotation.X90_Y180, Direction.WEST, ROTATE_90);
        setupFixup(ModelRotation.X90_Y270, Direction.NORTH, ROTATE_90);
        setupFixup(ModelRotation.X90_Y270, Direction.SOUTH, ROTATE_90);
        setupFixup(ModelRotation.X90_Y270, Direction.WEST, ROTATE_90);
        setupFixup(ModelRotation.X180_Y90, Direction.UP, ROTATE_90);
        setupFixup(ModelRotation.X180_Y270, Direction.DOWN, ROTATE_90);
        setupFixup(ModelRotation.X270_Y0, Direction.EAST, ROTATE_90);
        setupFixup(ModelRotation.X270_Y90, Direction.EAST, ROTATE_90);
        setupFixup(ModelRotation.X270_Y90, Direction.NORTH, ROTATE_90);
        setupFixup(ModelRotation.X270_Y90, Direction.SOUTH, ROTATE_90);
        setupFixup(ModelRotation.X270_Y180, Direction.EAST, ROTATE_90);
        setupFixup(ModelRotation.X270_Y270, Direction.EAST, ROTATE_90);
        setupFixup(ModelRotation.X0_Y180, Direction.DOWN, ROTATE_180);
        setupFixup(ModelRotation.X0_Y180, Direction.UP, ROTATE_180);
        setupFixup(ModelRotation.X90_Y0, Direction.NORTH, ROTATE_180);
        setupFixup(ModelRotation.X90_Y0, Direction.UP, ROTATE_180);
        setupFixup(ModelRotation.X90_Y90, Direction.UP, ROTATE_180);
        setupFixup(ModelRotation.X90_Y180, Direction.SOUTH, ROTATE_180);
        setupFixup(ModelRotation.X90_Y180, Direction.UP, ROTATE_180);
        setupFixup(ModelRotation.X90_Y270, Direction.UP, ROTATE_180);
        setupFixup(ModelRotation.X180_Y0, Direction.EAST, ROTATE_180);
        setupFixup(ModelRotation.X180_Y0, Direction.NORTH, ROTATE_180);
        setupFixup(ModelRotation.X180_Y0, Direction.SOUTH, ROTATE_180);
        setupFixup(ModelRotation.X180_Y0, Direction.WEST, ROTATE_180);
        setupFixup(ModelRotation.X180_Y90, Direction.EAST, ROTATE_180);
        setupFixup(ModelRotation.X180_Y90, Direction.NORTH, ROTATE_180);
        setupFixup(ModelRotation.X180_Y90, Direction.SOUTH, ROTATE_180);
        setupFixup(ModelRotation.X180_Y90, Direction.WEST, ROTATE_180);
        setupFixup(ModelRotation.X180_Y180, Direction.DOWN, ROTATE_180);
        setupFixup(ModelRotation.X180_Y180, Direction.EAST, ROTATE_180);
        setupFixup(ModelRotation.X180_Y180, Direction.NORTH, ROTATE_180);
        setupFixup(ModelRotation.X180_Y180, Direction.SOUTH, ROTATE_180);
        setupFixup(ModelRotation.X180_Y180, Direction.UP, ROTATE_180);
        setupFixup(ModelRotation.X180_Y180, Direction.WEST, ROTATE_180);
        setupFixup(ModelRotation.X180_Y270, Direction.EAST, ROTATE_180);
        setupFixup(ModelRotation.X180_Y270, Direction.NORTH, ROTATE_180);
        setupFixup(ModelRotation.X180_Y270, Direction.SOUTH, ROTATE_180);
        setupFixup(ModelRotation.X180_Y270, Direction.WEST, ROTATE_180);
        setupFixup(ModelRotation.X270_Y0, Direction.DOWN, ROTATE_180);
        setupFixup(ModelRotation.X270_Y0, Direction.NORTH, ROTATE_180);
        setupFixup(ModelRotation.X270_Y90, Direction.DOWN, ROTATE_180);
        setupFixup(ModelRotation.X270_Y180, Direction.DOWN, ROTATE_180);
        setupFixup(ModelRotation.X270_Y180, Direction.SOUTH, ROTATE_180);
        setupFixup(ModelRotation.X270_Y270, Direction.DOWN, ROTATE_180);
        setupFixup(ModelRotation.X0_Y90, Direction.UP, ROTATE_270);
        setupFixup(ModelRotation.X0_Y270, Direction.DOWN, ROTATE_270);
        setupFixup(ModelRotation.X90_Y0, Direction.EAST, ROTATE_270);
        setupFixup(ModelRotation.X90_Y90, Direction.EAST, ROTATE_270);
        setupFixup(ModelRotation.X90_Y90, Direction.NORTH, ROTATE_270);
        setupFixup(ModelRotation.X90_Y90, Direction.SOUTH, ROTATE_270);
        setupFixup(ModelRotation.X90_Y180, Direction.EAST, ROTATE_270);
        setupFixup(ModelRotation.X90_Y270, Direction.EAST, ROTATE_270);
        setupFixup(ModelRotation.X270_Y0, Direction.WEST, ROTATE_270);
        setupFixup(ModelRotation.X180_Y90, Direction.DOWN, ROTATE_270);
        setupFixup(ModelRotation.X180_Y270, Direction.UP, ROTATE_270);
        setupFixup(ModelRotation.X270_Y90, Direction.WEST, ROTATE_270);
        setupFixup(ModelRotation.X270_Y180, Direction.WEST, ROTATE_270);
        setupFixup(ModelRotation.X270_Y270, Direction.NORTH, ROTATE_270);
        setupFixup(ModelRotation.X270_Y270, Direction.SOUTH, ROTATE_270);
        setupFixup(ModelRotation.X270_Y270, Direction.WEST, ROTATE_270);
    }

    @Environment(EnvType.CLIENT)
    abstract static class CoordinateFixup {
        private CoordinateFixup() {
        }

        public BlockElementTexture apply(BlockElementTexture blockElementTexture) {
            float f = blockElementTexture.getU(blockElementTexture.reverseIndex(0));
            float g = blockElementTexture.getV(blockElementTexture.reverseIndex(0));
            float h = blockElementTexture.getU(blockElementTexture.reverseIndex(2));
            float i = blockElementTexture.getV(blockElementTexture.reverseIndex(2));
            return this.apply(f, g, h, i);
        }

        abstract BlockElementTexture apply(float f, float g, float h, float i);
    }
}

