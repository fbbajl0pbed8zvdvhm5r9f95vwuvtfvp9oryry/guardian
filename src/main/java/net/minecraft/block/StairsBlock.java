package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.explosion.Explosion;

public class StairsBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "inventory",
        "east",
        "west",
        "south",
        "north",
        "outer_corner_east",
        "outer_corner_west",
        "outer_corner_south",
        "outer_corner_north",
        "outer_corner_alt_east",
        "outer_corner_alt_west",
        "outer_corner_alt_south",
        "outer_corner_alt_north",
        "inner_corner_east",
        "inner_corner_west",
        "inner_corner_south",
        "inner_corner_north",
        "inner_corner_alt_east",
        "inner_corner_alt_west",
        "inner_corner_alt_south",
        "inner_corner_alt_north",
        "upper_east",
        "upper_west",
        "upper_south",
        "upper_north",
        "outer_corner_upper_east",
        "outer_corner_upper_west",
        "outer_corner_upper_south",
        "outer_corner_upper_north",
        "outer_corner_alt_upper_east",
        "outer_corner_alt_upper_west",
        "outer_corner_alt_upper_south",
        "outer_corner_alt_upper_north",
        "inner_corner_upper_east",
        "inner_corner_upper_west",
        "inner_corner_upper_south",
        "inner_corner_upper_north",
        "inner_corner_alt_upper_east",
        "inner_corner_alt_upper_west",
        "inner_corner_alt_upper_south",
        "inner_corner_alt_upper_north"
    );
    private static final int[][] ROTATIONS = new int[][]{{2, 6}, {3, 7}, {2, 3}, {6, 7}, {0, 4}, {1, 5}, {0, 1}, {4, 5}};
    public static final DirectionProperty FACING = DirectionProperty.of("facing", new StairsBlock__67980833());
    public static final EnumProperty HALF = EnumProperty.of("half", StairsBlock__Half.class);
    public static final EnumProperty SHAPE = EnumProperty.of("shape", StairsBlock__Shape.class);
    private final Block baseBlock;
    private final int type;
    private boolean isCorner;
    private int stairType;

    protected StairsBlock(Block var1, int var2) {
        super(var1.material);
        this.baseBlock = var1;
        this.type = var2;
        this.setStrength(var1.miningTime);
        this.setBlastResistance(var1.blastResistance / 3.0F);
        this.setSounds(var1.sounds);
        this.setOpacity(255);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        if (this.isCorner) {
            this.setShape(
                0.5F * (this.stairType % 2),
                0.5F * (this.stairType / 2 % 2),
                0.5F * (this.stairType / 4 % 2),
                0.5F + 0.5F * (this.stairType % 2),
                0.5F + 0.5F * (this.stairType / 2 % 2),
                0.5F + 0.5F * (this.stairType / 4 % 2)
            );
        } else {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    public void setBaseShapeForCollisions(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        if ((var3 & 4) != 0) {
            this.setShape(0.0F, 0.5F, 0.0F, 1.0F, 1.0F, 1.0F);
        } else {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
        }
    }

    public static boolean isStair(Block var0) {
        return var0 instanceof StairsBlock;
    }

    public static boolean isStairSameHalfSameFacing(WorldView var0, BlockPos var1, int var2) {
        Block var3 = var0.getBlock(var1);
        return isStair(var3) && var0.getBlockMetadata(var1) == var2;
    }

    @Environment(EnvType.CLIENT)
    public int getMetadataForOuterStair(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        int var4 = var3 & 3;
        if (var4 == 0) {
            Block var5 = var1.getBlock(var2.east());
            int var6 = var1.getBlockMetadata(var2.east());
            if (isStair(var5) && (var3 & 4) == (var6 & 4)) {
                int var7 = var6 & 3;
                if (var7 == 3 && !isStairSameHalfSameFacing(var1, var2.south(), var3)) {
                    return (var3 & 4) != 0 ? 1 : 2;
                }

                if (var7 == 2 && !isStairSameHalfSameFacing(var1, var2.north(), var3)) {
                    return (var3 & 4) != 0 ? 2 : 1;
                }
            }
        } else if (var4 == 1) {
            Block var8 = var1.getBlock(var2.west());
            int var11 = var1.getBlockMetadata(var2.west());
            if (isStair(var8) && (var3 & 4) == (var11 & 4)) {
                int var14 = var11 & 3;
                if (var14 == 3 && !isStairSameHalfSameFacing(var1, var2.south(), var3)) {
                    return (var3 & 4) != 0 ? 2 : 1;
                }

                if (var14 == 2 && !isStairSameHalfSameFacing(var1, var2.north(), var3)) {
                    return (var3 & 4) != 0 ? 1 : 2;
                }
            }
        } else if (var4 == 2) {
            Block var9 = var1.getBlock(var2.south());
            int var12 = var1.getBlockMetadata(var2.south());
            if (isStair(var9) && (var3 & 4) == (var12 & 4)) {
                int var15 = var12 & 3;
                if (var15 == 1 && !isStairSameHalfSameFacing(var1, var2.east(), var3)) {
                    return (var3 & 4) != 0 ? 2 : 1;
                }

                if (var15 == 0 && !isStairSameHalfSameFacing(var1, var2.west(), var3)) {
                    return (var3 & 4) != 0 ? 1 : 2;
                }
            }
        } else if (var4 == 3) {
            Block var10 = var1.getBlock(var2.north());
            int var13 = var1.getBlockMetadata(var2.north());
            if (isStair(var10) && (var3 & 4) == (var13 & 4)) {
                int var16 = var13 & 3;
                if (var16 == 1 && !isStairSameHalfSameFacing(var1, var2.east(), var3)) {
                    return (var3 & 4) != 0 ? 1 : 2;
                }

                if (var16 == 0 && !isStairSameHalfSameFacing(var1, var2.west(), var3)) {
                    return (var3 & 4) != 0 ? 2 : 1;
                }
            }
        }

        return 0;
    }

    @Environment(EnvType.CLIENT)
    public int getMetadataForInnerStair(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        int var4 = var3 & 3;
        if (var4 == 0) {
            Block var5 = var1.getBlock(var2.west());
            int var6 = var1.getBlockMetadata(var2.west());
            if (isStair(var5) && (var3 & 4) == (var6 & 4)) {
                int var7 = var6 & 3;
                if (var7 == 3 && !isStairSameHalfSameFacing(var1, var2.north(), var3)) {
                    return (var3 & 4) != 0 ? 1 : 2;
                }

                if (var7 == 2 && !isStairSameHalfSameFacing(var1, var2.south(), var3)) {
                    return (var3 & 4) != 0 ? 2 : 1;
                }
            }
        } else if (var4 == 1) {
            Block var8 = var1.getBlock(var2.east());
            int var11 = var1.getBlockMetadata(var2.east());
            if (isStair(var8) && (var3 & 4) == (var11 & 4)) {
                int var14 = var11 & 3;
                if (var14 == 3 && !isStairSameHalfSameFacing(var1, var2.north(), var3)) {
                    return (var3 & 4) != 0 ? 2 : 1;
                }

                if (var14 == 2 && !isStairSameHalfSameFacing(var1, var2.south(), var3)) {
                    return (var3 & 4) != 0 ? 1 : 2;
                }
            }
        } else if (var4 == 2) {
            Block var9 = var1.getBlock(var2.north());
            int var12 = var1.getBlockMetadata(var2.north());
            if (isStair(var9) && (var3 & 4) == (var12 & 4)) {
                int var15 = var12 & 3;
                if (var15 == 1 && !isStairSameHalfSameFacing(var1, var2.west(), var3)) {
                    return (var3 & 4) != 0 ? 2 : 1;
                }

                if (var15 == 0 && !isStairSameHalfSameFacing(var1, var2.east(), var3)) {
                    return (var3 & 4) != 0 ? 1 : 2;
                }
            }
        } else if (var4 == 3) {
            Block var10 = var1.getBlock(var2.south());
            int var13 = var1.getBlockMetadata(var2.south());
            if (isStair(var10) && (var3 & 4) == (var13 & 4)) {
                int var16 = var13 & 3;
                if (var16 == 1 && !isStairSameHalfSameFacing(var1, var2.west(), var3)) {
                    return (var3 & 4) != 0 ? 1 : 2;
                }

                if (var16 == 0 && !isStairSameHalfSameFacing(var1, var2.east(), var3)) {
                    return (var3 & 4) != 0 ? 2 : 1;
                }
            }
        }

        return 0;
    }

    public boolean isInnerStair(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        int var4 = var3 & 3;
        float var5 = 0.5F;
        float var6 = 1.0F;
        if ((var3 & 4) != 0) {
            var5 = 0.0F;
            var6 = 0.5F;
        }

        float var7 = 0.0F;
        float var8 = 1.0F;
        float var9 = 0.0F;
        float var10 = 0.5F;
        boolean var11 = true;
        if (var4 == 0) {
            var7 = 0.5F;
            var10 = 1.0F;
            Block var12 = var1.getBlock(var2.east());
            int var13 = var1.getBlockMetadata(var2.east());
            if (isStair(var12) && (var3 & 4) == (var13 & 4)) {
                int var14 = var13 & 3;
                if (var14 == 3 && !isStairSameHalfSameFacing(var1, var2.south(), var3)) {
                    var10 = 0.5F;
                    var11 = false;
                } else if (var14 == 2 && !isStairSameHalfSameFacing(var1, var2.north(), var3)) {
                    var9 = 0.5F;
                    var11 = false;
                }
            }
        } else if (var4 == 1) {
            var8 = 0.5F;
            var10 = 1.0F;
            Block var15 = var1.getBlock(var2.west());
            int var18 = var1.getBlockMetadata(var2.west());
            if (isStair(var15) && (var3 & 4) == (var18 & 4)) {
                int var21 = var18 & 3;
                if (var21 == 3 && !isStairSameHalfSameFacing(var1, var2.south(), var3)) {
                    var10 = 0.5F;
                    var11 = false;
                } else if (var21 == 2 && !isStairSameHalfSameFacing(var1, var2.north(), var3)) {
                    var9 = 0.5F;
                    var11 = false;
                }
            }
        } else if (var4 == 2) {
            var9 = 0.5F;
            var10 = 1.0F;
            Block var16 = var1.getBlock(var2.south());
            int var19 = var1.getBlockMetadata(var2.south());
            if (isStair(var16) && (var3 & 4) == (var19 & 4)) {
                int var22 = var19 & 3;
                if (var22 == 1 && !isStairSameHalfSameFacing(var1, var2.east(), var3)) {
                    var8 = 0.5F;
                    var11 = false;
                } else if (var22 == 0 && !isStairSameHalfSameFacing(var1, var2.west(), var3)) {
                    var7 = 0.5F;
                    var11 = false;
                }
            }
        } else if (var4 == 3) {
            Block var17 = var1.getBlock(var2.north());
            int var20 = var1.getBlockMetadata(var2.north());
            if (isStair(var17) && (var3 & 4) == (var20 & 4)) {
                int var23 = var20 & 3;
                if (var23 == 1 && !isStairSameHalfSameFacing(var1, var2.east(), var3)) {
                    var8 = 0.5F;
                    var11 = false;
                } else if (var23 == 0 && !isStairSameHalfSameFacing(var1, var2.west(), var3)) {
                    var7 = 0.5F;
                    var11 = false;
                }
            }
        }

        this.setShape(var7, var5, var9, var8, var6, var10);
        return var11;
    }

    public boolean setStepShapeForCollisions(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        int var4 = var3 & 3;
        float var5 = 0.5F;
        float var6 = 1.0F;
        if ((var3 & 4) != 0) {
            var5 = 0.0F;
            var6 = 0.5F;
        }

        float var7 = 0.0F;
        float var8 = 0.5F;
        float var9 = 0.5F;
        float var10 = 1.0F;
        boolean var11 = false;
        if (var4 == 0) {
            Block var12 = var1.getBlock(var2.west());
            int var13 = var1.getBlockMetadata(var2.west());
            if (isStair(var12) && (var3 & 4) == (var13 & 4)) {
                int var14 = var13 & 3;
                if (var14 == 3 && !isStairSameHalfSameFacing(var1, var2.north(), var3)) {
                    var9 = 0.0F;
                    var10 = 0.5F;
                    var11 = true;
                } else if (var14 == 2 && !isStairSameHalfSameFacing(var1, var2.south(), var3)) {
                    var9 = 0.5F;
                    var10 = 1.0F;
                    var11 = true;
                }
            }
        } else if (var4 == 1) {
            Block var15 = var1.getBlock(var2.east());
            int var18 = var1.getBlockMetadata(var2.east());
            if (isStair(var15) && (var3 & 4) == (var18 & 4)) {
                var7 = 0.5F;
                var8 = 1.0F;
                int var21 = var18 & 3;
                if (var21 == 3 && !isStairSameHalfSameFacing(var1, var2.north(), var3)) {
                    var9 = 0.0F;
                    var10 = 0.5F;
                    var11 = true;
                } else if (var21 == 2 && !isStairSameHalfSameFacing(var1, var2.south(), var3)) {
                    var9 = 0.5F;
                    var10 = 1.0F;
                    var11 = true;
                }
            }
        } else if (var4 == 2) {
            Block var16 = var1.getBlock(var2.north());
            int var19 = var1.getBlockMetadata(var2.north());
            if (isStair(var16) && (var3 & 4) == (var19 & 4)) {
                var9 = 0.0F;
                var10 = 0.5F;
                int var22 = var19 & 3;
                if (var22 == 1 && !isStairSameHalfSameFacing(var1, var2.west(), var3)) {
                    var11 = true;
                } else if (var22 == 0 && !isStairSameHalfSameFacing(var1, var2.east(), var3)) {
                    var7 = 0.5F;
                    var8 = 1.0F;
                    var11 = true;
                }
            }
        } else if (var4 == 3) {
            Block var17 = var1.getBlock(var2.south());
            int var20 = var1.getBlockMetadata(var2.south());
            if (isStair(var17) && (var3 & 4) == (var20 & 4)) {
                int var23 = var20 & 3;
                if (var23 == 1 && !isStairSameHalfSameFacing(var1, var2.west(), var3)) {
                    var11 = true;
                } else if (var23 == 0 && !isStairSameHalfSameFacing(var1, var2.east(), var3)) {
                    var7 = 0.5F;
                    var8 = 1.0F;
                    var11 = true;
                }
            }
        }

        if (var11) {
            this.setShape(var7, var5, var9, var8, var6, var10);
        }

        return var11;
    }

    @Override
    public void addCollisions(World var1, BlockPos var2, Box var3, List var4, Entity var5) {
        this.setBaseShapeForCollisions(var1, var2);
        super.addCollisions(var1, var2, var3, var4, var5);
        boolean var6 = this.isInnerStair(var1, var2);
        super.addCollisions(var1, var2, var3, var4, var5);
        if (var6 && this.setStepShapeForCollisions(var1, var2)) {
            super.addCollisions(var1, var2, var3, var4, var5);
        }

        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void startMining(World var1, BlockPos var2, PlayerEntity var3) {
        this.baseBlock.startMining(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, Random var3) {
        this.baseBlock.randomDisplayTick(var1, var2, var3);
    }

    @Override
    public void onBroken(World var1, BlockPos var2, int var3) {
        this.baseBlock.onBroken(var1, var2, var3);
    }

    @Override
    public float getBlastResistance(Entity var1) {
        return this.baseBlock.getBlastResistance(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightColor(WorldView var1, BlockPos var2) {
        return this.baseBlock.getLightColor(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return this.baseBlock.getRenderLayer();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        return this.baseBlock.getSprite(var1, this.type);
    }

    @Override
    public int getTickRate(World var1) {
        return this.baseBlock.getTickRate(var1);
    }

    @Override
    public Vec3d applyMaterialDrag(World var1, BlockPos var2, Entity var3, Vec3d var4) {
        return this.baseBlock.applyMaterialDrag(var1, var2, var3, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(World var1, BlockPos var2) {
        return this.baseBlock.getOutlineShape(var1, var2);
    }

    @Override
    public boolean canRayTrace() {
        return this.baseBlock.canRayTrace();
    }

    @Override
    public boolean canRayTrace(int var1, boolean var2) {
        return this.baseBlock.canRayTrace(var1, var2);
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return this.baseBlock.canBePlaced(var1, var2);
    }

    @Override
    public void onAdded(World var1, BlockPos var2) {
        this.neighborChanged(var1, var2, Blocks.AIR);
        this.baseBlock.onAdded(var1, var2);
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, Block var3, int var4) {
        this.baseBlock.onRemoved(var1, var2, var3, var4);
    }

    @Override
    public void onSteppedOn(World var1, BlockPos var2, Entity var3) {
        this.baseBlock.onSteppedOn(var1, var2, var3);
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        this.baseBlock.tick(var1, var2, var3);
    }

    @Override
    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        return this.baseBlock.use(var1, var2, var3, Direction.DOWN, 0.0F, 0.0F, 0.0F);
    }

    @Override
    public void onExploded(World var1, BlockPos var2, Explosion var3) {
        this.baseBlock.onExploded(var1, var2, var3);
    }

    @Override
    public MapColor getMapColor(int var1) {
        return this.baseBlock.getMapColor(this.type);
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, LivingEntity var3, ItemStack var4) {
        int var5 = MathHelper.floor(var3.yaw * 4.0F / 360.0F + 0.5) & 3;
        int var6 = var1.getBlockMetadata(var2) & 4;
        if (var5 == 0) {
            var1.setBlockMetadata(var2, 2 | var6, 2);
        }

        if (var5 == 1) {
            var1.setBlockMetadata(var2, 1 | var6, 2);
        }

        if (var5 == 2) {
            var1.setBlockMetadata(var2, 3 | var6, 2);
        }

        if (var5 == 3) {
            var1.setBlockMetadata(var2, 0 | var6, 2);
        }
    }

    @Override
    public int getPlacementMetadata(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7) {
        return var3 != Direction.DOWN && (var3 == Direction.UP || !(var5 > 0.5)) ? var7 : var7 | 4;
    }

    @Override
    public HitResult rayTrace(World var1, BlockPos var2, Vec3d var3, Vec3d var4) {
        HitResult[] var5 = new HitResult[8];
        int var6 = var1.getBlockMetadata(var2);
        int var7 = var6 & 3;
        boolean var8 = (var6 & 4) == 4;
        int[] var9 = ROTATIONS[var7 + (var8 ? 4 : 0)];
        this.isCorner = true;

        for (int var10 = 0; var10 < 8; var10++) {
            this.stairType = var10;

            for (int var14 : var9) {
                if (var14 == var10) {
                }
            }

            var5[var10] = super.rayTrace(var1, var2, var3, var4);
        }

        for (int var24 : var9) {
            var5[var24] = null;
        }

        HitResult var20 = null;
        double var22 = 0.0;

        for (HitResult var16 : var5) {
            if (var16 != null) {
                double var17 = var16.facePos.squaredDistanceTo(var4);
                if (var17 > var22) {
                    var20 = var16;
                    var22 = var17;
                }
            }
        }

        return var20;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, HALF, SHAPE);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(HALF, (var3 & 4) > 0 ? StairsBlock__Half.TOP : StairsBlock__Half.BOTTOM);
        switch (var3 & 3) {
            case 0:
                var4.put(FACING, Direction.EAST);
                break;
            case 1:
                var4.put(FACING, Direction.WEST);
                break;
            case 2:
                var4.put(FACING, Direction.SOUTH);
                break;
            case 3:
                var4.put(FACING, Direction.NORTH);
        }

        boolean var5 = this.isInnerStair(var1, var2);
        if (var5) {
            switch (this.getMetadataForInnerStair(var1, var2)) {
                case 0:
                    var4.put(SHAPE, StairsBlock__Shape.STRAIGHT);
                    break;
                case 1:
                    var4.put(SHAPE, StairsBlock__Shape.INNER_RIGHT);
                    break;
                case 2:
                    var4.put(SHAPE, StairsBlock__Shape.INNER_LEFT);
            }
        } else {
            switch (this.getMetadataForOuterStair(var1, var2)) {
                case 0:
                    var4.put(SHAPE, StairsBlock__Shape.STRAIGHT);
                    break;
                case 1:
                    var4.put(SHAPE, StairsBlock__Shape.OUTER_RIGHT);
                    break;
                case 2:
                    var4.put(SHAPE, StairsBlock__Shape.OUTER_LEFT);
            }
        }

        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        byte var2 = 0;
        if (var1.get(HALF) == StairsBlock__Half.TOP) {
            var2 |= 4;
        }

        switch ((Direction)var1.get(FACING)) {
            case NORTH:
                var2 |= 3;
                break;
            case SOUTH:
                var2 |= 2;
                break;
            case WEST:
                var2 |= 1;
                break;
            case EAST:
                var2 |= 0;
        }

        return var2;
    }
}

