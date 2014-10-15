package net.minecraft.block;

import com.google.common.base.Predicate;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.pattern.BlockPattern;
import net.minecraft.block.pattern.BlockPatternBuilder;
import net.minecraft.block.pattern.BlockPattern__Match;
import net.minecraft.block.pattern.BlockPointer;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.predicate.BlockStatePredicate;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.boss.WitherEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Axis;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class SkullBlock extends BlockWithBlockEntity {
    public static final DirectionProperty FACING = DirectionProperty.of("facing");
    public static final BooleanProperty NODROP = BooleanProperty.of("nodrop");
    private static final Predicate WITHER_SKULL_PREDICATE = new SkullBlock__64925525();
    private BlockPattern basePattern;
    private BlockPattern pattern;

    protected SkullBlock() {
        super(Material.DECORATION);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(NODROP, false));
        this.setShape(0.25F, 0.0F, 0.25F, 0.75F, 0.5F, 0.75F);
    }

    @Override
    public String getName() {
        return I18n.translate("tile.skull.skeleton.name");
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
        switch ((Direction)var1.getBlockState(var2).get(FACING)) {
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
    public Box getCollisionShape(World var1, BlockPos var2, BlockState var3) {
        this.updateShape(var1, var2);
        return super.getCollisionShape(var1, var2, var3);
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return this.defaultState().set(FACING, var8.getHorizontalFacing()).set(NODROP, false);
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
        return var3 instanceof SkullBlockEntity ? ((SkullBlockEntity)var3).getType() : super.getPickItemMetadata(var1, var2);
    }

    @Override
    public void dropItems(World var1, BlockPos var2, BlockState var3, float var4, int var5) {
    }

    @Override
    public void beforeMinedByPlayer(World var1, BlockPos var2, BlockState var3, PlayerEntity var4) {
        if (var4.abilities.creativeMode) {
            var3 = var3.set(NODROP, true);
            var1.setBlockState(var2, var3, 4);
        }

        super.beforeMinedByPlayer(var1, var2, var3, var4);
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, BlockState var3) {
        if (!var1.isClient) {
            if (!(Boolean)var3.get(NODROP)) {
                BlockEntity var4 = var1.getBlockEntity(var2);
                if (var4 instanceof SkullBlockEntity) {
                    SkullBlockEntity var5 = (SkullBlockEntity)var4;
                    ItemStack var6 = new ItemStack(Items.SKULL, 1, this.getPickItemMetadata(var1, var2));
                    if (var5.getType() == 3 && var5.getProfile() != null) {
                        var6.setNbt(new NbtCompound());
                        NbtCompound var7 = new NbtCompound();
                        NbtUtils.writeProfile(var7, var5.getProfile());
                        var6.getNbt().put("SkullOwner", var7);
                    }

                    dropItem(var1, var2, var6);
                }
            }

            super.onRemoved(var1, var2, var3);
        }
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Items.SKULL;
    }

    public boolean canSpawn(World var1, BlockPos var2, ItemStack var3) {
        return var3.getMetadata() == 1 && var2.getY() >= 2 && var1.getDifficulty() != Difficulty.PEACEFUL && !var1.isClient
            ? this.getBasePattern().find(var1, var2) != null
            : false;
    }

    public void trySpawn(World var1, BlockPos var2, SkullBlockEntity var3) {
        if (var3.getType() == 1 && var2.getY() >= 2 && var1.getDifficulty() != Difficulty.PEACEFUL && !var1.isClient) {
            BlockPattern var4 = this.getPattern();
            BlockPattern__Match var5 = var4.find(var1, var2);
            if (var5 != null) {
                for (int var6 = 0; var6 < 3; var6++) {
                    BlockPointer var7 = var5.getBlock(var6, 0, 0);
                    var1.setBlockState(var7.getPos(), var7.getState().set(NODROP, true), 2);
                }

                for (int var12 = 0; var12 < var4.getHeight(); var12++) {
                    for (int var14 = 0; var14 < var4.getWidth(); var14++) {
                        BlockPointer var8 = var5.getBlock(var12, var14, 0);
                        var1.setBlockState(var8.getPos(), Blocks.AIR.defaultState(), 2);
                    }
                }

                BlockPos var13 = var5.getBlock(1, 0, 0).getPos();
                WitherEntity var15 = new WitherEntity(var1);
                BlockPos var16 = var5.getBlock(1, 2, 0).getPos();
                var15.setPositionAndAngles(
                    var16.getX() + 0.5, var16.getY() + 0.55, var16.getZ() + 0.5, var5.getForward().getAxis() == Direction__Axis.X ? 0.0F : 90.0F, 0.0F
                );
                var15.bodyYaw = var5.getForward().getAxis() == Direction__Axis.X ? 0.0F : 90.0F;
                var15.onSummoned();

                for (PlayerEntity var10 : var1.getEntitiesOfType(PlayerEntity.class, var15.getShape().grown(50.0, 50.0, 50.0))) {
                    var10.incrementStat(Achievements.SUMMON_WITHER);
                }

                var1.addEntity(var15);

                for (int var17 = 0; var17 < 120; var17++) {
                    var1.addParticle(
                        ParticleType.SNOWBALL,
                        var13.getX() + var1.random.nextDouble(),
                        var13.getY() - 2 + var1.random.nextDouble() * 3.9,
                        var13.getZ() + var1.random.nextDouble(),
                        0.0,
                        0.0,
                        0.0
                    );
                }

                for (int var18 = 0; var18 < var4.getHeight(); var18++) {
                    for (int var19 = 0; var19 < var4.getWidth(); var19++) {
                        BlockPointer var11 = var5.getBlock(var18, var19, 0);
                        var1.onBlockChanged(var11.getPos(), Blocks.AIR);
                    }
                }
            }
        }
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(FACING, Direction.byId(var1 & 7)).set(NODROP, (var1 & 8) > 0);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getId();
        if ((Boolean)var1.get(NODROP)) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, NODROP);
    }

    protected BlockPattern getBasePattern() {
        if (this.basePattern == null) {
            this.basePattern = BlockPatternBuilder.start()
                .aisle("   ", "###", "~#~")
                .with('#', BlockPointer.hasState(BlockStatePredicate.of(Blocks.SOUL_SAND)))
                .with('~', BlockPointer.hasState(BlockStatePredicate.of(Blocks.AIR)))
                .build();
        }

        return this.basePattern;
    }

    protected BlockPattern getPattern() {
        if (this.pattern == null) {
            this.pattern = BlockPatternBuilder.start()
                .aisle("^^^", "###", "~#~")
                .with('#', BlockPointer.hasState(BlockStatePredicate.of(Blocks.SOUL_SAND)))
                .with('^', WITHER_SKULL_PREDICATE)
                .with('~', BlockPointer.hasState(BlockStatePredicate.of(Blocks.AIR)))
                .build();
        }

        return this.pattern;
    }
}

