package net.minecraft.client.gui.screen.inventory.menu;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.math.Matrix4f;
import net.minecraft.client.render.model.block.entity.EnchantingTableBookModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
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
        this.textRenderer.draw(this.inventory.getDisplayName().getString(), 12, 5, 4210752);
        this.textRenderer.draw(this.playerInventory.getDisplayName().getString(), 8, this.backgroundHeight - 96 + 2, 4210752);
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
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int k = (this.width - this.backgroundWidth) / 2;
        int l = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(k, l, 0, 0, this.backgroundWidth, this.backgroundHeight);
        GlStateManager.pushMatrix();
        GlStateManager.matrixMode(5889);
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();
        Window window = new Window(this.minecraft);
        GlStateManager.viewport(
            (window.getWidth() - 320) / 2 * window.getScale(),
            (window.getHeight() - 240) / 2 * window.getScale(),
            320 * window.getScale(),
            240 * window.getScale()
        );
        GlStateManager.translatef(-0.34F, 0.23F, 0.0F);
        GlStateManager.multMatrix(Matrix4f.m_73986996(90.0, 1.3333334F, 9.0F, 80.0F));
        float g = 1.0F;
        GlStateManager.matrixMode(5888);
        GlStateManager.loadIdentity();
        Lighting.turnOn();
        GlStateManager.translatef(0.0F, 3.3F, -16.0F);
        GlStateManager.scalef(1.0F, 1.0F, 1.0F);
        float h = 5.0F;
        GlStateManager.scalef(5.0F, 5.0F, 5.0F);
        GlStateManager.rotatef(180.0F, 0.0F, 0.0F, 1.0F);
        this.minecraft.getTextureManager().bind(BOOK_LOCATION);
        GlStateManager.rotatef(20.0F, 1.0F, 0.0F, 0.0F);
        float m = this.turningSpeed + (this.nextTurningSpeed - this.turningSpeed) * f;
        GlStateManager.translatef((1.0F - m) * 0.2F, (1.0F - m) * 0.1F, (1.0F - m) * 0.25F);
        GlStateManager.rotatef(-(1.0F - m) * 90.0F - 90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(180.0F, 1.0F, 0.0F, 0.0F);
        float n = this.pageAngle + (this.nextPageAngle - this.pageAngle) * f + 0.25F;
        float o = this.pageAngle + (this.nextPageAngle - this.pageAngle) * f + 0.75F;
        n = (n - MathHelper.fastFloor(n)) * 1.6F - 0.3F;
        o = (o - MathHelper.fastFloor(o)) * 1.6F - 0.3F;
        if (n < 0.0F) {
            n = 0.0F;
        }

        if (o < 0.0F) {
            o = 0.0F;
        }

        if (n > 1.0F) {
            n = 1.0F;
        }

        if (o > 1.0F) {
            o = 1.0F;
        }

        GlStateManager.enableRescaleNormal();
        BOOK_MODEL.render(null, 0.0F, n, o, m, 0.0F, 0.0625F);
        GlStateManager.disableRescaleNormal();
        Lighting.turnOff();
        GlStateManager.matrixMode(5889);
        GlStateManager.viewport(0, 0, this.minecraft.window.getWidth(), this.minecraft.window.getHeight());
        GlStateManager.popMatrix();
        GlStateManager.matrixMode(5888);
        GlStateManager.popMatrix();
        Lighting.turnOff();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        EnchantingPhrases.getInstance().setSeed(this.menu.seed);
        int p = this.menu.getLapisCount();

        for (int q = 0; q < 3; q++) {
            int r = k + 60;
            int s = r + 20;
            this.drawOffset = 0.0F;
            this.minecraft.getTextureManager().bind(MENU_LOCATION);
            int t = this.menu.enchantingCosts[q];
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            if (t == 0) {
                this.drawTexture(r, l + 14 + 19 * q, 0, 185, 108, 19);
            } else {
                String string = "" + t;
                int u = 86 - this.textRenderer.getWidth(string);
                String string2 = EnchantingPhrases.getInstance().getRandomPhrase(this.textRenderer, u);
                TextRenderer textRenderer = this.minecraft.enchantingPhraseRenderer;
                int v = 6839882;
                if ((p < q + 1 || this.minecraft.player.xpLevel < t) && !this.minecraft.player.abilities.creativeMode) {
                    this.drawTexture(r, l + 14 + 19 * q, 0, 185, 108, 19);
                    this.drawTexture(r + 1, l + 15 + 19 * q, 16 * q, 239, 16, 16);
                    textRenderer.splitAndDraw(string2, s, l + 16 + 19 * q, u, (v & 16711422) >> 1);
                    v = 4226832;
                } else {
                    int w = i - (k + 60);
                    int x = j - (l + 14 + 19 * q);
                    if (w >= 0 && x >= 0 && w < 108 && x < 19) {
                        this.drawTexture(r, l + 14 + 19 * q, 0, 204, 108, 19);
                        v = 16777088;
                    } else {
                        this.drawTexture(r, l + 14 + 19 * q, 0, 166, 108, 19);
                    }

                    this.drawTexture(r + 1, l + 15 + 19 * q, 16 * q, 223, 16, 16);
                    textRenderer.splitAndDraw(string2, s, l + 16 + 19 * q, u, v);
                    v = 8453920;
                }

                textRenderer = this.minecraft.textRenderer;
                textRenderer.drawWithShadow(string, s + 86 - textRenderer.getWidth(string), l + 16 + 19 * q + 7, v);
            }
        }
    }

    @Override
    public void render(int i, int j, float f) {
        f = this.minecraft.getTickDelta();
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
                list.add("" + Formatting.WHITE + Formatting.ITALIC + I18n.translate("container.enchant.clue", enchantment.getName(n)));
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

