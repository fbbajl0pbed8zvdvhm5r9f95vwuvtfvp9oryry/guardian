package net.minecraft.block;

import com.google.common.base.Predicate;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2238;
import net.minecraft.class_2558;
import net.minecraft.class_4658;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.pattern.BlockPattern;
import net.minecraft.block.pattern.BlockPatternBuilder;
import net.minecraft.block.pattern.CachedBlockPosition;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.predicate.block.BlockStatePredicate;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

public class SkullBlock extends BlockWithEntity {
    public static final DirectionProperty FACING = DirectionProperty.of("facing");
    public static final BooleanProperty NO_DROP = BooleanProperty.of("nodrop");
    private static final Predicate IS_WITHER_SKULL_PREDICATE = new class_4658();
    private BlockPattern witherSkeletonDispenserPattern;
    private BlockPattern witherSkeletonPattern;

    protected SkullBlock() {
        super(Material.DECORATION);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH).with(NO_DROP, false));
        this.setBoundingBox(0.25F, 0.0F, 0.25F, 0.75F, 0.5F, 0.75F);
    }

    @Override
    public String getTranslatedName() {
        return CommonI18n.translate("tile.skull.skeleton.name");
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
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        switch ((Direction)var1.getBlockState(var2).get(FACING)) {
            case UP:
            default:
                this.setBoundingBox(0.25F, 0.0F, 0.25F, 0.75F, 0.5F, 0.75F);
                break;
            case NORTH:
                this.setBoundingBox(0.25F, 0.25F, 0.5F, 0.75F, 0.75F, 1.0F);
                break;
            case SOUTH:
                this.setBoundingBox(0.25F, 0.25F, 0.0F, 0.75F, 0.75F, 0.5F);
                break;
            case WEST:
                this.setBoundingBox(0.5F, 0.25F, 0.25F, 1.0F, 0.75F, 0.75F);
                break;
            case EAST:
                this.setBoundingBox(0.0F, 0.25F, 0.25F, 0.5F, 0.75F, 0.75F);
        }
    }

    @Override
    public Box getCollisionBox(World var1, BlockPos var2, BlockState var3) {
        this.setBoundingBox(var1, var2);
        return super.getCollisionBox(var1, var2, var3);
    }

    @Override
    public BlockState getStateFromData(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return this.getDefaultState().with(FACING, var8.getHorizontalDirection()).with(NO_DROP, false);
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
    public int getMeta(World var1, BlockPos var2) {
        BlockEntity var3 = var1.getBlockEntity(var2);
        return var3 instanceof SkullBlockEntity ? ((SkullBlockEntity)var3).getSkullType() : super.getMeta(var1, var2);
    }

    @Override
    public void randomDropAsItem(World var1, BlockPos var2, BlockState var3, float var4, int var5) {
    }

    @Override
    public void onBreakByPlayer(World var1, BlockPos var2, BlockState var3, PlayerEntity var4) {
        if (var4.abilities.creativeMode) {
            var3 = var3.with(NO_DROP, true);
            var1.setBlockState(var2, var3, 4);
        }

        super.onBreakByPlayer(var1, var2, var3, var4);
    }

    @Override
    public void onBreaking(World var1, BlockPos var2, BlockState var3) {
        if (!var1.isClient) {
            if (!(Boolean)var3.get(NO_DROP)) {
                BlockEntity var4 = var1.getBlockEntity(var2);
                if (var4 instanceof SkullBlockEntity) {
                    SkullBlockEntity var5 = (SkullBlockEntity)var4;
                    ItemStack var6 = new ItemStack(Items.SKULL, 1, this.getMeta(var1, var2));
                    if (var5.getSkullType() == 3 && var5.getOwner() != null) {
                        var6.setNbt(new NbtCompound());
                        NbtCompound var7 = new NbtCompound();
                        NbtHelper.fromGameProfile(var7, var5.getOwner());
                        var6.getNbt().put("SkullOwner", var7);
                    }

                    onBlockBreak(var1, var2, var6);
                }
            }

            super.onBreaking(var1, var2, var3);
        }
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Items.SKULL;
    }

    public boolean canDispense(World var1, BlockPos var2, ItemStack var3) {
        return var3.getData() == 1 && var2.getY() >= 2 && var1.getGlobalDifficulty() != Difficulty.PEACEFUL && !var1.isClient
            ? this.getWitherSkeletonDispenserPattern().method_9043(var1, var2) != null
            : false;
    }

    public void trySpawnEntity(World var1, BlockPos var2, SkullBlockEntity var3) {
        if (var3.getSkullType() == 1 && var2.getY() >= 2 && var1.getGlobalDifficulty() != Difficulty.PEACEFUL && !var1.isClient) {
            BlockPattern var4 = this.getWitherSkeletonPattern();
            class_2238 var5 = var4.method_9043(var1, var2);
            if (var5 != null) {
                for (int var6 = 0; var6 < 3; var6++) {
                    CachedBlockPosition var7 = var5.method_9051(var6, 0, 0);
                    var1.setBlockState(var7.getPos(), var7.getBlockState().with(NO_DROP, true), 2);
                }

                for (int var12 = 0; var12 < var4.getWidth(); var12++) {
                    for (int var14 = 0; var14 < var4.getHeight(); var14++) {
                        CachedBlockPosition var8 = var5.method_9051(var12, var14, 0);
                        var1.setBlockState(var8.getPos(), Blocks.AIR.getDefaultState(), 2);
                    }
                }

                BlockPos var13 = var5.method_9051(1, 0, 0).getPos();
                WitherEntity var15 = new WitherEntity(var1);
                BlockPos var16 = var5.method_9051(1, 2, 0).getPos();
                var15.refreshPositionAndAngles(
                    var16.getX() + 0.5, var16.getY() + 0.55, var16.getZ() + 0.5, var5.method_9052().method_10538() == class_2558.X ? 0.0F : 90.0F, 0.0F
                );
                var15.bodyYaw = var5.method_9052().method_10538() == class_2558.X ? 0.0F : 90.0F;
                var15.onSummoned();

                for (PlayerEntity var10 : var1.getEntitiesInBox(PlayerEntity.class, var15.getBoundingBox().expand(50.0, 50.0, 50.0))) {
                    var10.incrementStat(AchievementsAndCriterions.SPAWN_WITHER);
                }

                var1.spawnEntity(var15);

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

                for (int var18 = 0; var18 < var4.getWidth(); var18++) {
                    for (int var19 = 0; var19 < var4.getHeight(); var19++) {
                        CachedBlockPosition var11 = var5.method_9051(var18, var19, 0);
                        var1.updateNeighbors(var11.getPos(), Blocks.AIR);
                    }
                }
            }
        }
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(FACING, Direction.getById(var1 & 7)).with(NO_DROP, (var1 & 8) > 0);
    }

    @Override
    public int getData(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getId();
        if ((Boolean)var1.get(NO_DROP)) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, FACING, NO_DROP);
    }

    protected BlockPattern getWitherSkeletonDispenserPattern() {
        if (this.witherSkeletonDispenserPattern == null) {
            this.witherSkeletonDispenserPattern = BlockPatternBuilder.start()
                .aisle("   ", "###", "~#~")
                .where('#', CachedBlockPosition.matchesBlockState(BlockStatePredicate.create(Blocks.SOULSAND)))
                .where('~', CachedBlockPosition.matchesBlockState(BlockStatePredicate.create(Blocks.AIR)))
                .build();
        }

        return this.witherSkeletonDispenserPattern;
    }

    protected BlockPattern getWitherSkeletonPattern() {
        if (this.witherSkeletonPattern == null) {
            this.witherSkeletonPattern = BlockPatternBuilder.start()
                .aisle("^^^", "###", "~#~")
                .where('#', CachedBlockPosition.matchesBlockState(BlockStatePredicate.create(Blocks.SOULSAND)))
                .where('^', IS_WITHER_SKULL_PREDICATE)
                .where('~', CachedBlockPosition.matchesBlockState(BlockStatePredicate.create(Blocks.AIR)))
                .build();
        }

        return this.witherSkeletonPattern;
    }
}

