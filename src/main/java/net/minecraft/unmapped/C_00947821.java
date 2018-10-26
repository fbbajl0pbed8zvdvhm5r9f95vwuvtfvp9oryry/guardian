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
import net.minecraft.client.renderer.system.GlStateManager;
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
public class C_00947821 extends InventoryMenuScreen implements InventoryListener {
    private static final Identifier f_25550497 = new Identifier("textures/gui/container/loom.png");
    private static final int f_37465951 = (BannerPattern.f_35818285 - 4 - 1 + 4 - 1) / 4;
    private static final DyeColor f_55789200 = DyeColor.GRAY;
    private static final DyeColor f_52218663 = DyeColor.WHITE;
    private static final ArrayList<DyeColor> f_65671567 = Lists.newArrayList(f_55789200, f_52218663);
    private final PlayerInventory f_30344327;
    private final C_50530478 f_90745105;
    private Identifier f_13540658;
    private ItemStack f_11478545 = ItemStack.EMPTY;
    private ItemStack f_71687435 = ItemStack.EMPTY;
    private ItemStack f_01865917 = ItemStack.EMPTY;
    private final Identifier[] f_43978583 = new Identifier[BannerPattern.f_35818285];
    private boolean f_78425605;
    private boolean f_99580502;
    private boolean f_15732936;
    private float f_22918411;
    private boolean f_64756858;
    private int f_64420161 = 1;
    private int f_78653095 = 1;

    public C_00947821(PlayerInventory playerInventory) {
        super(new C_50530478(playerInventory, null));
        this.f_30344327 = playerInventory;
        this.f_90745105 = (C_50530478)this.menu;
        ((SimpleInventory)this.f_90745105.f_17853645).addListener(this);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.f_78653095 < BannerPattern.f_35818285) {
            BannerPattern bannerPattern = BannerPattern.values()[this.f_78653095];
            String string = "b" + f_55789200.getId();
            String string2 = bannerPattern.getId() + f_52218663.getId();
            this.f_43978583[this.f_78653095] = BannerTextures.BANNER_CACHE
                .get(string + string2, Lists.newArrayList(BannerPattern.BASE, bannerPattern), f_65671567);
            this.f_78653095++;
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
        this.textRenderer.draw(this.f_30344327.getDisplayName().getFormattedString(), 8.0F, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    protected void renderMenuBackground(float f, int i, int j) {
        this.renderBackground();
        GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(f_25550497);
        int k = this.x;
        int l = this.y;
        this.drawTexture(k, l, 0, 0, this.backgroundWidth, this.backgroundHeight);
        InventorySlot inventorySlot = this.f_90745105.getSlot(0);
        InventorySlot inventorySlot2 = this.f_90745105.getSlot(1);
        InventorySlot inventorySlot3 = this.f_90745105.getSlot(2);
        InventorySlot inventorySlot4 = this.f_90745105.getSlot(3);
        if (!inventorySlot.hasItem()) {
            this.drawTexture(k + inventorySlot.x, l + inventorySlot.y, this.backgroundWidth, 0, 16, 16);
        }

        if (!inventorySlot2.hasItem()) {
            this.drawTexture(k + inventorySlot2.x, l + inventorySlot2.y, this.backgroundWidth + 16, 0, 16, 16);
        }

        if (!inventorySlot3.hasItem()) {
            this.drawTexture(k + inventorySlot3.x, l + inventorySlot3.y, this.backgroundWidth + 32, 0, 16, 16);
        }

        int m = (int)(41.0F * this.f_22918411);
        this.drawTexture(k + 119, l + 13 + m, 232 + (this.f_78425605 ? 0 : 12), 0, 12, 15);
        if (this.f_13540658 != null && !this.f_15732936) {
            this.minecraft.getTextureManager().bind(this.f_13540658);
            drawTexture(k + 141, l + 8, 1.0F, 1.0F, 20, 40, 20, 40, 64.0F, 64.0F);
        } else if (this.f_15732936) {
            this.drawTexture(k + inventorySlot4.x - 2, l + inventorySlot4.y - 2, this.backgroundWidth, 17, 17, 16);
        }

        if (this.f_78425605) {
            int n = k + 60;
            int o = l + 13;
            int p = this.f_64420161 + 16;

            for (int q = this.f_64420161; q < p && q < this.f_43978583.length - 4; q++) {
                int r = q - this.f_64420161;
                int s = n + r % 4 * 14;
                int t = o + r / 4 * 14;
                this.minecraft.getTextureManager().bind(f_25550497);
                int u = this.backgroundHeight;
                if (q == this.f_90745105.m_16310859()) {
                    u += 14;
                } else if (i >= s && j >= t && i < s + 14 && j < t + 14) {
                    u += 28;
                }

                this.drawTexture(s, t, 0, u, 14, 14);
                if (this.f_43978583[q] != null) {
                    this.minecraft.getTextureManager().bind(this.f_43978583[q]);
                    drawTexture(s + 4, t + 2, 1.0F, 1.0F, 20, 40, 5, 10, 64.0F, 64.0F);
                }
            }
        } else if (this.f_99580502) {
            int v = k + 60;
            int w = l + 13;
            this.minecraft.getTextureManager().bind(f_25550497);
            this.drawTexture(v, w, 0, this.backgroundHeight, 14, 14);
            int x = this.f_90745105.m_16310859();
            if (this.f_43978583[x] != null) {
                this.minecraft.getTextureManager().bind(this.f_43978583[x]);
                drawTexture(v + 4, w + 2, 1.0F, 1.0F, 20, 40, 5, 10, 64.0F, 64.0F);
            }
        }
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        this.f_64756858 = false;
        if (this.f_78425605) {
            int j = this.x + 60;
            int k = this.y + 13;
            int l = this.f_64420161 + 16;

            for (int m = this.f_64420161; m < l; m++) {
                int n = m - this.f_64420161;
                double f = d - (j + n % 4 * 14);
                double g = e - (k + n / 4 * 14);
                if (f >= 0.0 && g >= 0.0 && f < 14.0 && g < 14.0 && this.f_90745105.onButtonClick(this.minecraft.player, m)) {
                    Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.of(SoundEvents.UI_LOOM_SELECT_PATTERN, 1.0F));
                    this.minecraft.interactionManager.clickMenuButton(this.f_90745105.networkId, m);
                    return true;
                }
            }

            j = this.x + 119;
            k = this.y + 9;
            if (d >= j && d < j + 12 && e >= k && e < k + 56) {
                this.f_64756858 = true;
            }
        }

        return super.mouseClicked(d, e, i);
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        if (this.f_64756858 && this.f_78425605) {
            int j = this.y + 13;
            int k = j + 56;
            this.f_22918411 = ((float)e - j - 7.5F) / (k - j - 15.0F);
            this.f_22918411 = MathHelper.clamp(this.f_22918411, 0.0F, 1.0F);
            int l = f_37465951 - 4;
            int m = (int)(this.f_22918411 * l + 0.5);
            if (m < 0) {
                m = 0;
            }

            this.f_64420161 = 1 + m * 4;
            return true;
        } else {
            return super.mouseDragged(d, e, i, f, g);
        }
    }

    @Override
    public boolean mouseScrolled(double d) {
        if (this.f_78425605) {
            int i = f_37465951 - 4;
            this.f_22918411 = (float)(this.f_22918411 - d / i);
            this.f_22918411 = MathHelper.clamp(this.f_22918411, 0.0F, 1.0F);
            this.f_64420161 = 1 + (int)(this.f_22918411 * i + 0.5) * 4;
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
            this.f_13540658 = null;
        } else {
            BannerBlockEntity bannerBlockEntity = new BannerBlockEntity();
            bannerBlockEntity.set(itemStack, ((BannerItem)itemStack.getItem()).getBaseColor());
            this.f_13540658 = BannerTextures.BANNER_CACHE.get(bannerBlockEntity.getTexture(), bannerBlockEntity.getPatterns(), bannerBlockEntity.getColors());
        }

        ItemStack itemStack2 = inventory.getItem(0);
        ItemStack itemStack3 = inventory.getItem(1);
        ItemStack itemStack4 = inventory.getItem(2);
        NbtCompound nbtCompound = itemStack2.getOrCreateNbt("BlockEntityTag");
        this.f_15732936 = nbtCompound.contains("Patterns", 9) && !itemStack2.isEmpty() && nbtCompound.getList("Patterns", 10).size() >= 6;
        if (this.f_15732936) {
            this.f_13540658 = null;
        }

        if (!ItemStack.matches(itemStack2, this.f_11478545)
            || !ItemStack.matches(itemStack3, this.f_71687435)
            || !ItemStack.matches(itemStack4, this.f_01865917)) {
            this.f_78425605 = !itemStack2.isEmpty() && !itemStack3.isEmpty() && itemStack4.isEmpty() && !this.f_15732936;
            this.f_99580502 = !itemStack4.isEmpty() && !this.f_15732936;
        }

        this.f_11478545 = itemStack2.copy();
        this.f_71687435 = itemStack3.copy();
        this.f_01865917 = itemStack4.copy();
    }
}

