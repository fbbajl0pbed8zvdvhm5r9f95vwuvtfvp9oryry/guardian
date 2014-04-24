package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.boss.WitherEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Axis;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class SkullBlock extends BlockWithBlockEntity {
    public static final DirectionProperty FACING = DirectionProperty.of("facing");
    public static final BooleanProperty NODROP = BooleanProperty.of("nodrop");

    protected SkullBlock() {
        super(Material.DECORATION);
        this.setShape(0.25F, 0.0F, 0.25F, 0.75F, 0.5F, 0.75F);
    }

    @Override
    public int getRenderType() {
        return -1;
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
    public void updateShape(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2) & 7;
        Direction var4 = Direction.byId(var3);
        switch (var4) {
            case UP:
            default:
                this.setShape(0.25F, 0.0F, 0.25F, 0.75F, 0.5F, 0.75F);
                break;
            case NORTH:
                this.setShape(0.25F, 0.25F, 0.5F, 0.75F, 0.75F, 1.0F);
                break;
            case SOUTH:
                this.setShape(0.25F, 0.25F, 0.0F, 0.75F, 0.75F, 0.5F);
                break;
            case WEST:
                this.setShape(0.5F, 0.25F, 0.25F, 1.0F, 0.75F, 0.75F);
                break;
            case EAST:
                this.setShape(0.0F, 0.25F, 0.25F, 0.5F, 0.75F, 0.75F);
        }
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2) {
        this.updateShape(var1, var2);
        return super.getCollisionShape(var1, var2);
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, LivingEntity var3, ItemStack var4) {
        int var5 = MathHelper.floor(var3.yaw * 4.0F / 360.0F + 2.5) & 3;
        var1.setBlockMetadata(var2, var5, 2);
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new SkullBlockEntity();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.SKULL;
    }

    @Override
    public int getPickItemMetadata(World var1, BlockPos var2) {
        BlockEntity var3 = var1.getBlockEntity(var2);
        return var3 != null && var3 instanceof SkullBlockEntity ? ((SkullBlockEntity)var3).getType() : super.getPickItemMetadata(var1, var2);
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return var1;
    }

    @Override
    public void dropItems(World var1, BlockPos var2, int var3, float var4, int var5) {
    }

    @Override
    public void beforeMinedByPlayer(World var1, BlockPos var2, int var3, PlayerEntity var4) {
        if (var4.abilities.creativeMode) {
            var3 |= 8;
            var1.setBlockMetadata(var2, var3, 4);
        }

        super.beforeMinedByPlayer(var1, var2, var3, var4);
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, Block var3, int var4) {
        if (!var1.isClient) {
            if ((var4 & 8) == 0) {
                SkullBlockEntity var5 = (SkullBlockEntity)var1.getBlockEntity(var2);
                if (var5 != null) {
                    ItemStack var6 = new ItemStack(Items.SKULL, 1, this.getPickItemMetadata(var1, var2));
                    if (var5.getType() == 3 && var5.getProfile() != null) {
                        var6.setNbt(new NbtCompound());
                        NbtCompound var7 = new NbtCompound();
                        NbtUtils.writeProfile(var7, var5.getProfile());
                        var6.getNbt().put("SkullOwner", var7);
                    }

                    this.dropItem(var1, var2, var6);
                }
            }

            super.onRemoved(var1, var2, var3, var4);
        }
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Items.SKULL;
    }

    public boolean canSpawn(World var1, BlockPos var2, ItemStack var3) {
        if (var3.getMetadata() == 1 && var2.getY() >= 2 && var1.getDifficulty() != Difficulty.PEACEFUL && !var1.isClient) {
            for (Direction__Axis var7 : Direction__Plane.HORIZONTAL.getAxes()) {
                for (int var8 = -1; var8 < 2; var8++) {
                    BlockPos var9 = var2.offset(var7, var8);
                    BlockPos var10 = var9.offset(var7, 1);
                    BlockPos var11 = var9.offset(var7, -1);
                    BlockPos var12 = var10.down();
                    BlockPos var13 = var9.down();
                    BlockPos var14 = var11.down();
                    BlockPos var15 = var13.down();
                    if (var1.getBlock(var12) == Blocks.SOUL_SAND
                        && var1.getBlock(var13) == Blocks.SOUL_SAND
                        && var1.getBlock(var15) == Blocks.SOUL_SAND
                        && var1.getBlock(var14) == Blocks.SOUL_SAND) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public void trySpawn(World var1, BlockPos var2, SkullBlockEntity var3) {
        if (var3.getType() == 1 && var2.getY() >= 2 && var1.getDifficulty() != Difficulty.PEACEFUL && !var1.isClient) {
            for (Direction__Axis var7 : Direction__Plane.HORIZONTAL.getAxes()) {
                for (int var8 = -1; var8 < 2; var8++) {
                    BlockPos var9 = var2.offset(var7, var8);
                    BlockPos var10 = var9.offset(var7, 1);
                    BlockPos var11 = var9.offset(var7, -1);
                    BlockPos var12 = var10.down();
                    BlockPos var13 = var9.down();
                    BlockPos var14 = var11.down();
                    BlockPos var15 = var13.down();
                    if (var1.getBlock(var12) == Blocks.SOUL_SAND
                        && var1.getBlock(var13) == Blocks.SOUL_SAND
                        && var1.getBlock(var15) == Blocks.SOUL_SAND
                        && var1.getBlock(var14) == Blocks.SOUL_SAND
                        && this.isSkull(var1, var10, 1)
                        && this.isSkull(var1, var9, 1)
                        && this.isSkull(var1, var11, 1)) {
                        var1.setBlockMetadata(var10, 8, 2);
                        var1.setBlockMetadata(var9, 8, 2);
                        var1.setBlockMetadata(var11, 8, 2);
                        var1.setBlockWithMetadata(var10, Blocks.AIR, 0, 2);
                        var1.setBlockWithMetadata(var9, Blocks.AIR, 0, 2);
                        var1.setBlockWithMetadata(var11, Blocks.AIR, 0, 2);
                        var1.setBlockWithMetadata(var12, Blocks.AIR, 0, 2);
                        var1.setBlockWithMetadata(var13, Blocks.AIR, 0, 2);
                        var1.setBlockWithMetadata(var14, Blocks.AIR, 0, 2);
                        var1.setBlockWithMetadata(var15, Blocks.AIR, 0, 2);
                        WitherEntity var16 = new WitherEntity(var1);
                        var16.setPositionAndAngles(var9.getX() + 0.5, var9.getY() - 1.45, var9.getZ() + 0.5, var7 == Direction__Axis.X ? 0.0F : 90.0F, 0.0F);
                        var16.bodyYaw = var7 == Direction__Axis.X ? 0.0F : 90.0F;
                        var16.onSummoned();

                        for (PlayerEntity var18 : var1.getEntitiesOfType(PlayerEntity.class, var16.getShape().grown(50.0, 50.0, 50.0))) {
                            var18.incrementStat(Achievements.SUMMON_WITHER);
                        }

                        var1.addEntity(var16);

                        for (int var19 = 0; var19 < 120; var19++) {
                            var1.addParticle(
                                "snowballpoof",
                                var9.getX() + var1.random.nextDouble(),
                                var9.getY() - 2 + var1.random.nextDouble() * 3.9,
                                var9.getZ() + var1.random.nextDouble(),
                                0.0,
                                0.0,
                                0.0
                            );
                        }

                        var1.onBlockChanged(var10, Blocks.AIR);
                        var1.onBlockChanged(var9, Blocks.AIR);
                        var1.onBlockChanged(var11, Blocks.AIR);
                        var1.onBlockChanged(var12, Blocks.AIR);
                        var1.onBlockChanged(var13, Blocks.AIR);
                        var1.onBlockChanged(var14, Blocks.AIR);
                        var1.onBlockChanged(var15, Blocks.AIR);
                        return;
                    }
                }
            }
        }
    }

    private boolean isSkull(World var1, BlockPos var2, int var3) {
        if (var1.getBlock(var2) != this) {
            return false;
        }

        BlockEntity var4 = var1.getBlockEntity(var2);
        return var4 != null && var4 instanceof SkullBlockEntity ? ((SkullBlockEntity)var4).getType() == var3 : false;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, NODROP);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        return Blocks.SOUL_SAND.getSprite(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(FACING, Direction.byId(var3 & 7));
        var4.put(NODROP, (var3 & 8) > 0);
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getId();
        if ((Boolean)var1.get(NODROP)) {
            var2 |= 8;
        }

        return var2;
    }
}

