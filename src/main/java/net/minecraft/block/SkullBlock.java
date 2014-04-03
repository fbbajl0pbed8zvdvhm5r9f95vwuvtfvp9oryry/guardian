package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SkullItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

public class SkullBlock extends BlockWithEntity {
    protected SkullBlock() {
        super(Material.DECORATION);
        this.setBoundingBox(0.25F, 0.0F, 0.25F, 0.75F, 0.5F, 0.75F);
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
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4) & 7;
        switch (var5) {
            case 1:
            default:
                this.setBoundingBox(0.25F, 0.0F, 0.25F, 0.75F, 0.5F, 0.75F);
                break;
            case 2:
                this.setBoundingBox(0.25F, 0.25F, 0.5F, 0.75F, 0.75F, 1.0F);
                break;
            case 3:
                this.setBoundingBox(0.25F, 0.25F, 0.0F, 0.75F, 0.75F, 0.5F);
                break;
            case 4:
                this.setBoundingBox(0.5F, 0.25F, 0.25F, 1.0F, 0.75F, 0.75F);
                break;
            case 5:
                this.setBoundingBox(0.0F, 0.25F, 0.25F, 0.5F, 0.75F, 0.75F);
        }
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        this.onRender(var1, var2, var3, var4);
        return super.getBoundingBox(var1, var2, var3, var4);
    }

    @Override
    public void onBreak(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
        int var7 = MathHelper.floor(var5.yaw * 4.0F / 360.0F + 2.5) & 3;
        var1.method_4718(var2, var3, var4, var7, 2);
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new SkullBlockEntity();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item method_407(World var1, int var2, int var3, int var4) {
        return Items.SKULL;
    }

    @Override
    public int method_463(World var1, int var2, int var3, int var4) {
        BlockEntity var5 = var1.getBlockEntity(var2, var3, var4);
        return var5 != null && var5 instanceof SkullBlockEntity ? ((SkullBlockEntity)var5).getSkullType() : super.method_463(var1, var2, var3, var4);
    }

    @Override
    public int method_431(int var1) {
        return var1;
    }

    @Override
    public void method_410(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
    }

    @Override
    public void method_412(World var1, int var2, int var3, int var4, int var5, PlayerEntity var6) {
        if (var6.abilities.creativeMode) {
            var5 |= 8;
            var1.method_4718(var2, var3, var4, var5, 4);
        }

        super.method_412(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public void method_411(World var1, int var2, int var3, int var4, Block var5, int var6) {
        if (!var1.isClient) {
            if ((var6 & 8) == 0) {
                ItemStack var7 = new ItemStack(Items.SKULL, 1, this.method_463(var1, var2, var3, var4));
                SkullBlockEntity var8 = (SkullBlockEntity)var1.getBlockEntity(var2, var3, var4);
                if (var8.getSkullType() == 3 && var8.getOwner() != null) {
                    var7.setNbt(new NbtCompound());
                    NbtCompound var9 = new NbtCompound();
                    NbtHelper.method_7368(var9, var8.getOwner());
                    var7.getNbt().put("SkullOwner", var9);
                }

                this.method_422(var1, var2, var3, var4, var7);
            }

            super.method_411(var1, var2, var3, var4, var5, var6);
        }
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        return Items.SKULL;
    }

    public void method_4176(World var1, int var2, int var3, int var4, SkullBlockEntity var5) {
        if (var5.getSkullType() == 1 && var3 >= 2 && var1.difficulty != Difficulty.PEACEFUL && !var1.isClient) {
            for (int var6 = -2; var6 <= 0; var6++) {
                if (var1.getBlock(var2, var3 - 1, var4 + var6) == Blocks.SOULSAND
                    && var1.getBlock(var2, var3 - 1, var4 + var6 + 1) == Blocks.SOULSAND
                    && var1.getBlock(var2, var3 - 2, var4 + var6 + 1) == Blocks.SOULSAND
                    && var1.getBlock(var2, var3 - 1, var4 + var6 + 2) == Blocks.SOULSAND
                    && this.method_4177(var1, var2, var3, var4 + var6, 1)
                    && this.method_4177(var1, var2, var3, var4 + var6 + 1, 1)
                    && this.method_4177(var1, var2, var3, var4 + var6 + 2, 1)) {
                    var1.method_4718(var2, var3, var4 + var6, 8, 2);
                    var1.method_4718(var2, var3, var4 + var6 + 1, 8, 2);
                    var1.method_4718(var2, var3, var4 + var6 + 2, 8, 2);
                    var1.setBlock(var2, var3, var4 + var6, getById(0), 0, 2);
                    var1.setBlock(var2, var3, var4 + var6 + 1, getById(0), 0, 2);
                    var1.setBlock(var2, var3, var4 + var6 + 2, getById(0), 0, 2);
                    var1.setBlock(var2, var3 - 1, var4 + var6, getById(0), 0, 2);
                    var1.setBlock(var2, var3 - 1, var4 + var6 + 1, getById(0), 0, 2);
                    var1.setBlock(var2, var3 - 1, var4 + var6 + 2, getById(0), 0, 2);
                    var1.setBlock(var2, var3 - 2, var4 + var6 + 1, getById(0), 0, 2);
                    if (!var1.isClient) {
                        WitherEntity var7 = new WitherEntity(var1);
                        var7.refreshPositionAndAngles(var2 + 0.5, var3 - 1.45, var4 + var6 + 1.5, 90.0F, 0.0F);
                        var7.bodyYaw = 90.0F;
                        var7.onSummoned();
                        if (!var1.isClient) {
                            for (PlayerEntity var9 : var1.getEntitiesInBox(PlayerEntity.class, var7.boundingBox.expand(50.0, 50.0, 50.0))) {
                                var9.incrementStat(AchievementsAndCriterions.SPAWN_WITHER);
                            }
                        }

                        var1.spawnEntity(var7);
                    }

                    for (int var11 = 0; var11 < 120; var11++) {
                        var1.spawnParticle(
                            "snowballpoof",
                            var2 + var1.random.nextDouble(),
                            var3 - 2 + var1.random.nextDouble() * 3.9,
                            var4 + var6 + 1 + var1.random.nextDouble(),
                            0.0,
                            0.0,
                            0.0
                        );
                    }

                    var1.method_3697(var2, var3, var4 + var6, getById(0));
                    var1.method_3697(var2, var3, var4 + var6 + 1, getById(0));
                    var1.method_3697(var2, var3, var4 + var6 + 2, getById(0));
                    var1.method_3697(var2, var3 - 1, var4 + var6, getById(0));
                    var1.method_3697(var2, var3 - 1, var4 + var6 + 1, getById(0));
                    var1.method_3697(var2, var3 - 1, var4 + var6 + 2, getById(0));
                    var1.method_3697(var2, var3 - 2, var4 + var6 + 1, getById(0));
                    return;
                }
            }

            for (int var10 = -2; var10 <= 0; var10++) {
                if (var1.getBlock(var2 + var10, var3 - 1, var4) == Blocks.SOULSAND
                    && var1.getBlock(var2 + var10 + 1, var3 - 1, var4) == Blocks.SOULSAND
                    && var1.getBlock(var2 + var10 + 1, var3 - 2, var4) == Blocks.SOULSAND
                    && var1.getBlock(var2 + var10 + 2, var3 - 1, var4) == Blocks.SOULSAND
                    && this.method_4177(var1, var2 + var10, var3, var4, 1)
                    && this.method_4177(var1, var2 + var10 + 1, var3, var4, 1)
                    && this.method_4177(var1, var2 + var10 + 2, var3, var4, 1)) {
                    var1.method_4718(var2 + var10, var3, var4, 8, 2);
                    var1.method_4718(var2 + var10 + 1, var3, var4, 8, 2);
                    var1.method_4718(var2 + var10 + 2, var3, var4, 8, 2);
                    var1.setBlock(var2 + var10, var3, var4, getById(0), 0, 2);
                    var1.setBlock(var2 + var10 + 1, var3, var4, getById(0), 0, 2);
                    var1.setBlock(var2 + var10 + 2, var3, var4, getById(0), 0, 2);
                    var1.setBlock(var2 + var10, var3 - 1, var4, getById(0), 0, 2);
                    var1.setBlock(var2 + var10 + 1, var3 - 1, var4, getById(0), 0, 2);
                    var1.setBlock(var2 + var10 + 2, var3 - 1, var4, getById(0), 0, 2);
                    var1.setBlock(var2 + var10 + 1, var3 - 2, var4, getById(0), 0, 2);
                    if (!var1.isClient) {
                        WitherEntity var12 = new WitherEntity(var1);
                        var12.refreshPositionAndAngles(var2 + var10 + 1.5, var3 - 1.45, var4 + 0.5, 0.0F, 0.0F);
                        var12.onSummoned();
                        if (!var1.isClient) {
                            for (PlayerEntity var15 : var1.getEntitiesInBox(PlayerEntity.class, var12.boundingBox.expand(50.0, 50.0, 50.0))) {
                                var15.incrementStat(AchievementsAndCriterions.SPAWN_WITHER);
                            }
                        }

                        var1.spawnEntity(var12);
                    }

                    for (int var13 = 0; var13 < 120; var13++) {
                        var1.spawnParticle(
                            "snowballpoof",
                            var2 + var10 + 1 + var1.random.nextDouble(),
                            var3 - 2 + var1.random.nextDouble() * 3.9,
                            var4 + var1.random.nextDouble(),
                            0.0,
                            0.0,
                            0.0
                        );
                    }

                    var1.method_3697(var2 + var10, var3, var4, getById(0));
                    var1.method_3697(var2 + var10 + 1, var3, var4, getById(0));
                    var1.method_3697(var2 + var10 + 2, var3, var4, getById(0));
                    var1.method_3697(var2 + var10, var3 - 1, var4, getById(0));
                    var1.method_3697(var2 + var10 + 1, var3 - 1, var4, getById(0));
                    var1.method_3697(var2 + var10 + 2, var3 - 1, var4, getById(0));
                    var1.method_3697(var2 + var10 + 1, var3 - 2, var4, getById(0));
                    return;
                }
            }
        }
    }

    private boolean method_4177(World var1, int var2, int var3, int var4, int var5) {
        if (var1.getBlock(var2, var3, var4) != this) {
            return false;
        }

        BlockEntity var6 = var1.getBlockEntity(var2, var3, var4);
        return var6 != null && var6 instanceof SkullBlockEntity ? ((SkullBlockEntity)var6).getSkullType() == var5 : false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        return Blocks.SOULSAND.getSideTexture(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String method_4798() {
        return this.getTextureName() + "_" + SkullItem.field_6208[0];
    }
}

