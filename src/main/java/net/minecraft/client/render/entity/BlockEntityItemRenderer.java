package net.minecraft.client.render.entity;

import com.mojang.authlib.GameProfile;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.block.entity.SkullRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class BlockEntityItemRenderer {
    public static BlockEntityItemRenderer INSTANCE = new BlockEntityItemRenderer();
    private ChestBlockEntity chest = new ChestBlockEntity(0);
    private ChestBlockEntity trappedChest = new ChestBlockEntity(1);
    private EnderChestBlockEntity enderChest = new EnderChestBlockEntity();
    private BannerBlockEntity banner = new BannerBlockEntity();
    private SkullBlockEntity skull = new SkullBlockEntity();

    public void render(ItemStack itemStack) {
        if (itemStack.getItem() == Items.BANNER) {
            this.banner.set(itemStack);
            BlockEntityRenderDispatcher.INSTANCE.render(this.banner, 0.0, 0.0, 0.0, 0.0F);
        } else if (itemStack.getItem() == Items.SKULL) {
            GameProfile gameProfile = null;
            if (itemStack.hasNbt()) {
                NbtCompound nbtCompound = itemStack.getNbt();
                if (nbtCompound.contains("SkullOwner", 10)) {
                    gameProfile = NbtUtils.readProfile(nbtCompound.getCompound("SkullOwner"));
                } else if (nbtCompound.contains("SkullOwner", 8) && nbtCompound.getString("SkullOwner").length() > 0) {
                    GameProfile var4 = new GameProfile(null, nbtCompound.getString("SkullOwner"));
                    gameProfile = SkullBlockEntity.updateProfile(var4);
                    nbtCompound.remove("SkullOwner");
                    nbtCompound.put("SkullOwner", NbtUtils.writeProfile(new NbtCompound(), gameProfile));
                }
            }

            if (SkullRenderer.INSTANCE != null) {
                GlStateManager.pushMatrix();
                GlStateManager.translatef(-0.5F, 0.0F, -0.5F);
                GlStateManager.scalef(2.0F, 2.0F, 2.0F);
                GlStateManager.disableCull();
                SkullRenderer.INSTANCE.render(0.0F, 0.0F, 0.0F, Direction.UP, 0.0F, itemStack.getMetadata(), gameProfile, -1);
                GlStateManager.enableCull();
                GlStateManager.popMatrix();
            }
        } else {
            Block block = Block.byItem(itemStack.getItem());
            if (block == Blocks.ENDER_CHEST) {
                BlockEntityRenderDispatcher.INSTANCE.render(this.enderChest, 0.0, 0.0, 0.0, 0.0F);
            } else if (block == Blocks.TRAPPED_CHEST) {
                BlockEntityRenderDispatcher.INSTANCE.render(this.trappedChest, 0.0, 0.0, 0.0, 0.0F);
            } else {
                BlockEntityRenderDispatcher.INSTANCE.render(this.chest, 0.0, 0.0, 0.0, 0.0F);
            }
        }
    }
}

