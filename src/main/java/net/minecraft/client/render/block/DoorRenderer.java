package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class DoorRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        Tesselator var3 = Tesselator.INSTANCE;
        int var4 = this.world.getBlockMetadata(var2);
        if ((var4 & 8) != 0) {
            if (this.world.getBlock(var2.down()) != var1) {
                return false;
            }
        } else if (this.world.getBlock(var2.up()) != var1) {
            return false;
        }

        float var5 = 0.5F;
        float var6 = 1.0F;
        float var7 = 0.8F;
        float var8 = 0.6F;
        int var9 = var1.getLightColor(this.world, var2);
        var3.brightness(this.minY > 0.0 ? var9 : var1.getLightColor(this.world, var2.down()));
        var3.color(var5, var5, var5);
        this.tesselateBottomFace(var1, var2, this.getSprite(var1, this.world, var2, Direction.DOWN));
        var3.brightness(this.maxY < 1.0 ? var9 : var1.getLightColor(this.world, var2.up()));
        var3.color(var6, var6, var6);
        this.tesselateTopFace(var1, var2, this.getSprite(var1, this.world, var2, Direction.UP));
        var3.brightness(this.minZ > 0.0 ? var9 : var1.getLightColor(this.world, var2.north()));
        var3.color(var7, var7, var7);
        Sprite var10 = this.getSprite(var1, this.world, var2, Direction.NORTH);
        this.tesselateNorthFace(var1, var2, var10);
        this.renderFlipped = false;
        var3.brightness(this.maxZ < 1.0 ? var9 : var1.getLightColor(this.world, var2.south()));
        var3.color(var7, var7, var7);
        var10 = this.getSprite(var1, this.world, var2, Direction.SOUTH);
        this.tesselateSouthFace(var1, var2, var10);
        this.renderFlipped = false;
        var3.brightness(this.minX > 0.0 ? var9 : var1.getLightColor(this.world, var2.west()));
        var3.color(var8, var8, var8);
        var10 = this.getSprite(var1, this.world, var2, Direction.WEST);
        this.tesselateWestFace(var1, var2, var10);
        this.renderFlipped = false;
        var3.brightness(this.maxX < 1.0 ? var9 : var1.getLightColor(this.world, var2.east()));
        var3.color(var8, var8, var8);
        var10 = this.getSprite(var1, this.world, var2, Direction.EAST);
        this.tesselateEastFace(var1, var2, var10);
        this.renderFlipped = false;
        return true;
    }
}

