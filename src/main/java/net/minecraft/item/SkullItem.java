package net.minecraft.item;

import com.mojang.authlib.GameProfile;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.SkullBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class SkullItem extends Item {
    private static final String[] SKULL_TYPES = new String[]{"skeleton", "wither", "zombie", "char", "creeper"};
    public static final String[] field_6208 = new String[]{"skeleton", "wither", "zombie", "steve", "creeper"};
    @Environment(EnvType.CLIENT)
    private Texture[] field_6209;

    public SkullItem() {
        this.setItemGroup(ItemGroup.DECORATIONS);
        this.setMaxDamage(0);
        this.setUnbreakable(true);
    }

    @Override
    public boolean method_3355(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (var7 == 0) {
            return false;
        }

        if (!var3.getBlock(var4, var5, var6).getMaterial().isSolid()) {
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

        if (!var3.isClient) {
            var3.setBlock(var4, var5, var6, Blocks.SKULL, var7, 2);
            int var11 = 0;
            if (var7 == 1) {
                var11 = MathHelper.floor(var2.yaw * 16.0F / 360.0F + 0.5) & 15;
            }

            BlockEntity var12 = var3.getBlockEntity(var4, var5, var6);
            if (var12 != null && var12 instanceof SkullBlockEntity) {
                if (var1.getData() == 3) {
                    GameProfile var13 = null;
                    if (var1.hasNbt()) {
                        NbtCompound var14 = var1.getNbt();
                        if (var14.contains("SkullOwner", 10)) {
                            var13 = NbtHelper.toGameProfile(var14.getCompound("SkullOwner"));
                        } else if (var14.contains("SkullOwner", 8) && var14.getString("SkullOwner").length() > 0) {
                            var13 = new GameProfile(null, var14.getString("SkullOwner"));
                        }
                    }

                    ((SkullBlockEntity)var12).setOwnerAndType(var13);
                } else {
                    ((SkullBlockEntity)var12).setSkullType(var1.getData());
                }

                ((SkullBlockEntity)var12).setRotation(var11);
                ((SkullBlock)Blocks.SKULL).method_4176(var3, var4, var5, var6, (SkullBlockEntity)var12);
            }

            var1.count--;
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        for (int var4 = 0; var4 < SKULL_TYPES.length; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1) {
        if (var1 < 0 || var1 >= SKULL_TYPES.length) {
            var1 = 0;
        }

        return this.field_6209[var1];
    }

    @Override
    public int getMeta(int var1) {
        return var1;
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        int var2 = var1.getData();
        if (var2 < 0 || var2 >= SKULL_TYPES.length) {
            var2 = 0;
        }

        return super.getTranslationKey() + "." + SKULL_TYPES[var2];
    }

    @Override
    public String getDisplayName(ItemStack var1) {
        if (var1.getData() == 3 && var1.hasNbt()) {
            if (var1.getNbt().contains("SkullOwner", 10)) {
                return CommonI18n.translate("item.skull.player.name", NbtHelper.toGameProfile(var1.getNbt().getCompound("SkullOwner")).getName());
            }

            if (var1.getNbt().contains("SkullOwner", 8)) {
                return CommonI18n.translate("item.skull.player.name", var1.getNbt().getString("SkullOwner"));
            }
        }

        return super.getDisplayName(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_6209 = new Texture[field_6208.length];

        for (int var2 = 0; var2 < field_6208.length; var2++) {
            this.field_6209[var2] = var1.registerTexture(this.getTextureName() + "_" + field_6208[var2]);
        }
    }
}

