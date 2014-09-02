package net.minecraft.client.render.model;

import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.Sprite;

@Environment(EnvType.CLIENT)
public class TexturedBakedQuad extends BakedQuad {
    private final Sprite sprite;

    public TexturedBakedQuad(BakedQuad var1, Sprite var2) {
        super(Arrays.copyOf(var1.getVertexData(), var1.getVertexData().length), var1.colorIndex, BakedQuadFactory.decodeDirection(var1.getVertexData()));
        this.sprite = var2;
        this.method_10047();
    }

    private void method_10047() {
        for (int var1 = 0; var1 < 4; var1++) {
            this.method_10046(var1);
        }
    }

    private void method_10046(int var1) {
        int var2 = 7 * var1;
        float var3 = Float.intBitsToFloat(this.vertexData[var2]);
        float var4 = Float.intBitsToFloat(this.vertexData[var2 + 1]);
        float var5 = Float.intBitsToFloat(this.vertexData[var2 + 2]);
        float var6 = 0.0F;
        float var7 = 0.0F;
        switch (this.direction) {
            case DOWN:
                var6 = var3 * 16.0F;
                var7 = (1.0F - var5) * 16.0F;
                break;
            case UP:
                var6 = var3 * 16.0F;
                var7 = var5 * 16.0F;
                break;
            case NORTH:
                var6 = (1.0F - var3) * 16.0F;
                var7 = (1.0F - var4) * 16.0F;
                break;
            case SOUTH:
                var6 = var3 * 16.0F;
                var7 = (1.0F - var4) * 16.0F;
                break;
            case WEST:
                var6 = var5 * 16.0F;
                var7 = (1.0F - var4) * 16.0F;
                break;
            case EAST:
                var6 = (1.0F - var5) * 16.0F;
                var7 = (1.0F - var4) * 16.0F;
        }

        this.vertexData[var2 + 4] = Float.floatToRawIntBits(this.sprite.getFrameU(var6));
        this.vertexData[var2 + 4 + 1] = Float.floatToRawIntBits(this.sprite.getFrameV(var7));
    }
}

