package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.PistonBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.class_830;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class PistonBlock extends Block {
    private final boolean sticky;
    @Environment(EnvType.CLIENT)
    private Texture field_5667;
    @Environment(EnvType.CLIENT)
    private Texture field_5668;
    @Environment(EnvType.CLIENT)
    private Texture field_5669;

    public PistonBlock(int var1, boolean var2) {
        super(var1, Material.PISTON);
        this.sticky = var2;
        this.setBlockSoundGroup(STONE_SOUND_GROUP);
        this.setStrength(0.5F);
        this.setItemGroup(ItemGroup.REDSTONE);
    }

    @Environment(EnvType.CLIENT)
    public Texture method_4843() {
        return this.field_5669;
    }

    @Environment(EnvType.CLIENT)
    public void method_4841(float var1, float var2, float var3, float var4, float var5, float var6) {
        this.setBoundingBox(var1, var2, var3, var4, var5, var6);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        int var3 = getFacing(var2);
        if (var3 > 5) {
            return this.field_5669;
        } else if (var1 == var3) {
            return !method_558(var2)
                    && !(this.boundingBoxMinX > 0.0)
                    && !(this.boundingBoxMinY > 0.0)
                    && !(this.boundingBoxMinZ > 0.0)
                    && !(this.boundingBoxMaxX < 1.0)
                    && !(this.boundingBoxMaxY < 1.0)
                    && !(this.boundingBoxMaxZ < 1.0)
                ? this.field_5669
                : this.field_5667;
        } else {
            return var1 == class_830.field_3061[var3] ? this.field_5668 : this.side;
        }
    }

    @Environment(EnvType.CLIENT)
    public static Texture method_4842(String var0) {
        if (var0 == "piston_side") {
            return Block.PISTON.side;
        } else if (var0 == "piston_top_normal") {
            return Block.PISTON.field_5669;
        } else if (var0 == "piston_top_sticky") {
            return Block.STICKY_PISTON.field_5669;
        } else {
            return var0 == "piston_inner" ? Block.PISTON.field_5667 : null;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.side = var1.registerTexture("piston_side");
        this.field_5669 = var1.registerTexture(this.sticky ? "piston_top_sticky" : "piston_top_normal");
        this.field_5667 = var1.registerTexture("piston_inner");
        this.field_5668 = var1.registerTexture("piston_bottom");
    }

    @Override
    public int getBlockType() {
        return 16;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        return false;
    }

    @Override
    public void onBreak(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
        int var7 = method_555(var1, var2, var3, var4, var5);
        var1.method_4718(var2, var3, var4, var7, 2);
        if (!var1.isClient) {
            this.method_561(var1, var2, var3, var4);
        }
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        if (!var1.isClient) {
            this.method_561(var1, var2, var3, var4);
        }
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        if (!var1.isClient && var1.getBlockEntity(var2, var3, var4) == null) {
            this.method_561(var1, var2, var3, var4);
        }
    }

    private void method_561(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        int var6 = getFacing(var5);
        if (var6 != 7) {
            boolean var7 = this.method_557(var1, var2, var3, var4, var6);
            if (var7 && !method_558(var5)) {
                if (method_559(var1, var2, var3, var4, var6)) {
                    var1.method_3654(var2, var3, var4, this.id, 0, var6);
                }
            } else if (!var7 && method_558(var5)) {
                var1.method_4718(var2, var3, var4, var6, 2);
                var1.method_3654(var2, var3, var4, this.id, 1, var6);
            }
        }
    }

    private boolean method_557(World var1, int var2, int var3, int var4, int var5) {
        if (var5 != 0 && var1.isFacePowered(var2, var3 - 1, var4, 0)) {
            return true;
        } else if (var5 != 1 && var1.isFacePowered(var2, var3 + 1, var4, 1)) {
            return true;
        } else if (var5 != 2 && var1.isFacePowered(var2, var3, var4 - 1, 2)) {
            return true;
        } else if (var5 != 3 && var1.isFacePowered(var2, var3, var4 + 1, 3)) {
            return true;
        } else if (var5 != 5 && var1.isFacePowered(var2 + 1, var3, var4, 5)) {
            return true;
        } else if (var5 != 4 && var1.isFacePowered(var2 - 1, var3, var4, 4)) {
            return true;
        } else if (var1.isFacePowered(var2, var3, var4, 0)) {
            return true;
        } else if (var1.isFacePowered(var2, var3 + 2, var4, 1)) {
            return true;
        } else if (var1.isFacePowered(var2, var3 + 1, var4 - 1, 2)) {
            return true;
        } else if (var1.isFacePowered(var2, var3 + 1, var4 + 1, 3)) {
            return true;
        } else {
            return var1.isFacePowered(var2 - 1, var3 + 1, var4, 4) ? true : var1.isFacePowered(var2 + 1, var3 + 1, var4, 5);
        }
    }

    @Override
    public boolean method_435(World var1, int var2, int var3, int var4, int var5, int var6) {
        if (!var1.isClient) {
            boolean var7 = this.method_557(var1, var2, var3, var4, var6);
            if (var7 && var5 == 1) {
                var1.method_4718(var2, var3, var4, var6 | 8, 2);
                return false;
            }

            if (!var7 && var5 == 0) {
                return false;
            }
        }

        if (var5 == 0) {
            if (!this.method_560(var1, var2, var3, var4, var6)) {
                return false;
            }

            var1.method_4718(var2, var3, var4, var6 | 8, 2);
            var1.playSound(var2 + 0.5, var3 + 0.5, var4 + 0.5, "tile.piston.out", 0.5F, var1.random.nextFloat() * 0.25F + 0.6F);
        } else if (var5 == 1) {
            BlockEntity var16 = var1.getBlockEntity(var2 + class_830.field_3062[var6], var3 + class_830.field_3063[var6], var4 + class_830.field_3064[var6]);
            if (var16 instanceof PistonBlockEntity) {
                ((PistonBlockEntity)var16).finish();
            }

            var1.method_4721(var2, var3, var4, Block.PISTON_EXTENSION.id, var6, 3);
            var1.method_3603(var2, var3, var4, PistonExtensionBlock.method_566(this.id, var6, var6, false, true));
            if (this.sticky) {
                int var8 = var2 + class_830.field_3062[var6] * 2;
                int var9 = var3 + class_830.field_3063[var6] * 2;
                int var10 = var4 + class_830.field_3064[var6] * 2;
                int var11 = var1.getBlock(var8, var9, var10);
                int var12 = var1.getBlockData(var8, var9, var10);
                boolean var13 = false;
                if (var11 == Block.PISTON_EXTENSION.id) {
                    BlockEntity var14 = var1.getBlockEntity(var8, var9, var10);
                    if (var14 instanceof PistonBlockEntity) {
                        PistonBlockEntity var15 = (PistonBlockEntity)var14;
                        if (var15.method_574() == var6 && var15.isExtending()) {
                            var15.finish();
                            var11 = var15.method_569();
                            var12 = var15.getDataValue();
                            var13 = true;
                        }
                    }
                }

                if (var13
                    || var11 <= 0
                    || !method_554(var11, var1, var8, var9, var10, false)
                    || Block.BLOCKS[var11].getPistonInteractionType() != 0 && var11 != Block.PISTON.id && var11 != Block.STICKY_PISTON.id) {
                    if (!var13) {
                        var1.method_4722(var2 + class_830.field_3062[var6], var3 + class_830.field_3063[var6], var4 + class_830.field_3064[var6]);
                    }
                } else {
                    var2 += class_830.field_3062[var6];
                    var3 += class_830.field_3063[var6];
                    var4 += class_830.field_3064[var6];
                    var1.method_4721(var2, var3, var4, Block.PISTON_EXTENSION.id, var12, 3);
                    var1.method_3603(var2, var3, var4, PistonExtensionBlock.method_566(var11, var12, var6, false, false));
                    var1.method_4722(var8, var9, var10);
                }
            } else {
                var1.method_4722(var2 + class_830.field_3062[var6], var3 + class_830.field_3063[var6], var4 + class_830.field_3064[var6]);
            }

            var1.playSound(var2 + 0.5, var3 + 0.5, var4 + 0.5, "tile.piston.in", 0.5F, var1.random.nextFloat() * 0.15F + 0.6F);
        }

        return true;
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        if (method_558(var5)) {
            float var6 = 0.25F;
            switch (getFacing(var5)) {
                case 0:
                    this.setBoundingBox(0.0F, 0.25F, 0.0F, 1.0F, 1.0F, 1.0F);
                    break;
                case 1:
                    this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.75F, 1.0F);
                    break;
                case 2:
                    this.setBoundingBox(0.0F, 0.0F, 0.25F, 1.0F, 1.0F, 1.0F);
                    break;
                case 3:
                    this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.75F);
                    break;
                case 4:
                    this.setBoundingBox(0.25F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                    break;
                case 5:
                    this.setBoundingBox(0.0F, 0.0F, 0.0F, 0.75F, 1.0F, 1.0F);
            }
        } else {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    @Override
    public void setBlockItemBounds() {
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void appendCollisionBoxes(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        this.onRender(var1, var2, var3, var4);
        return super.getBoundingBox(var1, var2, var3, var4);
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    public static int getFacing(int var0) {
        return var0 & 7;
    }

    public static boolean method_558(int var0) {
        return (var0 & 8) != 0;
    }

    public static int method_555(World var0, int var1, int var2, int var3, LivingEntity var4) {
        if (MathHelper.abs((float)var4.x - var1) < 2.0F && MathHelper.abs((float)var4.z - var3) < 2.0F) {
            double var5 = var4.y + 1.82 - var4.heightOffset;
            if (var5 - var2 > 2.0) {
                return 1;
            }

            if (var2 - var5 > 0.0) {
                return 0;
            }
        }

        int var7 = MathHelper.floor(var4.yaw * 4.0F / 360.0F + 0.5) & 3;
        if (var7 == 0) {
            return 2;
        } else if (var7 == 1) {
            return 5;
        } else if (var7 == 2) {
            return 3;
        } else {
            return var7 == 3 ? 4 : 0;
        }
    }

    private static boolean method_554(int var0, World var1, int var2, int var3, int var4, boolean var5) {
        if (var0 == Block.OBSIDIAN.id) {
            return false;
        }

        if (var0 != Block.PISTON.id && var0 != Block.STICKY_PISTON.id) {
            if (Block.BLOCKS[var0].getHardness(var1, var2, var3, var4) == -1.0F) {
                return false;
            }

            if (Block.BLOCKS[var0].getPistonInteractionType() == 2) {
                return false;
            }

            if (Block.BLOCKS[var0].getPistonInteractionType() == 1) {
                if (!var5) {
                    return false;
                }

                return true;
            }
        } else if (method_558(var1.getBlockData(var2, var3, var4))) {
            return false;
        }

        return !(Block.BLOCKS[var0] instanceof BlockEntityProvider);
    }

    private static boolean method_559(World var0, int var1, int var2, int var3, int var4) {
        int var5 = var1 + class_830.field_3062[var4];
        int var6 = var2 + class_830.field_3063[var4];
        int var7 = var3 + class_830.field_3064[var4];

        for (int var8 = 0; var8 < 13; var8++) {
            if (var6 <= 0 || var6 >= 255) {
                return false;
            }

            int var9 = var0.getBlock(var5, var6, var7);
            if (var9 != 0) {
                if (!method_554(var9, var0, var5, var6, var7, true)) {
                    return false;
                }

                if (Block.BLOCKS[var9].getPistonInteractionType() != 1) {
                    if (var8 == 12) {
                        return false;
                    }

                    var5 += class_830.field_3062[var4];
                    var6 += class_830.field_3063[var4];
                    var7 += class_830.field_3064[var4];
                    continue;
                }
            }
            break;
        }

        return true;
    }

    private boolean method_560(World var1, int var2, int var3, int var4, int var5) {
        int var6 = var2 + class_830.field_3062[var5];
        int var7 = var3 + class_830.field_3063[var5];
        int var8 = var4 + class_830.field_3064[var5];
        int var9 = 0;

        while (var9 < 13) {
            if (var7 <= 0 || var7 >= 255) {
                return false;
            }

            int var10 = var1.getBlock(var6, var7, var8);
            if (var10 == 0) {
                break;
            }

            if (!method_554(var10, var1, var6, var7, var8, true)) {
                return false;
            }

            if (Block.BLOCKS[var10].getPistonInteractionType() != 1) {
                if (var9 == 12) {
                    return false;
                }

                var6 += class_830.field_3062[var5];
                var7 += class_830.field_3063[var5];
                var8 += class_830.field_3064[var5];
                var9++;
            } else {
                Block.BLOCKS[var10].canStayPlaced(var1, var6, var7, var8, var1.getBlockData(var6, var7, var8), 0);
                var1.method_4722(var6, var7, var8);
                break;
            }
        }

        var9 = var6;
        int var23 = var7;
        int var11 = var8;
        int var12 = 0;
        int[] var13 = new int[13];

        while (var6 != var2 || var7 != var3 || var8 != var4) {
            int var14 = var6 - class_830.field_3062[var5];
            int var15 = var7 - class_830.field_3063[var5];
            int var16 = var8 - class_830.field_3064[var5];
            int var17 = var1.getBlock(var14, var15, var16);
            int var18 = var1.getBlockData(var14, var15, var16);
            if (var17 == this.id && var14 == var2 && var15 == var3 && var16 == var4) {
                var1.method_4721(var6, var7, var8, Block.PISTON_EXTENSION.id, var5 | (this.sticky ? 8 : 0), 4);
                var1.method_3603(var6, var7, var8, PistonExtensionBlock.method_566(Block.PISTON_HEAD.id, var5 | (this.sticky ? 8 : 0), var5, true, false));
            } else {
                var1.method_4721(var6, var7, var8, Block.PISTON_EXTENSION.id, var18, 4);
                var1.method_3603(var6, var7, var8, PistonExtensionBlock.method_566(var17, var18, var5, true, false));
            }

            var13[var12++] = var17;
            var6 = var14;
            var7 = var15;
            var8 = var16;
        }

        var6 = var9;
        var7 = var23;
        var8 = var11;
        var12 = 0;

        while (var6 != var2 || var7 != var3 || var8 != var4) {
            int var25 = var6 - class_830.field_3062[var5];
            int var26 = var7 - class_830.field_3063[var5];
            int var27 = var8 - class_830.field_3064[var5];
            var1.updateNeighbors(var25, var26, var27, var13[var12++]);
            var6 = var25;
            var7 = var26;
            var8 = var27;
        }

        return true;
    }
}

