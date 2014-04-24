package net.minecraft.item;

import com.mojang.authlib.GameProfile;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.SkullBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class SkullItem extends Item {
    private static final String[] SKULL_TYPES = new String[]{"skeleton", "wither", "zombie", "char", "creeper"};
    public static final String[] PLAYER_SKULL_TYPES = new String[]{"skeleton", "wither", "zombie", "steve", "creeper"};
    @Environment(EnvType.CLIENT)
    private Sprite[] sprites;

    public SkullItem() {
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
        this.setMaxDamage(0);
        this.setHasCustomData(true);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (var5 == Direction.DOWN) {
            return false;
        }

        if (!var3.getBlock(var4).getMaterial().isSolid()) {
            return false;
        }

        var4 = var4.offset(var5);
        if (!var2.canUseItemOn(var4, var5, var1)) {
            return false;
        }

        if (!Blocks.SKULL.canBePlaced(var3, var4)) {
            return false;
        }

        if (!var3.isClient) {
            var3.setBlockWithMetadata(var4, Blocks.SKULL, var5.getId(), 2);
            int var9 = 0;
            if (var5 == Direction.UP) {
                var9 = MathHelper.floor(var2.yaw * 16.0F / 360.0F + 0.5) & 15;
            }

            BlockEntity var10 = var3.getBlockEntity(var4);
            if (var10 != null && var10 instanceof SkullBlockEntity) {
                if (var1.getMetadata() == 3) {
                    GameProfile var11 = null;
                    if (var1.hasNbt()) {
                        NbtCompound var12 = var1.getNbt();
                        if (var12.contains("SkullOwner", 10)) {
                            var11 = NbtUtils.readProfile(var12.getCompound("SkullOwner"));
                        } else if (var12.contains("SkullOwner", 8) && var12.getString("SkullOwner").length() > 0) {
                            var11 = new GameProfile(null, var12.getString("SkullOwner"));
                        }
                    }

                    ((SkullBlockEntity)var10).setProfile(var11);
                } else {
                    ((SkullBlockEntity)var10).setSkullType(var1.getMetadata());
                }

                ((SkullBlockEntity)var10).setRotation(var9);
                ((SkullBlock)Blocks.SKULL).trySpawn(var3, var4, (SkullBlockEntity)var10);
            }

            var1.size--;
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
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
        return var1.getMetadata() == 3 && var1.hasNbt() && var1.getNbt().contains("SkullOwner", 8)
            ? I18n.translate("item.skull.player.name", var1.getNbt().getString("SkullOwner"))
            : super.getName(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprites = new Sprite[PLAYER_SKULL_TYPES.length];

        for (int var2 = 0; var2 < PLAYER_SKULL_TYPES.length; var2++) {
            this.sprites[var2] = var1.registerSprite(this.getSpriteName() + "_" + PLAYER_SKULL_TYPES[var2]);
        }
    }
}

