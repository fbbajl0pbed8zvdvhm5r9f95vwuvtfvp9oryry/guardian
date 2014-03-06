package net.minecraft.client.render.model.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BlockElementFace {
    private TextureCoordinates uv;
    private boolean cull;
    private boolean tint;
    private boolean overlay;
    private boolean tintOverlay;

    public BlockElementFace(TextureCoordinates var1, boolean var2, boolean var3, boolean var4, boolean var5) {
        this.uv = var1;
        this.tint = var2;
        this.overlay = var3;
        this.tintOverlay = var4;
        this.cull = var5;
    }

    public TextureCoordinates getUv() {
        return this.uv;
    }

    public boolean getCull() {
        return this.cull;
    }

    public boolean getTint() {
        return this.tint;
    }

    public boolean getOverlay() {
        return this.overlay;
    }

    public boolean getTintOverlay() {
        return this.tintOverlay;
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        }

        if (var1 != null && this.getClass() == var1.getClass()) {
            BlockElementFace var2 = (BlockElementFace)var1;
            if (this.cull != var2.cull) {
                return false;
            } else if (this.overlay != var2.overlay) {
                return false;
            } else if (this.tint != var2.tint) {
                return false;
            } else {
                return this.tintOverlay != var2.tintOverlay ? false : this.uv.equals(var2.uv);
            }
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        int var1 = this.uv.hashCode();
        var1 = 31 * var1 + (this.cull ? 1 : 0);
        var1 = 31 * var1 + (this.tint ? 1 : 0);
        var1 = 31 * var1 + (this.overlay ? 1 : 0);
        return 31 * var1 + (this.tintOverlay ? 1 : 0);
    }
}

