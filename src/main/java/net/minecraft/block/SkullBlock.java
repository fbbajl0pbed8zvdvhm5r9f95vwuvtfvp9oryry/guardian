package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.boss.WitherEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SkullItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class SkullBlock extends BlockWithBlockEntity {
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
                ItemStack var5 = new ItemStack(Items.SKULL, 1, this.getPickItemMetadata(var1, var2));
                SkullBlockEntity var6 = (SkullBlockEntity)var1.getBlockEntity(var2);
                if (var6.getType() == 3 && var6.getExtraType() != null && var6.getExtraType().length() > 0) {
                    var5.setNbt(new NbtCompound());
                    var5.getNbt().putString("SkullOwner", var6.getExtraType());
                }

                this.dropItem(var1, var2, var5);
            }

            super.onRemoved(var1, var2, var3, var4);
        }
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Items.SKULL;
    }

    public void trySpawn(World var1, BlockPos var2, SkullBlockEntity var3) {
        if (var3.getType() == 1 && var2.getY() >= 2 && var1.getDifficulty() != Difficulty.PEACEFUL && !var1.isClient) {
            for (int var4 = -2; var4 <= 0; var4++) {
                BlockPos var5 = var2.add(0, 0, var4);
                if (var1.getBlock(var5.down()) == Blocks.SOUL_SAND
                    && var1.getBlock(var5.south().down()) == Blocks.SOUL_SAND
                    && var1.getBlock(var5.south().down(2)) == Blocks.SOUL_SAND
                    && var1.getBlock(var5.south(2).down()) == Blocks.SOUL_SAND
                    && this.isSkull(var1, var5, 1)
                    && this.isSkull(var1, var5.south(), 1)
                    && this.isSkull(var1, var5.south(2), 1)) {
                    var1.setBlockMetadata(var5, 8, 2);
                    var1.setBlockMetadata(var5.south(), 8, 2);
                    var1.setBlockMetadata(var5.south(2), 8, 2);
                    var1.setBlockWithMetadata(var5, byId(0), 0, 2);
                    var1.setBlockWithMetadata(var5.south(), byId(0), 0, 2);
                    var1.setBlockWithMetadata(var5.south(2), byId(0), 0, 2);
                    var1.setBlockWithMetadata(var5.down(), byId(0), 0, 2);
                    var1.setBlockWithMetadata(var5.south().down(), byId(0), 0, 2);
                    var1.setBlockWithMetadata(var5.south(2).down(), byId(0), 0, 2);
                    var1.setBlockWithMetadata(var5.south().down(2), byId(0), 0, 2);
                    if (!var1.isClient) {
                        WitherEntity var6 = new WitherEntity(var1);
                        var6.setPositionAndAngles(var2.getX() + 0.5, var2.getY() - 1.45, var2.getZ() + var4 + 1.5, 90.0F, 0.0F);
                        var6.bodyYaw = 90.0F;
                        var6.onSummoned();
                        if (!var1.isClient) {
                            for (PlayerEntity var8 : var1.getEntitiesOfType(PlayerEntity.class, var6.shape.grown(50.0, 50.0, 50.0))) {
                                var8.incrementStat(Achievements.SUMMON_WITHER);
                            }
                        }

                        var1.addEntity(var6);
                    }

                    for (int var11 = 0; var11 < 120; var11++) {
                        var1.addParticle(
                            "snowballpoof",
                            var2.getX() + var1.random.nextDouble(),
                            var2.getY() - 2 + var1.random.nextDouble() * 3.9,
                            var2.getZ() + var4 + 1 + var1.random.nextDouble(),
                            0.0,
                            0.0,
                            0.0
                        );
                    }

                    var1.onBlockChanged(var5, byId(0));
                    var1.onBlockChanged(var5.south(), byId(0));
                    var1.onBlockChanged(var5.south(2), byId(0));
                    var1.onBlockChanged(var5.down(), byId(0));
                    var1.onBlockChanged(var5.south().down(), byId(0));
                    var1.onBlockChanged(var5.south(2).down(), byId(0));
                    var1.onBlockChanged(var5.south().down(2), byId(0));
                    return;
                }
            }

            for (int var9 = -2; var9 <= 0; var9++) {
                BlockPos var10 = var2.add(var9, 0, 0);
                if (var1.getBlock(var10.down()) == Blocks.SOUL_SAND
                    && var1.getBlock(var10.east().down()) == Blocks.SOUL_SAND
                    && var1.getBlock(var10.east().down(2)) == Blocks.SOUL_SAND
                    && var1.getBlock(var10.east(2).down()) == Blocks.SOUL_SAND
                    && this.isSkull(var1, var10, 1)
                    && this.isSkull(var1, var10.east(), 1)
                    && this.isSkull(var1, var10.east(2), 1)) {
                    var1.setBlockMetadata(var10, 8, 2);
                    var1.setBlockMetadata(var10.east(), 8, 2);
                    var1.setBlockMetadata(var10.east(2), 8, 2);
                    var1.setBlockWithMetadata(var10, byId(0), 0, 2);
                    var1.setBlockWithMetadata(var10.east(), byId(0), 0, 2);
                    var1.setBlockWithMetadata(var10.east(2), byId(0), 0, 2);
                    var1.setBlockWithMetadata(var10.down(), byId(0), 0, 2);
                    var1.setBlockWithMetadata(var10.east().down(), byId(0), 0, 2);
                    var1.setBlockWithMetadata(var10.east(2).down(), byId(0), 0, 2);
                    var1.setBlockWithMetadata(var10.east().down(2), byId(0), 0, 2);
                    if (!var1.isClient) {
                        WitherEntity var12 = new WitherEntity(var1);
                        var12.setPositionAndAngles(var2.getX() + var9 + 1.5, var2.getY() - 1.45, var2.getZ() + 0.5, 0.0F, 0.0F);
                        var12.onSummoned();
                        if (!var1.isClient) {
                            for (PlayerEntity var15 : var1.getEntitiesOfType(PlayerEntity.class, var12.shape.grown(50.0, 50.0, 50.0))) {
                                var15.incrementStat(Achievements.SUMMON_WITHER);
                            }
                        }

                        var1.addEntity(var12);
                    }

                    for (int var13 = 0; var13 < 120; var13++) {
                        var1.addParticle(
                            "snowballpoof",
                            var2.getX() + var9 + 1 + var1.random.nextDouble(),
                            var2.getY() - 2 + var1.random.nextDouble() * 3.9,
                            var2.getZ() + var1.random.nextDouble(),
                            0.0,
                            0.0,
                            0.0
                        );
                    }

                    var1.onBlockChanged(var10, byId(0));
                    var1.onBlockChanged(var10.east(), byId(0));
                    var1.onBlockChanged(var10.east(2), byId(0));
                    var1.onBlockChanged(var10.down(), byId(0));
                    var1.onBlockChanged(var10.east().down(), byId(0));
                    var1.onBlockChanged(var10.east(2).down(), byId(0));
                    var1.onBlockChanged(var10.east().down(2), byId(0));
                    return;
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
    public String getItemSpriteName() {
        return this.getSpriteName() + "_" + SkullItem.PLAYER_SKULL_TYPES[0];
    }
}

