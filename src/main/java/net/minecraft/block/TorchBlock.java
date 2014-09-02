package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2558;
import net.minecraft.class_2560;
import net.minecraft.class_4661;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class TorchBlock extends Block {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", new class_4661());

    protected TorchBlock() {
        super(Material.DECORATION);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.UP));
        this.setTickRandomly(true);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public Box getCollisionBox(World var1, BlockPos var2, BlockState var3) {
        return null;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    private boolean canBePlacedAt(World var1, BlockPos var2) {
        if (World.isOpaque(var1, var2)) {
            return true;
        }

        Block var3 = var1.getBlockState(var2).getBlock();
        return var3 instanceof FenceBlock || var3 == Blocks.GLASS || var3 == Blocks.COBBLESTONE_WALL || var3 == Blocks.STAINED_GLASS;
    }

    @Override
    public boolean canBePlacedAtPos(World var1, BlockPos var2) {
        for (Direction var4 : FACING.getValues()) {
            if (this.canBePlacedAt(var1, var2, var4)) {
                return true;
            }
        }

        return false;
    }

    private boolean canBePlacedAt(World var1, BlockPos var2, Direction var3) {
        BlockPos var4 = var2.offset(var3.getOpposite());
        boolean var5 = var3.method_10538().method_10546();
        return var5 && var1.renderAsNormalBlock(var4, true) || var3.equals(Direction.UP) && this.canBePlacedAt(var1, var4);
    }

    @Override
    public BlockState getStateFromData(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        if (this.canBePlacedAt(var1, var2, var3)) {
            return this.getDefaultState().with(FACING, var3);
        }

        for (Direction var10 : class_2560.HORIZONTAL) {
            if (var1.renderAsNormalBlock(var2.offset(var10.getOpposite()), true)) {
                return this.getDefaultState().with(FACING, var10);
            }
        }

        return this.getDefaultState();
    }

    @Override
    public void onCreation(World var1, BlockPos var2, BlockState var3) {
        this.canBePlacedAt(var1, var2, var3);
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        this.neighborUpdate(var1, var2, var3);
    }

    protected boolean neighborUpdate(World var1, BlockPos var2, BlockState var3) {
        if (!this.canBePlacedAt(var1, var2, var3)) {
            return true;
        }

        Direction var4 = (Direction)var3.get(FACING);
        class_2558 var5 = var4.method_10538();
        Direction var6 = var4.getOpposite();
        boolean var7 = false;
        if (var5.method_10546() && !var1.renderAsNormalBlock(var2.offset(var6), true)) {
            var7 = true;
        } else if (var5.method_10545() && !this.canBePlacedAt(var1, var2.offset(var6))) {
            var7 = true;
        }

        if (var7) {
            this.dropAsItem(var1, var2, var3, 0);
            var1.setAir(var2);
            return true;
        } else {
            return false;
        }
    }

    protected boolean canBePlacedAt(World var1, BlockPos var2, BlockState var3) {
        if (var3.getBlock() == this && this.canBePlacedAt(var1, var2, (Direction)var3.get(FACING))) {
            return true;
        }

        if (var1.getBlockState(var2).getBlock() == this) {
            this.dropAsItem(var1, var2, var3, 0);
            var1.setAir(var2);
        }

        return false;
    }

    @Override
    public BlockHitResult rayTrace(World var1, BlockPos var2, Vec3d var3, Vec3d var4) {
        Direction var5 = (Direction)var1.getBlockState(var2).get(FACING);
        float var6 = 0.15F;
        if (var5 == Direction.EAST) {
            this.setBoundingBox(0.0F, 0.2F, 0.5F - var6, var6 * 2.0F, 0.8F, 0.5F + var6);
        } else if (var5 == Direction.WEST) {
            this.setBoundingBox(1.0F - var6 * 2.0F, 0.2F, 0.5F - var6, 1.0F, 0.8F, 0.5F + var6);
        } else if (var5 == Direction.SOUTH) {
            this.setBoundingBox(0.5F - var6, 0.2F, 0.0F, 0.5F + var6, 0.8F, var6 * 2.0F);
        } else if (var5 == Direction.NORTH) {
            this.setBoundingBox(0.5F - var6, 0.2F, 1.0F - var6 * 2.0F, 0.5F + var6, 0.8F, 1.0F);
        } else {
            var6 = 0.1F;
            this.setBoundingBox(0.5F - var6, 0.0F, 0.5F - var6, 0.5F + var6, 0.6F, 0.5F + var6);
        }

        return super.rayTrace(var1, var2, var3, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        Direction var5 = (Direction)var3.get(FACING);
        double var6 = var2.getX() + 0.5;
        double var8 = var2.getY() + 0.7;
        double var10 = var2.getZ() + 0.5;
        double var12 = 0.22;
        double var14 = 0.27;
        if (var5.method_10538().method_10546()) {
            Direction var16 = var5.getOpposite();
            var1.addParticle(ParticleType.SMOKE, var6 + var14 * var16.getOffsetX(), var8 + var12, var10 + var14 * var16.getOffsetZ(), 0.0, 0.0, 0.0);
            var1.addParticle(ParticleType.FIRE, var6 + var14 * var16.getOffsetX(), var8 + var12, var10 + var14 * var16.getOffsetZ(), 0.0, 0.0, 0.0);
        } else {
            var1.addParticle(ParticleType.SMOKE, var6, var8, var10, 0.0, 0.0, 0.0);
            var1.addParticle(ParticleType.FIRE, var6, var8, var10, 0.0, 0.0, 0.0);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public RenderLayer getRenderLayerType() {
        return RenderLayer.CUTOUT;
    }

    @Override
    public BlockState stateFromData(int var1) {
        BlockState var2 = this.getDefaultState();
        switch (var1) {
            case 1:
                var2 = var2.with(FACING, Direction.EAST);
                break;
            case 2:
                var2 = var2.with(FACING, Direction.WEST);
                break;
            case 3:
                var2 = var2.with(FACING, Direction.SOUTH);
                break;
            case 4:
                var2 = var2.with(FACING, Direction.NORTH);
                break;
            case 5:
            default:
                var2 = var2.with(FACING, Direction.UP);
        }

        return var2;
    }

    @Override
    public int getData(BlockState var1) {
        int var2 = 0;
        switch ((Direction)var1.get(FACING)) {
            case EAST:
                var2 |= 1;
                break;
            case WEST:
                var2 |= 2;
                break;
            case SOUTH:
                var2 |= 3;
                break;
            case NORTH:
                var2 |= 4;
                break;
            case DOWN:
            case UP:
            default:
                var2 |= 5;
        }

        return var2;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, FACING);
    }
}

