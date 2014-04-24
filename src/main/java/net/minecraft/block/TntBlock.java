package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.PrimedTntEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.explosion.Explosion;

public class TntBlock extends Block {
    private static final BooleanProperty EXPLODE = BooleanProperty.of("explode");
    @Environment(EnvType.CLIENT)
    private Sprite topSprite;
    @Environment(EnvType.CLIENT)
    private Sprite bottomSprite;

    public TntBlock() {
        super(Material.TNT);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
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
    public void onAdded(World var1, BlockPos var2) {
        super.onAdded(var1, var2);
        if (var1.hasNeighborSignal(var2)) {
            this.onBroken(var1, var2, 1);
            var1.removeBlock(var2);
        }
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        if (var1.hasNeighborSignal(var2)) {
            this.onBroken(var1, var2, 1);
            var1.removeBlock(var2);
        }
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 1;
    }

    @Override
    public void onExploded(World var1, BlockPos var2, Explosion var3) {
        if (!var1.isClient) {
            PrimedTntEntity var4 = new PrimedTntEntity(var1, var2.getX() + 0.5F, var2.getY() + 0.5F, var2.getZ() + 0.5F, var3.getSource());
            var4.fuseTimer = var1.random.nextInt(var4.fuseTimer / 4) + var4.fuseTimer / 8;
            var1.addEntity(var4);
        }
    }

    @Override
    public void onBroken(World var1, BlockPos var2, int var3) {
        this.ignite(var1, var2, var3, null);
    }

    public void ignite(World var1, BlockPos var2, int var3, LivingEntity var4) {
        if (!var1.isClient) {
            if ((var3 & 1) == 1) {
                PrimedTntEntity var5 = new PrimedTntEntity(var1, var2.getX() + 0.5F, var2.getY() + 0.5F, var2.getZ() + 0.5F, var4);
                var1.addEntity(var5);
                var1.playSound(var5, "game.tnt.primed", 1.0F, 1.0F);
            }
        }
    }

    @Override
    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        if (var3.getItemInHand() != null && var3.getItemInHand().getItem() == Items.FLINT_AND_STEEL) {
            this.ignite(var1, var2, 1, var3);
            var1.removeBlock(var2);
            var3.getItemInHand().takeDamageAndBreak(1, var3);
            return true;
        } else {
            return super.use(var1, var2, var3, var4, var5, var6, var7);
        }
    }

    @Override
    public void onEntityCollision(World var1, BlockPos var2, Entity var3) {
        if (var3 instanceof ArrowEntity && !var1.isClient) {
            ArrowEntity var4 = (ArrowEntity)var3;
            if (var4.isOnFire()) {
                this.ignite(var1, var2, 1, var4.shooter instanceof LivingEntity ? (LivingEntity)var4.shooter : null);
                var1.removeBlock(var2);
            }
        }
    }

    @Override
    public boolean shouldDropItemsOnExplosion(Explosion var1) {
        return false;
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.getSpriteName() + "_side");
        this.topSprite = var1.registerSprite(this.getSpriteName() + "_top");
        this.bottomSprite = var1.registerSprite(this.getSpriteName() + "_bottom");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(EXPLODE, (var3 & 1) > 0);
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        return var1.get(EXPLODE) ? 1 : 0;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, EXPLODE);
    }
}

