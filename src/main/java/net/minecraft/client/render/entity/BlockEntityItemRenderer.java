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

    public void render(ItemStack var1) {
        if (var1.getItem() == Items.BANNER) {
            this.banner.set(var1);
            BlockEntityRenderDispatcher.INSTANCE.render(this.banner, 0.0, 0.0, 0.0, 0.0F);
        } else if (var1.getItem() == Items.SKULL) {
            GameProfile var2 = null;
            if (var1.hasNbt()) {
                NbtCompound var3 = var1.getNbt();
                if (var3.contains("SkullOwner", 10)) {
                    var2 = NbtUtils.readProfile(var3.getCompound("SkullOwner"));
                } else if (var3.contains("SkullOwner", 8) && var3.getString("SkullOwner").length() > 0) {
                    GameProfile var4 = new GameProfile(null, var3.getString("SkullOwner"));
                    var2 = SkullBlockEntity.updateProfile(var4);
                    var3.remove("SkullOwner");
                    var3.put("SkullOwner", NbtUtils.writeProfile(new NbtCompound(), var2));
                }
            }

            if (SkullRenderer.INSTANCE != null) {
                GlStateManager.pushMatrix();
                GlStateManager.translatef(-0.5F, 0.0F, -0.5F);
                GlStateManager.scalef(2.0F, 2.0F, 2.0F);
                GlStateManager.disableCull();
                SkullRenderer.INSTANCE.render(0.0F, 0.0F, 0.0F, Direction.UP, 0.0F, var1.getMetadata(), var2, -1);
                GlStateManager.enableCull();
                GlStateManager.popMatrix();
            }
        } else {
            Block var5 = Block.byItem(var1.getItem());
            if (var5 == Blocks.ENDER_CHEST) {
                BlockEntityRenderDispatcher.INSTANCE.render(this.enderChest, 0.0, 0.0, 0.0, 0.0F);
            } else if (var5 == Blocks.TRAPPED_CHEST) {
                BlockEntityRenderDispatcher.INSTANCE.render(this.trappedChest, 0.0, 0.0, 0.0, 0.0F);
            } else {
                BlockEntityRenderDispatcher.INSTANCE.render(this.chest, 0.0, 0.0, 0.0, 0.0F);
            }
        }
    }
}

