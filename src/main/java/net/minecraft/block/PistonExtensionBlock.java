package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.PistonBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.class_830;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class PistonExtensionBlock extends BlockWithEntity {
    public PistonExtensionBlock() {
        super(Material.PISTON);
        this.setStrength(-1.0F);
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return null;
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
    }

    @Override
    public void method_411(World var1, int var2, int var3, int var4, Block var5, int var6) {
        BlockEntity var7 = var1.getBlockEntity(var2, var3, var4);
        if (var7 instanceof PistonBlockEntity) {
            ((PistonBlockEntity)var7).finish();
        } else {
            super.method_411(var1, var2, var3, var4, var5, var6);
        }
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        return false;
    }

    @Override
    public boolean method_428(World var1, int var2, int var3, int var4, int var5) {
        return false;
    }

    @Override
    public int getBlockType() {
        return -1;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (!var1.isClient && var1.getBlockEntity(var2, var3, var4) == null) {
            var1.method_4722(var2, var3, var4);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        return null;
    }

    @Override
    public void method_410(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        if (!var1.isClient) {
            PistonBlockEntity var8 = this.method_568(var1, var2, var3, var4);
            if (var8 != null) {
                var8.method_569().canStayPlaced(var1, var2, var3, var4, var8.getDataValue(), 0);
            }
        }
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, Block var5) {
        if (!var1.isClient) {
            var1.getBlockEntity(var2, var3, var4);
        }
    }

    public static BlockEntity method_566(Block var0, int var1, int var2, boolean var3, boolean var4) {
        return new PistonBlockEntity(var0, var1, var2, var3, var4);
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        PistonBlockEntity var5 = this.method_568(var1, var2, var3, var4);
        if (var5 == null) {
            return null;
        }

        float var6 = var5.getAmountExtended(0.0F);
        if (var5.isExtending()) {
            var6 = 1.0F - var6;
        }

        return this.method_567(var1, var2, var3, var4, var5.method_569(), var6, var5.method_574());
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        PistonBlockEntity var5 = this.method_568(var1, var2, var3, var4);
        if (var5 != null) {
            Block var6 = var5.method_569();
            if (var6 == this || var6.getMaterial() == Material.AIR) {
                return;
            }

            var6.onRender(var1, var2, var3, var4);
            float var7 = var5.getAmountExtended(0.0F);
            if (var5.isExtending()) {
                var7 = 1.0F - var7;
            }

            int var8 = var5.method_574();
            this.boundingBoxMinX = var6.getMinX() - class_830.field_3062[var8] * var7;
            this.boundingBoxMinY = var6.getMinY() - class_830.field_3063[var8] * var7;
            this.boundingBoxMinZ = var6.getMinZ() - class_830.field_3064[var8] * var7;
            this.boundingBoxMaxX = var6.getMaxX() - class_830.field_3062[var8] * var7;
            this.boundingBoxMaxY = var6.getMaxY() - class_830.field_3063[var8] * var7;
            this.boundingBoxMaxZ = var6.getMaxZ() - class_830.field_3064[var8] * var7;
        }
    }

    public Box method_567(World var1, int var2, int var3, int var4, Block var5, float var6, int var7) {
        if (var5 != this && var5.getMaterial() != Material.AIR) {
            Box var8 = var5.getBoundingBox(var1, var2, var3, var4);
            if (var8 == null) {
                return null;
            }

            if (class_830.field_3062[var7] < 0) {
                var8.minX = var8.minX - class_830.field_3062[var7] * var6;
            } else {
                var8.maxX = var8.maxX - class_830.field_3062[var7] * var6;
            }

            if (class_830.field_3063[var7] < 0) {
                var8.minY = var8.minY - class_830.field_3063[var7] * var6;
            } else {
                var8.maxY = var8.maxY - class_830.field_3063[var7] * var6;
            }

            if (class_830.field_3064[var7] < 0) {
                var8.minZ = var8.minZ - class_830.field_3064[var7] * var6;
            } else {
                var8.maxZ = var8.maxZ - class_830.field_3064[var7] * var6;
            }

            return var8;
        } else {
            return null;
        }
    }

    private PistonBlockEntity method_568(BlockView var1, int var2, int var3, int var4) {
        BlockEntity var5 = var1.getBlockEntity(var2, var3, var4);
        return var5 instanceof PistonBlockEntity ? (PistonBlockEntity)var5 : null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item method_407(World var1, int var2, int var3, int var4) {
        return Item.byRawId(0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.side = var1.registerTexture("piston_top_normal");
    }
}

