package net.minecraft.client.render.entity;

import com.mojang.authlib.GameProfile;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.block.entity.BedBlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.BannerTextures;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.block.entity.SkullRenderer;
import net.minecraft.client.render.model.entity.TridentModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.math.Direction;
import org.apache.commons.lang3.StringUtils;

@Environment(EnvType.CLIENT)
public class BlockEntityItemRenderer {
    private static final ShulkerBoxBlockEntity[] SHULKER_BOXES = new ShulkerBoxBlockEntity[16];
    public static BlockEntityItemRenderer INSTANCE;
    private final ChestBlockEntity chest = new ChestBlockEntity(ChestBlock.Type.BASIC);
    private final ChestBlockEntity trappedChest = new ChestBlockEntity(ChestBlock.Type.TRAP);
    private final EnderChestBlockEntity enderChest = new EnderChestBlockEntity();
    private final BannerBlockEntity banner = new BannerBlockEntity();
    private final BedBlockEntity bed = new BedBlockEntity();
    private final SkullBlockEntity skull = new SkullBlockEntity();
    private final TridentModel tridentModel = new TridentModel();

    public void render(ItemStack itemStack) {
        this.render(itemStack, 1.0F);
    }

    public void render(ItemStack itemStack, float f) {
        Item item = itemStack.getItem();
        if (item == Items.BANNER) {
            this.banner.set(itemStack, false);
            BlockEntityRenderDispatcher.INSTANCE.render(this.banner, 0.0, 0.0, 0.0, 0.0F, f);
        } else if (item == Items.BED) {
            this.bed.setColor(itemStack);
            BlockEntityRenderDispatcher.INSTANCE.render(this.bed, 0.0, 0.0, 0.0, 0.0F);
        } else if (item == Items.SHIELD) {
            if (itemStack.getNbt("BlockEntityTag") != null) {
                this.banner.set(itemStack, true);
                Minecraft.getInstance()
                    .getTextureManager()
                    .bind(BannerTextures.SHIELD_CACHE.get(this.banner.getTexture(), this.banner.getPatterns(), this.banner.getColors()));
            } else {
                Minecraft.getInstance().getTextureManager().bind(BannerTextures.NO_PATTERN_SHIELD);
            }

            GlStateManager.pushMatrix();
            GlStateManager.scalef(1.0F, -1.0F, -1.0F);
            this.tridentModel.render();
            GlStateManager.popMatrix();
        } else if (item == Items.SKULL) {
            GameProfile gameProfile = null;
            if (itemStack.hasNbt()) {
                NbtCompound nbtCompound = itemStack.getNbt();
                if (nbtCompound.contains("SkullOwner", 10)) {
                    gameProfile = NbtUtils.readProfile(nbtCompound.getCompound("SkullOwner"));
                } else if (nbtCompound.contains("SkullOwner", 8) && !StringUtils.isBlank(nbtCompound.getString("SkullOwner"))) {
                    GameProfile var6 = new GameProfile(null, nbtCompound.getString("SkullOwner"));
                    gameProfile = SkullBlockEntity.updateProfile(var6);
                    nbtCompound.remove("SkullOwner");
                    nbtCompound.put("SkullOwner", NbtUtils.writeProfile(new NbtCompound(), gameProfile));
                }
            }

            if (SkullRenderer.INSTANCE != null) {
                GlStateManager.pushMatrix();
                GlStateManager.disableCull();
                SkullRenderer.INSTANCE.render(0.0F, 0.0F, 0.0F, Direction.UP, 180.0F, itemStack.getMetadata(), gameProfile, -1, 0.0F);
                GlStateManager.enableCull();
                GlStateManager.popMatrix();
            }
        } else if (item == Item.byBlock(Blocks.ENDER_CHEST)) {
            BlockEntityRenderDispatcher.INSTANCE.render(this.enderChest, 0.0, 0.0, 0.0, 0.0F, f);
        } else if (item == Item.byBlock(Blocks.TRAPPED_CHEST)) {
            BlockEntityRenderDispatcher.INSTANCE.render(this.trappedChest, 0.0, 0.0, 0.0, 0.0F, f);
        } else if (Block.byItem(item) instanceof ShulkerBoxBlock) {
            BlockEntityRenderDispatcher.INSTANCE.render(SHULKER_BOXES[ShulkerBoxBlock.getColor(item).getId()], 0.0, 0.0, 0.0, 0.0F, f);
        } else {
            BlockEntityRenderDispatcher.INSTANCE.render(this.chest, 0.0, 0.0, 0.0, 0.0F, f);
        }
    }

    static {
        for (DyeColor dyeColor : DyeColor.values()) {
            SHULKER_BOXES[dyeColor.getId()] = new ShulkerBoxBlockEntity(dyeColor);
        }

        INSTANCE = new BlockEntityItemRenderer();
    }
}

