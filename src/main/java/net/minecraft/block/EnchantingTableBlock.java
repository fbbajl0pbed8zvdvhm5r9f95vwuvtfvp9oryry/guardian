package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.EnchantingTableBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class EnchantingTableBlock extends BlockWithBlockEntity {
    @Environment(EnvType.CLIENT)
    private Sprite topSprite;
    @Environment(EnvType.CLIENT)
    private Sprite bottomSprite;

    protected EnchantingTableBlock() {
        super(Material.STONE);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.75F, 1.0F);
        this.setOpacity(0);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, Random var3) {
        super.randomDisplayTick(var1, var2, var3);

        for (int var4 = -2; var4 <= 2; var4++) {
            for (int var5 = -2; var5 <= 2; var5++) {
                if (var4 > -2 && var4 < 2 && var5 == -1) {
                    var5 = 2;
                }

                if (var3.nextInt(16) == 0) {
                    for (int var6 = 0; var6 <= 1; var6++) {
                        BlockPos var7 = var2.add(var4, var6, var5);
                        if (var1.getBlock(var7) == Blocks.BOOKSHELF) {
                            if (!var1.isAir(var2.add(var4 / 2, 0, var5 / 2))) {
                                break;
                            }

                            var1.addParticle(
                                ParticleType.ENCHANTMENT_TABLE,
                                var2.getX() + 0.5,
                                var2.getY() + 2.0,
                                var2.getZ() + 0.5,
                                var4 + var3.nextFloat() - 0.5,
                                var6 - var3.nextFloat() - 1.0F,
                                var5 + var3.nextFloat() - 0.5
                            );
                        }
                    }
                }
            }
        }
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new EnchantingTableBlockEntity();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        if (var1 == Direction.DOWN) {
            return this.bottomSprite;
        } else {
            return var1 == Direction.UP ? this.topSprite : this.sprite;
        }
    }

    @Override
    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        if (var1.isClient) {
            return true;
        }

        EnchantingTableBlockEntity var8 = (EnchantingTableBlockEntity)var1.getBlockEntity(var2);
        var3.openMenu(var8);
        return true;
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, LivingEntity var3, ItemStack var4) {
        super.onPlaced(var1, var2, var3, var4);
        if (var4.hasCustomHoverName()) {
            EnchantingTableBlockEntity var5 = (EnchantingTableBlockEntity)var1.getBlockEntity(var2);
            if (var5 != null) {
                var5.setCustomName(var4.getHoverName());
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.getSpriteName() + "_" + "side");
        this.topSprite = var1.registerSprite(this.getSpriteName() + "_" + "top");
        this.bottomSprite = var1.registerSprite(this.getSpriteName() + "_" + "bottom");
    }
}

