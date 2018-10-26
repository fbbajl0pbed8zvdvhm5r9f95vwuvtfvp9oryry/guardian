package net.minecraft.client.render.entity;

import com.mojang.authlib.GameProfile;
import java.util.Arrays;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BannerBlock;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.block.entity.BedBlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.ConduitBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.block.entity.TrappedChestBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.BannerTextures;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.block.entity.SkullRenderer;
import net.minecraft.client.render.model.entity.ThrownTridentModel;
import net.minecraft.client.render.model.entity.TridentModel;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.item.BannerItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.ShieldItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import org.apache.commons.lang3.StringUtils;

@Environment(EnvType.CLIENT)
public class BlockEntityItemRenderer {
    private static final ShulkerBoxBlockEntity[] SHULKER_BOXES = Arrays.stream(DyeColor.values())
        .sorted(Comparator.comparingInt(DyeColor::getId))
        .map(ShulkerBoxBlockEntity::new)
        .toArray(ShulkerBoxBlockEntity[]::new);
    private static final ShulkerBoxBlockEntity DEFAULT_SHULKER_BOX = new ShulkerBoxBlockEntity(null);
    public static BlockEntityItemRenderer INSTANCE = new BlockEntityItemRenderer();
    private final ChestBlockEntity chest = new ChestBlockEntity();
    private final ChestBlockEntity trappedChest = new TrappedChestBlockEntity();
    private final EnderChestBlockEntity enderChest = new EnderChestBlockEntity();
    private final BannerBlockEntity banner = new BannerBlockEntity();
    private final BedBlockEntity bed = new BedBlockEntity();
    private final SkullBlockEntity skull = new SkullBlockEntity();
    private final ConduitBlockEntity conduit = new ConduitBlockEntity();
    private final TridentModel tridentModel = new TridentModel();
    private final ThrownTridentModel thrownTridentModel = new ThrownTridentModel();

    public void render(ItemStack itemStack) {
        Item item = itemStack.getItem();
        if (item instanceof BannerItem) {
            this.banner.set(itemStack, ((BannerItem)item).getBaseColor());
            BlockEntityRenderDispatcher.INSTANCE.render(this.banner);
        } else if (item instanceof BlockItem && ((BlockItem)item).getBlock() instanceof BedBlock) {
            this.bed.setColor(((BedBlock)((BlockItem)item).getBlock()).getColor());
            BlockEntityRenderDispatcher.INSTANCE.render(this.bed);
        } else if (item == Items.SHIELD) {
            if (itemStack.getNbt("BlockEntityTag") != null) {
                this.banner.set(itemStack, ShieldItem.getBaseColor(itemStack));
                Minecraft.getInstance()
                    .getTextureManager()
                    .bind(BannerTextures.SHIELD_CACHE.get(this.banner.getTexture(), this.banner.getPatterns(), this.banner.getColors()));
            } else {
                Minecraft.getInstance().getTextureManager().bind(BannerTextures.NO_PATTERN_SHIELD);
            }

            GlStateManager.m_55305366();
            GlStateManager.m_77345436(1.0F, -1.0F, -1.0F);
            this.tridentModel.render();
            if (itemStack.hasEnchantmentGlint()) {
                this.renderEnchantmentGlint(this.tridentModel::render);
            }

            GlStateManager.m_23590488();
        } else if (item instanceof BlockItem && ((BlockItem)item).getBlock() instanceof BannerBlock) {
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
                GlStateManager.m_55305366();
                GlStateManager.disableCull();
                SkullRenderer.INSTANCE.render(0.0F, 0.0F, 0.0F, null, 180.0F, ((BannerBlock)((BlockItem)item).getBlock()).m_40805337(), gameProfile, -1, 0.0F);
                GlStateManager.enableCull();
                GlStateManager.m_23590488();
            }
        } else if (item == Items.TRIDENT) {
            Minecraft.getInstance().getTextureManager().bind(ThrownTridentModel.TEXTURE_LOCATION);
            GlStateManager.m_55305366();
            GlStateManager.m_77345436(1.0F, -1.0F, -1.0F);
            this.thrownTridentModel.renderPole();
            if (itemStack.hasEnchantmentGlint()) {
                this.renderEnchantmentGlint(this.thrownTridentModel::renderPole);
            }

            GlStateManager.m_23590488();
        } else if (item instanceof BlockItem && ((BlockItem)item).getBlock() == Blocks.CONDUIT) {
            BlockEntityRenderDispatcher.INSTANCE.render(this.conduit);
        } else if (item == Blocks.ENDER_CHEST.asItem()) {
            BlockEntityRenderDispatcher.INSTANCE.render(this.enderChest);
        } else if (item == Blocks.TRAPPED_CHEST.asItem()) {
            BlockEntityRenderDispatcher.INSTANCE.render(this.trappedChest);
        } else if (Block.byItem(item) instanceof ShulkerBoxBlock) {
            DyeColor dyeColor = ShulkerBoxBlock.getColor(item);
            if (dyeColor == null) {
                BlockEntityRenderDispatcher.INSTANCE.render(DEFAULT_SHULKER_BOX);
            } else {
                BlockEntityRenderDispatcher.INSTANCE.render(SHULKER_BOXES[dyeColor.getId()]);
            }
        } else {
            BlockEntityRenderDispatcher.INSTANCE.render(this.chest);
        }
    }

    private void renderEnchantmentGlint(Runnable runnable) {
        GlStateManager.m_38257475(0.5019608F, 0.2509804F, 0.8F);
        Minecraft.getInstance().getTextureManager().bind(ItemRenderer.ENCHANTMENT_GLINT_LOCATION);
        ItemRenderer.renderEnchantmentGlint(Minecraft.getInstance().getTextureManager(), runnable, 1);
    }
}

