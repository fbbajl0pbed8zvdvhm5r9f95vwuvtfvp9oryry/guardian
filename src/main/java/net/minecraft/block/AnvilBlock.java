package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class AnvilBlock extends FallingBlock {
    public static final String[] VARIANTS = new String[]{"intact", "slightlyDamaged", "veryDamaged"};
    private static final String[] TOP_SPRITE_NAMES = new String[]{"anvil_top_damaged_0", "anvil_top_damaged_1", "anvil_top_damaged_2"};
    @Environment(EnvType.CLIENT)
    public int currentRenderPart;
    @Environment(EnvType.CLIENT)
    private Sprite[] topSprites;

    protected AnvilBlock() {
        super(Material.ANVIL);
        this.setOpacity(0);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        if (this.currentRenderPart == 3 && var1 == 1) {
            int var3 = (var2 >> 2) % this.topSprites.length;
            return this.topSprites[var3];
        } else {
            return this.sprite;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite("anvil_base");
        this.topSprites = new Sprite[TOP_SPRITE_NAMES.length];

        for (int var2 = 0; var2 < this.topSprites.length; var2++) {
            this.topSprites[var2] = var1.registerSprite(TOP_SPRITE_NAMES[var2]);
        }
    }

    @Override
    public void onPlaced(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
        int var7 = MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 3;
        int var8 = var1.getBlockMetadata(var2, var3, var4) >> 2;
        var7 = ++var7 % 4;
        if (var7 == 0) {
            var1.setBlockMetadata(var2, var3, var4, 2 | var8 << 2, 2);
        }

        if (var7 == 1) {
            var1.setBlockMetadata(var2, var3, var4, 3 | var8 << 2, 2);
        }

        if (var7 == 2) {
            var1.setBlockMetadata(var2, var3, var4, 0 | var8 << 2, 2);
        }

        if (var7 == 3) {
            var1.setBlockMetadata(var2, var3, var4, 1 | var8 << 2, 2);
        }
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isMultiplayer) {
            return true;
        }

        var5.openAnvilMenu(var2, var3, var4);
        return true;
    }

    @Override
    public int getRenderType() {
        return 35;
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return var1 >> 2;
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4) & 3;
        if (var5 != 3 && var5 != 1) {
            this.setShape(0.125F, 0.0F, 0.0F, 0.875F, 1.0F, 1.0F);
        } else {
            this.setShape(0.0F, 0.0F, 0.125F, 1.0F, 1.0F, 0.875F);
        }
    }

    @Override
    protected void beforeStartFalling(FallingBlockEntity var1) {
        var1.setHurtingEntities(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
    }

    @Override
    public void onTickFallingBlockEntity(World var1, int var2, int var3, int var4, int var5) {
        var1.doEvent(1022, var2, var3, var4, 0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, int var2, int var3, int var4, int var5) {
        return true;
    }
}

