package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.banner.BannerPattern;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.inventory.menu.InventoryMenuScreen;
import net.minecraft.client.render.BannerTextures;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.InventoryListener;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.BannerItem;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_7032605 extends InventoryMenuScreen implements InventoryListener {
    private static final Identifier f_3806736 = new Identifier("textures/gui/container/loom.png");
    private static final int f_9823763 = (BannerPattern.f_2563250 - 4 - 1 + 4 - 1) / 4;
    private static final DyeColor f_9871278 = DyeColor.GRAY;
    private static final DyeColor f_0778207 = DyeColor.WHITE;
    private static final ArrayList<DyeColor> f_9918851 = Lists.newArrayList(f_9871278, f_0778207);
    private final PlayerInventory f_4094057;
    private final C_3067825 f_4045035;
    private Identifier f_7945866;
    private ItemStack f_8550926 = ItemStack.EMPTY;
    private ItemStack f_9740594 = ItemStack.EMPTY;
    private ItemStack f_3686294 = ItemStack.EMPTY;
    private final Identifier[] f_2356925 = new Identifier[BannerPattern.f_2563250];
    private boolean f_3365736;
    private boolean f_8472114;
    private boolean f_7649484;
    private float f_2791735;
    private boolean f_4077536;
    private int f_4865645 = 1;
    private int f_3519701 = 1;

    public C_7032605(PlayerInventory playerInventory) {
        super(new C_3067825(playerInventory, null));
        this.f_4094057 = playerInventory;
        this.f_4045035 = (C_3067825)this.menu;
        ((SimpleInventory)this.f_4045035.f_8052203).addListener(this);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.f_3519701 < BannerPattern.f_2563250) {
            BannerPattern bannerPattern = BannerPattern.values()[this.f_3519701];
            String string = "b" + f_9871278.getId();
            String string2 = bannerPattern.getId() + f_0778207.getId();
            this.f_2356925[this.f_3519701] = BannerTextures.BANNER_CACHE
                .get(string + string2, Lists.newArrayList(BannerPattern.BASE, bannerPattern), f_9918851);
            this.f_3519701++;
        }
    }

    @Override
    public void render(int i, int j, float f) {
        super.render(i, j, f);
        this.renderTooltip(i, j);
    }

    @Override
    protected void renderLabels(int i, int j) {
        this.textRenderer.draw(I18n.translate("container.loom"), 8.0F, 4.0F, 4210752);
        this.textRenderer.draw(this.f_4094057.getDisplayName().getFormattedString(), 8.0F, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    protected void renderMenuBackground(float f, int i, int j) {
        this.renderBackground();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(f_3806736);
        int k = this.x;
        int l = this.y;
        this.drawTexture(k, l, 0, 0, this.backgroundWidth, this.backgroundHeight);
        InventorySlot inventorySlot = this.f_4045035.getSlot(0);
        InventorySlot inventorySlot2 = this.f_4045035.getSlot(1);
        InventorySlot inventorySlot3 = this.f_4045035.getSlot(2);
        InventorySlot inventorySlot4 = this.f_4045035.getSlot(3);
        if (!inventorySlot.hasItem()) {
            this.drawTexture(k + inventorySlot.x, l + inventorySlot.y, this.backgroundWidth, 0, 16, 16);
        }

        if (!inventorySlot2.hasItem()) {
            this.drawTexture(k + inventorySlot2.x, l + inventorySlot2.y, this.backgroundWidth + 16, 0, 16, 16);
        }

        if (!inventorySlot3.hasItem()) {
            this.drawTexture(k + inventorySlot3.x, l + inventorySlot3.y, this.backgroundWidth + 32, 0, 16, 16);
        }

        int m = (int)(41.0F * this.f_2791735);
        this.drawTexture(k + 119, l + 13 + m, 232 + (this.f_3365736 ? 0 : 12), 0, 12, 15);
        if (this.f_7945866 != null && !this.f_7649484) {
            this.minecraft.getTextureManager().bind(this.f_7945866);
            drawTexture(k + 141, l + 8, 1.0F, 1.0F, 20, 40, 20, 40, 64.0F, 64.0F);
        } else if (this.f_7649484) {
            this.drawTexture(k + inventorySlot4.x - 2, l + inventorySlot4.y - 2, this.backgroundWidth, 17, 17, 16);
        }

        if (this.f_3365736) {
            int n = k + 60;
            int o = l + 13;
            int p = this.f_4865645 + 16;

            for (int q = this.f_4865645; q < p && q < this.f_2356925.length - 4; q++) {
                int r = q - this.f_4865645;
                int s = n + r % 4 * 14;
                int t = o + r / 4 * 14;
                this.minecraft.getTextureManager().bind(f_3806736);
                int u = this.backgroundHeight;
                if (q == this.f_4045035.m_5289932()) {
                    u += 14;
                } else if (i >= s && j >= t && i < s + 14 && j < t + 14) {
                    u += 28;
                }

                this.drawTexture(s, t, 0, u, 14, 14);
                if (this.f_2356925[q] != null) {
                    this.minecraft.getTextureManager().bind(this.f_2356925[q]);
                    drawTexture(s + 4, t + 2, 1.0F, 1.0F, 20, 40, 5, 10, 64.0F, 64.0F);
                }
            }
        } else if (this.f_8472114) {
            int v = k + 60;
            int w = l + 13;
            this.minecraft.getTextureManager().bind(f_3806736);
            this.drawTexture(v, w, 0, this.backgroundHeight, 14, 14);
            int x = this.f_4045035.m_5289932();
            if (this.f_2356925[x] != null) {
                this.minecraft.getTextureManager().bind(this.f_2356925[x]);
                drawTexture(v + 4, w + 2, 1.0F, 1.0F, 20, 40, 5, 10, 64.0F, 64.0F);
            }
        }
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        this.f_4077536 = false;
        if (this.f_3365736) {
            int j = this.x + 60;
            int k = this.y + 13;
            int l = this.f_4865645 + 16;

            for (int m = this.f_4865645; m < l; m++) {
                int n = m - this.f_4865645;
                double f = d - (j + n % 4 * 14);
                double g = e - (k + n / 4 * 14);
                if (f >= 0.0 && g >= 0.0 && f < 14.0 && g < 14.0 && this.f_4045035.onButtonClick(this.minecraft.player, m)) {
                    Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.of(SoundEvents.f_6290860, 1.0F));
                    this.minecraft.interactionManager.clickMenuButton(this.f_4045035.networkId, m);
                    return true;
                }
            }

            j = this.x + 119;
            k = this.y + 9;
            if (d >= j && d < j + 12 && e >= k && e < k + 56) {
                this.f_4077536 = true;
            }
        }

        return super.mouseClicked(d, e, i);
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        if (this.f_4077536 && this.f_3365736) {
            int j = this.y + 13;
            int k = j + 56;
            this.f_2791735 = ((float)e - j - 7.5F) / (k - j - 15.0F);
            this.f_2791735 = MathHelper.clamp(this.f_2791735, 0.0F, 1.0F);
            int l = f_9823763 - 4;
            int m = (int)(this.f_2791735 * l + 0.5);
            if (m < 0) {
                m = 0;
            }

            this.f_4865645 = 1 + m * 4;
            return true;
        } else {
            return super.mouseDragged(d, e, i, f, g);
        }
    }

    @Override
    public boolean mouseScrolled(double d) {
        if (this.f_3365736) {
            int i = f_9823763 - 4;
            this.f_2791735 = (float)(this.f_2791735 - d / i);
            this.f_2791735 = MathHelper.clamp(this.f_2791735, 0.0F, 1.0F);
            this.f_4865645 = 1 + (int)(this.f_2791735 * i + 0.5) * 4;
        }

        return true;
    }

    @Override
    protected boolean hasClickedOutside(double d, double e, int i, int j, int k) {
        return d < i || e < j || d >= i + this.backgroundWidth || e >= j + this.backgroundHeight;
    }

    @Override
    public void onInventoryChanged(Inventory inventory) {
        ItemStack itemStack = inventory.getItem(3);
        if (itemStack.isEmpty()) {
            this.f_7945866 = null;
        } else {
            BannerBlockEntity bannerBlockEntity = new BannerBlockEntity();
            bannerBlockEntity.set(itemStack, ((BannerItem)itemStack.getItem()).getBaseColor());
            this.f_7945866 = BannerTextures.BANNER_CACHE.get(bannerBlockEntity.getTexture(), bannerBlockEntity.getPatterns(), bannerBlockEntity.getColors());
        }

        ItemStack itemStack2 = inventory.getItem(0);
        ItemStack itemStack3 = inventory.getItem(1);
        ItemStack itemStack4 = inventory.getItem(2);
        NbtCompound nbtCompound = itemStack2.getOrCreateNbt("BlockEntityTag");
        this.f_7649484 = nbtCompound.contains("Patterns", 9) && !itemStack2.isEmpty() && nbtCompound.getList("Patterns", 10).size() >= 6;
        if (this.f_7649484) {
            this.f_7945866 = null;
        }

        if (!ItemStack.matches(itemStack2, this.f_8550926) || !ItemStack.matches(itemStack3, this.f_9740594) || !ItemStack.matches(itemStack4, this.f_3686294)) {
            this.f_3365736 = !itemStack2.isEmpty() && !itemStack3.isEmpty() && itemStack4.isEmpty() && !this.f_7649484;
            this.f_8472114 = !itemStack4.isEmpty() && !this.f_7649484;
        }

        this.f_8550926 = itemStack2.copy();
        this.f_9740594 = itemStack3.copy();
        this.f_3686294 = itemStack4.copy();
    }
}

