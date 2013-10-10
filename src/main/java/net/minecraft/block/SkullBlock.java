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
import net.minecraft.util.math.Box;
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
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4) & 7;
        switch (var5) {
            case 1:
            default:
                this.setShape(0.25F, 0.0F, 0.25F, 0.75F, 0.5F, 0.75F);
                break;
            case 2:
                this.setShape(0.25F, 0.25F, 0.5F, 0.75F, 0.75F, 1.0F);
                break;
            case 3:
                this.setShape(0.25F, 0.25F, 0.0F, 0.75F, 0.75F, 0.5F);
                break;
            case 4:
                this.setShape(0.5F, 0.25F, 0.25F, 1.0F, 0.75F, 0.75F);
                break;
            case 5:
                this.setShape(0.0F, 0.25F, 0.25F, 0.5F, 0.75F, 0.75F);
        }
    }

    @Override
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        this.updateShape(var1, var2, var3, var4);
        return super.getCollisionShape(var1, var2, var3, var4);
    }

    @Override
    public void onPlaced(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
        int var7 = MathHelper.floor(var5.yaw * 4.0F / 360.0F + 2.5) & 3;
        var1.setBlockMetadata(var2, var3, var4, var7, 2);
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new SkullBlockEntity();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, int var2, int var3, int var4) {
        return Items.SKULL;
    }

    @Override
    public int getPickItemMetadata(World var1, int var2, int var3, int var4) {
        BlockEntity var5 = var1.getBlockEntity(var2, var3, var4);
        return var5 != null && var5 instanceof SkullBlockEntity ? ((SkullBlockEntity)var5).getType() : super.getPickItemMetadata(var1, var2, var3, var4);
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return var1;
    }

    @Override
    public void dropItems(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
    }

    @Override
    public void beforeMinedByPlayer(World var1, int var2, int var3, int var4, int var5, PlayerEntity var6) {
        if (var6.abilities.creativeMode) {
            var5 |= 8;
            var1.setBlockMetadata(var2, var3, var4, var5, 4);
        }

        super.beforeMinedByPlayer(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public void onRemoved(World var1, int var2, int var3, int var4, Block var5, int var6) {
        if (!var1.isMultiplayer) {
            if ((var6 & 8) == 0) {
                ItemStack var7 = new ItemStack(Items.SKULL, 1, this.getPickItemMetadata(var1, var2, var3, var4));
                SkullBlockEntity var8 = (SkullBlockEntity)var1.getBlockEntity(var2, var3, var4);
                if (var8.getType() == 3 && var8.getExtraType() != null && var8.getExtraType().length() > 0) {
                    var7.setNbt(new NbtCompound());
                    var7.getNbt().putString("SkullOwner", var8.getExtraType());
                }

                this.dropItem(var1, var2, var3, var4, var7);
            }

            super.onRemoved(var1, var2, var3, var4, var5, var6);
        }
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Items.SKULL;
    }

    public void trySpawn(World var1, int var2, int var3, int var4, SkullBlockEntity var5) {
        if (var5.getType() == 1 && var3 >= 2 && var1.difficulty != Difficulty.PEACEFUL && !var1.isMultiplayer) {
            for (int var6 = -2; var6 <= 0; var6++) {
                if (var1.getBlock(var2, var3 - 1, var4 + var6) == Blocks.SOUL_SAND
                    && var1.getBlock(var2, var3 - 1, var4 + var6 + 1) == Blocks.SOUL_SAND
                    && var1.getBlock(var2, var3 - 2, var4 + var6 + 1) == Blocks.SOUL_SAND
                    && var1.getBlock(var2, var3 - 1, var4 + var6 + 2) == Blocks.SOUL_SAND
                    && this.isSkull(var1, var2, var3, var4 + var6, 1)
                    && this.isSkull(var1, var2, var3, var4 + var6 + 1, 1)
                    && this.isSkull(var1, var2, var3, var4 + var6 + 2, 1)) {
                    var1.setBlockMetadata(var2, var3, var4 + var6, 8, 2);
                    var1.setBlockMetadata(var2, var3, var4 + var6 + 1, 8, 2);
                    var1.setBlockMetadata(var2, var3, var4 + var6 + 2, 8, 2);
                    var1.setBlockWithMetadata(var2, var3, var4 + var6, byId(0), 0, 2);
                    var1.setBlockWithMetadata(var2, var3, var4 + var6 + 1, byId(0), 0, 2);
                    var1.setBlockWithMetadata(var2, var3, var4 + var6 + 2, byId(0), 0, 2);
                    var1.setBlockWithMetadata(var2, var3 - 1, var4 + var6, byId(0), 0, 2);
                    var1.setBlockWithMetadata(var2, var3 - 1, var4 + var6 + 1, byId(0), 0, 2);
                    var1.setBlockWithMetadata(var2, var3 - 1, var4 + var6 + 2, byId(0), 0, 2);
                    var1.setBlockWithMetadata(var2, var3 - 2, var4 + var6 + 1, byId(0), 0, 2);
                    if (!var1.isMultiplayer) {
                        WitherEntity var7 = new WitherEntity(var1);
                        var7.setPositionAndAngles(var2 + 0.5, var3 - 1.45, var4 + var6 + 1.5, 90.0F, 0.0F);
                        var7.bodyYaw = 90.0F;
                        var7.onSummoned();
                        if (!var1.isMultiplayer) {
                            for (PlayerEntity var9 : var1.getEntitiesOfType(PlayerEntity.class, var7.shape.grown(50.0, 50.0, 50.0))) {
                                var9.incrementStat(Achievements.SUMMON_WITHER);
                            }
                        }

                        var1.addEntity(var7);
                    }

                    for (int var11 = 0; var11 < 120; var11++) {
                        var1.addParticle(
                            "snowballpoof",
                            var2 + var1.random.nextDouble(),
                            var3 - 2 + var1.random.nextDouble() * 3.9,
                            var4 + var6 + 1 + var1.random.nextDouble(),
                            0.0,
                            0.0,
                            0.0
                        );
                    }

                    var1.onBlockChanged(var2, var3, var4 + var6, byId(0));
                    var1.onBlockChanged(var2, var3, var4 + var6 + 1, byId(0));
                    var1.onBlockChanged(var2, var3, var4 + var6 + 2, byId(0));
                    var1.onBlockChanged(var2, var3 - 1, var4 + var6, byId(0));
                    var1.onBlockChanged(var2, var3 - 1, var4 + var6 + 1, byId(0));
                    var1.onBlockChanged(var2, var3 - 1, var4 + var6 + 2, byId(0));
                    var1.onBlockChanged(var2, var3 - 2, var4 + var6 + 1, byId(0));
                    return;
                }
            }

            for (int var10 = -2; var10 <= 0; var10++) {
                if (var1.getBlock(var2 + var10, var3 - 1, var4) == Blocks.SOUL_SAND
                    && var1.getBlock(var2 + var10 + 1, var3 - 1, var4) == Blocks.SOUL_SAND
                    && var1.getBlock(var2 + var10 + 1, var3 - 2, var4) == Blocks.SOUL_SAND
                    && var1.getBlock(var2 + var10 + 2, var3 - 1, var4) == Blocks.SOUL_SAND
                    && this.isSkull(var1, var2 + var10, var3, var4, 1)
                    && this.isSkull(var1, var2 + var10 + 1, var3, var4, 1)
                    && this.isSkull(var1, var2 + var10 + 2, var3, var4, 1)) {
                    var1.setBlockMetadata(var2 + var10, var3, var4, 8, 2);
                    var1.setBlockMetadata(var2 + var10 + 1, var3, var4, 8, 2);
                    var1.setBlockMetadata(var2 + var10 + 2, var3, var4, 8, 2);
                    var1.setBlockWithMetadata(var2 + var10, var3, var4, byId(0), 0, 2);
                    var1.setBlockWithMetadata(var2 + var10 + 1, var3, var4, byId(0), 0, 2);
                    var1.setBlockWithMetadata(var2 + var10 + 2, var3, var4, byId(0), 0, 2);
                    var1.setBlockWithMetadata(var2 + var10, var3 - 1, var4, byId(0), 0, 2);
                    var1.setBlockWithMetadata(var2 + var10 + 1, var3 - 1, var4, byId(0), 0, 2);
                    var1.setBlockWithMetadata(var2 + var10 + 2, var3 - 1, var4, byId(0), 0, 2);
                    var1.setBlockWithMetadata(var2 + var10 + 1, var3 - 2, var4, byId(0), 0, 2);
                    if (!var1.isMultiplayer) {
                        WitherEntity var12 = new WitherEntity(var1);
                        var12.setPositionAndAngles(var2 + var10 + 1.5, var3 - 1.45, var4 + 0.5, 0.0F, 0.0F);
                        var12.onSummoned();
                        if (!var1.isMultiplayer) {
                            for (PlayerEntity var15 : var1.getEntitiesOfType(PlayerEntity.class, var12.shape.grown(50.0, 50.0, 50.0))) {
                                var15.incrementStat(Achievements.SUMMON_WITHER);
                            }
                        }

                        var1.addEntity(var12);
                    }

                    for (int var13 = 0; var13 < 120; var13++) {
                        var1.addParticle(
                            "snowballpoof",
                            var2 + var10 + 1 + var1.random.nextDouble(),
                            var3 - 2 + var1.random.nextDouble() * 3.9,
                            var4 + var1.random.nextDouble(),
                            0.0,
                            0.0,
                            0.0
                        );
                    }

                    var1.onBlockChanged(var2 + var10, var3, var4, byId(0));
                    var1.onBlockChanged(var2 + var10 + 1, var3, var4, byId(0));
                    var1.onBlockChanged(var2 + var10 + 2, var3, var4, byId(0));
                    var1.onBlockChanged(var2 + var10, var3 - 1, var4, byId(0));
                    var1.onBlockChanged(var2 + var10 + 1, var3 - 1, var4, byId(0));
                    var1.onBlockChanged(var2 + var10 + 2, var3 - 1, var4, byId(0));
                    var1.onBlockChanged(var2 + var10 + 1, var3 - 2, var4, byId(0));
                    return;
                }
            }
        }
    }

    private boolean isSkull(World var1, int var2, int var3, int var4, int var5) {
        if (var1.getBlock(var2, var3, var4) != this) {
            return false;
        }

        BlockEntity var6 = var1.getBlockEntity(var2, var3, var4);
        return var6 != null && var6 instanceof SkullBlockEntity ? ((SkullBlockEntity)var6).getType() == var5 : false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        return Blocks.SOUL_SAND.getSprite(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getItemSpriteName() {
        return this.getSpriteName() + "_" + SkullItem.PLAYER_SKULL_TYPES[0];
    }
}

