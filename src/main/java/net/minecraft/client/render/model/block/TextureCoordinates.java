package net.minecraft.client.render.model.block;

import com.google.gson.JsonArray;
import com.google.gson.JsonParseException;
import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class TextureCoordinates {
    private final float[] u = new float[]{-1.0F, -1.0F, -1.0F, -1.0F};
    private final float[] v = new float[]{-1.0F, -1.0F, -1.0F, -1.0F};
    private Direction facing;
    private final int rotation;

    public TextureCoordinates(JsonArray var1, String var2, int var3) {
        if (var1.size() != 4) {
            throw new JsonParseException("Invalid 'uv' array, expected '4' entries but got " + var1.size() + ".");
        }

        try {
            this.u[0] = this.u[1] = var1.get(0).getAsFloat();
            this.v[0] = this.v[3] = var1.get(1).getAsFloat();
            this.u[2] = this.u[3] = var1.get(2).getAsFloat();
            this.v[1] = this.v[2] = var1.get(3).getAsFloat();
        } catch (NumberFormatException var5) {
            if (this.u[0] == -1.0F) {
                throw new JsonParseException("Invalid parameter for min U, value is not a float.", var5);
            }

            if (this.v[0] == -1.0F) {
                throw new JsonParseException("Invalid parameter for min V, value is not a float.", var5);
            }

            if (this.u[3] == -1.0F) {
                throw new JsonParseException("Invalid parameter for max U, value is not a float.", var5);
            }

            throw new JsonParseException("Invalid parameter for max V, value is not a float.", var5);
        }

        this.facing = Direction.byKey(var2);
        this.rotation = var3 / 90;
        if (this.facing == null) {
            throw new JsonParseException("Invalid texture facing, expected one of [down, up, north, south, west, east] and got " + var2);
        }
    }

    public final float getU(int var1) {
        return this.u[(var1 + this.rotation) % 4];
    }

    public final float getV(int var1) {
        return this.v[(var1 + this.rotation) % 4];
    }

    public final Direction getFacing() {
        return this.facing;
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        }

        if (var1 instanceof TextureCoordinates) {
            TextureCoordinates var2 = (TextureCoordinates)var1;

            for (int var3 = 0; var3 < 4; var3++) {
                if (this.u[var3] != var2.u[var3]) {
                    return false;
                }

                if (this.v[var3] != var2.v[var3]) {
                    return false;
                }
            }

            return this.facing == var2.facing;
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        int var1 = this.u != null ? Arrays.hashCode(this.u) : 0;
        var1 = 31 * var1 + (this.v != null ? Arrays.hashCode(this.v) : 0);
        return 31 * var1 + (this.facing != null ? this.facing.hashCode() : 0);
    }
}

