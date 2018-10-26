package net.minecraft.client.gui.screen.inventory.menu;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.math.Matrix4f;
import net.minecraft.client.render.model.block.entity.EnchantingTableBookModel;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.EnchantingTableMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Nameable;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class EnchantingTableScreen extends InventoryMenuScreen {
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/enchanting_table.png");
    private static final Identifier BOOK_LOCATION = new Identifier("textures/entity/enchanting_table_book.png");
    private static final EnchantingTableBookModel BOOK_MODEL = new EnchantingTableBookModel();
    private final PlayerInventory playerInventory;
    private final Random random = new Random();
    private final EnchantingTableMenu menu;
    public int ticksOpen;
    public float nextPageAngle;
    public float pageAngle;
    public float approximatePageAngle;
    public float pageRotationSpeed;
    public float nextTurningSpeed;
    public float turningSpeed;
    private ItemStack itemToEnchant = ItemStack.EMPTY;
    private final Nameable inventory;

    public EnchantingTableScreen(PlayerInventory playerInventory, World world, Nameable nameable) {
        super(new EnchantingTableMenu(playerInventory, world));
        this.playerInventory = playerInventory;
        this.menu = (EnchantingTableMenu)this.menu;
        this.inventory = nameable;
    }

    @Override
    protected void renderLabels(int i, int j) {
        this.textRenderer.draw(this.inventory.getDisplayName().getFormattedString(), 12.0F, 5.0F, 4210752);
        this.textRenderer.draw(this.playerInventory.getDisplayName().getFormattedString(), 8.0F, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    public void tick() {
        super.tick();
        this.tickEnchantingScreen();
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        int j = (this.width - this.backgroundWidth) / 2;
        int k = (this.height - this.backgroundHeight) / 2;

        for (int l = 0; l < 3; l++) {
            double f = d - (j + 60);
            double g = e - (k + 14 + 19 * l);
            if (f >= 0.0 && g >= 0.0 && f < 108.0 && g < 19.0 && this.menu.onButtonClick(this.minecraft.player, l)) {
                this.minecraft.interactionManager.clickMenuButton(this.menu.networkId, l);
                return true;
            }
        }

        return super.mouseClicked(d, e, i);
    }

    @Override
    protected void renderMenuBackground(float f, int i, int j) {
        GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int k = (this.width - this.backgroundWidth) / 2;
        int l = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(k, l, 0, 0, this.backgroundWidth, this.backgroundHeight);
        GlStateManager.m_55305366();
        GlStateManager.m_76931806(5889);
        GlStateManager.m_55305366();
        GlStateManager.m_89802155();
        int m = (int)this.minecraft.window.getGuiScale();
        GlStateManager.viewport((this.width - 320) / 2 * m, (this.height - 240) / 2 * m, 320 * m, 240 * m);
        GlStateManager.m_36201038(-0.34F, 0.23F, 0.0F);
        GlStateManager.m_05864007(Matrix4f.m_73986996(90.0, 1.3333334F, 9.0F, 80.0F));
        float g = 1.0F;
        GlStateManager.m_76931806(5888);
        GlStateManager.m_89802155();
        Lighting.turnOn();
        GlStateManager.m_36201038(0.0F, 3.3F, -16.0F);
        GlStateManager.m_77345436(1.0F, 1.0F, 1.0F);
        float h = 5.0F;
        GlStateManager.m_77345436(5.0F, 5.0F, 5.0F);
        GlStateManager.m_51248307(180.0F, 0.0F, 0.0F, 1.0F);
        this.minecraft.getTextureManager().bind(BOOK_LOCATION);
        GlStateManager.m_51248307(20.0F, 1.0F, 0.0F, 0.0F);
        float n = this.turningSpeed + (this.nextTurningSpeed - this.turningSpeed) * f;
        GlStateManager.m_36201038((1.0F - n) * 0.2F, (1.0F - n) * 0.1F, (1.0F - n) * 0.25F);
        GlStateManager.m_51248307(-(1.0F - n) * 90.0F - 90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.m_51248307(180.0F, 1.0F, 0.0F, 0.0F);
        float o = this.pageAngle + (this.nextPageAngle - this.pageAngle) * f + 0.25F;
        float p = this.pageAngle + (this.nextPageAngle - this.pageAngle) * f + 0.75F;
        o = (o - MathHelper.fastFloor(o)) * 1.6F - 0.3F;
        p = (p - MathHelper.fastFloor(p)) * 1.6F - 0.3F;
        if (o < 0.0F) {
            o = 0.0F;
        }

        if (p < 0.0F) {
            p = 0.0F;
        }

        if (o > 1.0F) {
            o = 1.0F;
        }

        if (p > 1.0F) {
            p = 1.0F;
        }

        GlStateManager.enableRescaleNormal();
        BOOK_MODEL.render(null, 0.0F, o, p, n, 0.0F, 0.0625F);
        GlStateManager.disableRescaleNormal();
        Lighting.turnOff();
        GlStateManager.m_76931806(5889);
        GlStateManager.viewport(0, 0, this.minecraft.window.getWidth(), this.minecraft.window.getHeight());
        GlStateManager.m_23590488();
        GlStateManager.m_76931806(5888);
        GlStateManager.m_23590488();
        Lighting.turnOff();
        GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
        EnchantingPhrases.getInstance().setSeed(this.menu.seed);
        int q = this.menu.getLapisCount();

        for (int r = 0; r < 3; r++) {
            int s = k + 60;
            int t = s + 20;
            this.drawOffset = 0.0F;
            this.minecraft.getTextureManager().bind(MENU_LOCATION);
            int u = this.menu.enchantingCosts[r];
            GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            if (u == 0) {
                this.drawTexture(s, l + 14 + 19 * r, 0, 185, 108, 19);
            } else {
                String string = "" + u;
                int v = 86 - this.textRenderer.getWidth(string);
                String string2 = EnchantingPhrases.getInstance().getRandomPhrase(this.textRenderer, v);
                TextRenderer textRenderer = this.minecraft.getFontManager().getFont(Minecraft.ALT_FONT_LOCATION);
                int w = 6839882;
                if ((q < r + 1 || this.minecraft.player.xpLevel < u) && !this.minecraft.player.abilities.creativeMode) {
                    this.drawTexture(s, l + 14 + 19 * r, 0, 185, 108, 19);
                    this.drawTexture(s + 1, l + 15 + 19 * r, 16 * r, 239, 16, 16);
                    textRenderer.splitAndDraw(string2, t, l + 16 + 19 * r, v, (w & 16711422) >> 1);
                    w = 4226832;
                } else {
                    int x = i - (k + 60);
                    int y = j - (l + 14 + 19 * r);
                    if (x >= 0 && y >= 0 && x < 108 && y < 19) {
                        this.drawTexture(s, l + 14 + 19 * r, 0, 204, 108, 19);
                        w = 16777088;
                    } else {
                        this.drawTexture(s, l + 14 + 19 * r, 0, 166, 108, 19);
                    }

                    this.drawTexture(s + 1, l + 15 + 19 * r, 16 * r, 223, 16, 16);
                    textRenderer.splitAndDraw(string2, t, l + 16 + 19 * r, v, w);
                    w = 8453920;
                }

                textRenderer = this.minecraft.textRenderer;
                textRenderer.drawWithShadow(string, t + 86 - textRenderer.getWidth(string), l + 16 + 19 * r + 7, w);
            }
        }
    }

    @Override
    public void render(int i, int j, float f) {
        f = this.minecraft.getPartialTick();
        this.renderBackground();
        super.render(i, j, f);
        this.renderTooltip(i, j);
        boolean bl = this.minecraft.player.abilities.creativeMode;
        int k = this.menu.getLapisCount();

        for (int l = 0; l < 3; l++) {
            int m = this.menu.enchantingCosts[l];
            Enchantment enchantment = Enchantment.byId(this.menu.enchantmentClues[l]);
            int n = this.menu.levelClues[l];
            int o = l + 1;
            if (this.isMouseInRegion(60, 14 + 19 * l, 108, 17, i, j) && m > 0 && n >= 0 && enchantment != null) {
                List<String> list = Lists.newArrayList();
                list.add("" + Formatting.WHITE + Formatting.ITALIC + I18n.translate("container.enchant.clue", enchantment.getName(n).getFormattedString()));
                if (!bl) {
                    list.add("");
                    if (this.minecraft.player.xpLevel < m) {
                        list.add(Formatting.RED + I18n.translate("container.enchant.level.requirement", this.menu.enchantingCosts[l]));
                    } else {
                        String string;
                        if (o == 1) {
                            string = I18n.translate("container.enchant.lapis.one");
                        } else {
                            string = I18n.translate("container.enchant.lapis.many", o);
                        }

                        Formatting formatting = k >= o ? Formatting.GRAY : Formatting.RED;
                        list.add(formatting + "" + string);
                        if (o == 1) {
                            string = I18n.translate("container.enchant.level.one");
                        } else {
                            string = I18n.translate("container.enchant.level.many", o);
                        }

                        list.add(Formatting.GRAY + "" + string);
                    }
                }

                this.renderTooltip(list, i, j);
                break;
            }
        }
    }

    public void tickEnchantingScreen() {
        ItemStack itemStack = this.menu.getSlot(0).getItem();
        if (!ItemStack.matches(itemStack, this.itemToEnchant)) {
            this.itemToEnchant = itemStack;

            do {
                this.approximatePageAngle = this.approximatePageAngle + (this.random.nextInt(4) - this.random.nextInt(4));
            } while (this.nextPageAngle <= this.approximatePageAngle + 1.0F && this.nextPageAngle >= this.approximatePageAngle - 1.0F);
        }

        this.ticksOpen++;
        this.pageAngle = this.nextPageAngle;
        this.turningSpeed = this.nextTurningSpeed;
        boolean bl = false;

        for (int i = 0; i < 3; i++) {
            if (this.menu.enchantingCosts[i] != 0) {
                bl = true;
            }
        }

        if (bl) {
            this.nextTurningSpeed += 0.2F;
        } else {
            this.nextTurningSpeed -= 0.2F;
        }

        this.nextTurningSpeed = MathHelper.clamp(this.nextTurningSpeed, 0.0F, 1.0F);
        float f = (this.approximatePageAngle - this.nextPageAngle) * 0.4F;
        float g = 0.2F;
        f = MathHelper.clamp(f, -0.2F, 0.2F);
        this.pageRotationSpeed = this.pageRotationSpeed + (f - this.pageRotationSpeed) * 0.9F;
        this.nextPageAngle = this.nextPageAngle + this.pageRotationSpeed;
    }
}

