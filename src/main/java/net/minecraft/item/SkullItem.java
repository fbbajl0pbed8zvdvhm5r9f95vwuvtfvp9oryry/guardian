package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.SkullBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.locale.I18n;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class SkullItem extends Item {
    private static final String[] SKULL_TYPES = new String[]{"skeleton", "wither", "zombie", "char", "creeper"};
    public static final String[] PLAYER_SKULL_TYPES = new String[]{"skull_skeleton", "skull_wither", "skull_zombie", "skull_char", "skull_creeper"};
    @Environment(EnvType.CLIENT)
    private Sprite[] sprites;

    public SkullItem(int var1) {
        super(var1);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
        this.setMaxDamage(0);
        this.setHasCustomData(true);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (var7 == 0) {
            return false;
        }

        if (!var3.getMaterial(var4, var5, var6).isSolid()) {
            return false;
        }

        if (var7 == 1) {
            var5++;
        }

        if (var7 == 2) {
            var6--;
        }

        if (var7 == 3) {
            var6++;
        }

        if (var7 == 4) {
            var4--;
        }

        if (var7 == 5) {
            var4++;
        }

        if (!var2.canUseItemOn(var4, var5, var6, var7, var1)) {
            return false;
        }

        if (!Block.SKULL.canBePlaced(var3, var4, var5, var6)) {
            return false;
        }

        var3.setBlockWithMetadata(var4, var5, var6, Block.SKULL.id, var7, 2);
        int var11 = 0;
        if (var7 == 1) {
            var11 = MathHelper.floor(var2.yaw * 16.0F / 360.0F + 0.5) & 15;
        }

        BlockEntity var12 = var3.getBlockEntity(var4, var5, var6);
        if (var12 != null && var12 instanceof SkullBlockEntity) {
            String var13 = "";
            if (var1.hasNbt() && var1.getNbt().contains("SkullOwner")) {
                var13 = var1.getNbt().getString("SkullOwner");
            }

            ((SkullBlockEntity)var12).setSkullType(var1.getMetadata(), var13);
            ((SkullBlockEntity)var12).setRotation(var11);
            ((SkullBlock)Block.SKULL).trySpawn(var3, var4, var5, var6, (SkullBlockEntity)var12);
        }

        var1.size--;
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(int var1, CreativeModeTab var2, List<ItemStack> var3) {
        for (int var4 = 0; var4 < SKULL_TYPES.length; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1) {
        if (var1 < 0 || var1 >= SKULL_TYPES.length) {
            var1 = 0;
        }

        return this.sprites[var1];
    }

    @Override
    public int getBlockMetadata(int var1) {
        return var1;
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        int var2 = var1.getMetadata();
        if (var2 < 0 || var2 >= SKULL_TYPES.length) {
            var2 = 0;
        }

        return super.getTranslationKey() + "." + SKULL_TYPES[var2];
    }

    @Override
    public String getName(ItemStack var1) {
        return var1.getMetadata() == 3 && var1.hasNbt() && var1.getNbt().contains("SkullOwner")
            ? I18n.translate("item.skull.player.name", var1.getNbt().getString("SkullOwner"))
            : super.getName(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprites = new Sprite[PLAYER_SKULL_TYPES.length];

        for (int var2 = 0; var2 < PLAYER_SKULL_TYPES.length; var2++) {
            this.sprites[var2] = var1.registerSprite(PLAYER_SKULL_TYPES[var2]);
        }
    }
}

