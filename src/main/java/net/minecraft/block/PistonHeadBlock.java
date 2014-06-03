package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.class_830;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class PistonHeadBlock extends Block {
    @Environment(EnvType.CLIENT)
    private Texture field_5670;

    public PistonHeadBlock() {
        super(Material.PISTON);
        this.setBlockSoundGroup(STONE_SOUND_GROUP);
        this.setStrength(0.5F);
    }

    @Environment(EnvType.CLIENT)
    public void method_4844(Texture var1) {
        this.field_5670 = var1;
    }

    @Environment(EnvType.CLIENT)
    public void method_565() {
        this.field_5670 = null;
    }

    @Override
    public void method_412(World var1, int var2, int var3, int var4, int var5, PlayerEntity var6) {
        if (var6.abilities.creativeMode) {
            int var7 = method_6530(var5);
            Block var8 = var1.getBlock(var2 - class_830.field_3062[var7], var3 - class_830.field_3063[var7], var4 - class_830.field_3064[var7]);
            if (var8 == Blocks.PISTON || var8 == Blocks.STICKY_PISTON) {
                var1.method_4722(var2 - class_830.field_3062[var7], var3 - class_830.field_3063[var7], var4 - class_830.field_3064[var7]);
            }
        }

        super.method_412(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public void method_411(World var1, int var2, int var3, int var4, Block var5, int var6) {
        super.method_411(var1, var2, var3, var4, var5, var6);
        int var7 = class_830.field_3061[method_6530(var6)];
        var2 += class_830.field_3062[var7];
        var3 += class_830.field_3063[var7];
        var4 += class_830.field_3064[var7];
        Block var8 = var1.getBlock(var2, var3, var4);
        if (var8 == Blocks.PISTON || var8 == Blocks.STICKY_PISTON) {
            var6 = var1.getBlockData(var2, var3, var4);
            if (PistonBlock.method_558(var6)) {
                var8.canStayPlaced(var1, var2, var3, var4, var6, 0);
                var1.method_4722(var2, var3, var4);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        int var3 = method_6530(var2);
        if (var1 == var3) {
            if (this.field_5670 != null) {
                return this.field_5670;
            } else {
                return (var2 & 8) != 0 ? PistonBlock.method_4842("piston_top_sticky") : PistonBlock.method_4842("piston_top_normal");
            }
        } else {
            return var3 < 6 && var1 == class_830.field_3061[var3] ? PistonBlock.method_4842("piston_top_normal") : PistonBlock.method_4842("piston_side");
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
    }

    @Override
    public int getBlockType() {
        return 17;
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
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        return false;
    }

    @Override
    public boolean method_428(World var1, int var2, int var3, int var4, int var5) {
        return false;
    }

    @Override
    public int getDropCount(Random var1) {
        return 0;
    }

    @Override
    public void appendCollisionBoxes(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
        int var8 = var1.getBlockData(var2, var3, var4);
        float var9 = 0.25F;
        float var10 = 0.375F;
        float var11 = 0.625F;
        float var12 = 0.25F;
        float var13 = 0.75F;
        switch (method_6530(var8)) {
            case 0:
                this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.25F, 1.0F);
                super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
                this.setBoundingBox(0.375F, 0.25F, 0.375F, 0.625F, 1.0F, 0.625F);
                super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
                break;
            case 1:
                this.setBoundingBox(0.0F, 0.75F, 0.0F, 1.0F, 1.0F, 1.0F);
                super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
                this.setBoundingBox(0.375F, 0.0F, 0.375F, 0.625F, 0.75F, 0.625F);
                super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
                break;
            case 2:
                this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.25F);
                super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
                this.setBoundingBox(0.25F, 0.375F, 0.25F, 0.75F, 0.625F, 1.0F);
                super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
                break;
            case 3:
                this.setBoundingBox(0.0F, 0.0F, 0.75F, 1.0F, 1.0F, 1.0F);
                super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
                this.setBoundingBox(0.25F, 0.375F, 0.0F, 0.75F, 0.625F, 0.75F);
                super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
                break;
            case 4:
                this.setBoundingBox(0.0F, 0.0F, 0.0F, 0.25F, 1.0F, 1.0F);
                super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
                this.setBoundingBox(0.375F, 0.25F, 0.25F, 0.625F, 0.75F, 1.0F);
                super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
                break;
            case 5:
                this.setBoundingBox(0.75F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
                this.setBoundingBox(0.0F, 0.375F, 0.25F, 0.75F, 0.625F, 0.75F);
                super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
        }

        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        float var6 = 0.25F;
        switch (method_6530(var5)) {
            case 0:
                this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.25F, 1.0F);
                break;
            case 1:
                this.setBoundingBox(0.0F, 0.75F, 0.0F, 1.0F, 1.0F, 1.0F);
                break;
            case 2:
                this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.25F);
                break;
            case 3:
                this.setBoundingBox(0.0F, 0.0F, 0.75F, 1.0F, 1.0F, 1.0F);
                break;
            case 4:
                this.setBoundingBox(0.0F, 0.0F, 0.0F, 0.25F, 1.0F, 1.0F);
                break;
            case 5:
                this.setBoundingBox(0.75F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, Block var5) {
        int var6 = method_6530(var1.getBlockData(var2, var3, var4));
        Block var7 = var1.getBlock(var2 - class_830.field_3062[var6], var3 - class_830.field_3063[var6], var4 - class_830.field_3064[var6]);
        if (var7 != Blocks.PISTON && var7 != Blocks.STICKY_PISTON) {
            var1.method_4722(var2, var3, var4);
        } else {
            var7.onNeighborUpdate(var1, var2 - class_830.field_3062[var6], var3 - class_830.field_3063[var6], var4 - class_830.field_3064[var6], var5);
        }
    }

    public static int method_6530(int var0) {
        return MathHelper.clamp(var0 & 7, 0, class_830.field_3062.length - 1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item method_407(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        return (var5 & 8) != 0 ? Item.fromBlock(Blocks.STICKY_PISTON) : Item.fromBlock(Blocks.PISTON);
    }
}

