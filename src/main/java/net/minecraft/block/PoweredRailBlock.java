package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.world.World;

public class PoweredRailBlock extends AbstractRailBlock {
    @Environment(EnvType.CLIENT)
    protected Sprite sprite;

    protected PoweredRailBlock(int var1) {
        super(var1, true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        return (var2 & 8) == 0 ? this.sprite : this.sprite;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        super.registerSprites(var1);
        this.sprite = var1.registerSprite(this.getSpriteName() + "_powered");
    }

    protected boolean isPoweredByConnectedRails(World var1, int var2, int var3, int var4, int var5, boolean var6, int var7) {
        if (var7 >= 8) {
            return false;
        }

        int var8 = var5 & 7;
        boolean var9 = true;
        switch (var8) {
            case 0:
                if (var6) {
                    var4++;
                } else {
                    var4--;
                }
                break;
            case 1:
                if (var6) {
                    var2--;
                } else {
                    var2++;
                }
                break;
            case 2:
                if (var6) {
                    var2--;
                } else {
                    var2++;
                    var3++;
                    var9 = false;
                }

                var8 = 1;
                break;
            case 3:
                if (var6) {
                    var2--;
                    var3++;
                    var9 = false;
                } else {
                    var2++;
                }

                var8 = 1;
                break;
            case 4:
                if (var6) {
                    var4++;
                } else {
                    var4--;
                    var3++;
                    var9 = false;
                }

                var8 = 0;
                break;
            case 5:
                if (var6) {
                    var4++;
                    var3++;
                    var9 = false;
                } else {
                    var4--;
                }

                var8 = 0;
        }

        return this.isPoweredByRail(var1, var2, var3, var4, var6, var7, var8)
            ? true
            : var9 && this.isPoweredByRail(var1, var2, var3 - 1, var4, var6, var7, var8);
    }

    protected boolean isPoweredByRail(World var1, int var2, int var3, int var4, boolean var5, int var6, int var7) {
        int var8 = var1.getBlock(var2, var3, var4);
        if (var8 == this.id) {
            int var9 = var1.getBlockMetadata(var2, var3, var4);
            int var10 = var9 & 7;
            if (var7 == 1 && (var10 == 0 || var10 == 4 || var10 == 5)) {
                return false;
            }

            if (var7 == 0 && (var10 == 1 || var10 == 2 || var10 == 3)) {
                return false;
            }

            if ((var9 & 8) != 0) {
                if (var1.hasNeighborSignal(var2, var3, var4)) {
                    return true;
                }

                return this.isPoweredByConnectedRails(var1, var2, var3, var4, var9, var5, var6 + 1);
            }
        }

        return false;
    }

    @Override
    protected void updateState(World var1, int var2, int var3, int var4, int var5, int var6, int var7) {
        boolean var8 = var1.hasNeighborSignal(var2, var3, var4);
        var8 = var8
            || this.isPoweredByConnectedRails(var1, var2, var3, var4, var5, true, 0)
            || this.isPoweredByConnectedRails(var1, var2, var3, var4, var5, false, 0);
        boolean var9 = false;
        if (var8 && (var5 & 8) == 0) {
            var1.setBlockMetadata(var2, var3, var4, var6 | 8, 3);
            var9 = true;
        } else if (!var8 && (var5 & 8) != 0) {
            var1.setBlockMetadata(var2, var3, var4, var6, 3);
            var9 = true;
        }

        if (var9) {
            var1.updateNeighbors(var2, var3 - 1, var4, this.id);
            if (var6 == 2 || var6 == 3 || var6 == 4 || var6 == 5) {
                var1.updateNeighbors(var2, var3 + 1, var4, this.id);
            }
        }
    }
}

