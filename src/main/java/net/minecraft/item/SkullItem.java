package net.minecraft.item;

import com.mojang.authlib.GameProfile;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.SkullBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.block.state.BlockState;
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

        BlockState var9 = var3.getBlockState(var4);
        Block var10 = var9.getBlock();
        boolean var11 = var10.canBeReplaced(var3, var4);
        if (!var11) {
            if (!var3.getBlockState(var4).getBlock().getMaterial().isSolid()) {
                return false;
            }

            var4 = var4.offset(var5);
        }

        if (!var2.canUseItemOn(var4, var5, var1)) {
            return false;
        }

        if (!Blocks.SKULL.canBePlaced(var3, var4)) {
            return false;
        }

        if (!var3.isClient) {
            var3.setBlockState(var4, Blocks.SKULL.defaultState().set(SkullBlock.FACING, var5), 3);
            int var12 = 0;
            if (var5 == Direction.UP) {
                var12 = MathHelper.floor(var2.yaw * 16.0F / 360.0F + 0.5) & 15;
            }

            BlockEntity var13 = var3.getBlockEntity(var4);
            if (var13 instanceof SkullBlockEntity) {
                SkullBlockEntity var14 = (SkullBlockEntity)var13;
                if (var1.getMetadata() == 3) {
                    GameProfile var15 = null;
                    if (var1.hasNbt()) {
                        NbtCompound var16 = var1.getNbt();
                        if (var16.contains("SkullOwner", 10)) {
                            var15 = NbtUtils.readProfile(var16.getCompound("SkullOwner"));
                        } else if (var16.contains("SkullOwner", 8) && var16.getString("SkullOwner").length() > 0) {
                            var15 = new GameProfile(null, var16.getString("SkullOwner"));
                        }
                    }

                    var14.setProfile(var15);
                } else {
                    var14.setSkullType(var1.getMetadata());
                }

                var14.setRotation(var12);
                Blocks.SKULL.trySpawn(var3, var4, var14);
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
        if (var1.getMetadata() == 3 && var1.hasNbt()) {
            if (var1.getNbt().contains("SkullOwner", 8)) {
                return I18n.translate("item.skull.player.name", var1.getNbt().getString("SkullOwner"));
            }

            if (var1.getNbt().contains("SkullOwner", 10)) {
                NbtCompound var2 = var1.getNbt().getCompound("SkullOwner");
                if (var2.contains("Name", 8)) {
                    return I18n.translate("item.skull.player.name", var2.getString("Name"));
                }
            }
        }

        return super.getName(var1);
    }

    @Override
    public boolean validateNbt(NbtCompound var1) {
        super.validateNbt(var1);
        if (var1.contains("SkullOwner", 8) && var1.getString("SkullOwner").length() > 0) {
            GameProfile var2 = new GameProfile(null, var1.getString("SkullOwner"));
            var2 = SkullBlockEntity.updateProfile(var2);
            var1.put("SkullOwner", NbtUtils.writeProfile(new NbtCompound(), var2));
            return true;
        } else {
            return false;
        }
    }
}

