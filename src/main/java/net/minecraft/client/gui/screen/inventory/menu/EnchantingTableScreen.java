package net.minecraft.client.gui.screen.inventory.menu;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.Window;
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
import org.lwjgl.util.glu.Project;

@Environment(EnvType.CLIENT)
public class EnchantingTableScreen extends InventoryMenuScreen {
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/enchanting_table.png");
    private static final Identifier BOOK_LOCATION = new Identifier("textures/entity/enchanting_table_book.png");
    private static final EnchantingTableBookModel BOOK_MODEL = new EnchantingTableBookModel();
    private final PlayerInventory playerInventory;
    private Random random = new Random();
    private EnchantingTableMenu menu;
    public int ticksOpen;
    public float nextPageAngle;
    public float pageAngle;
    public float approximatePageAngle;
    public float pageRotationSpeed;
    public float nextTurningSpeed;
    public float turningSpeed;
    ItemStack itemToEnchant;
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
    protected void mouseClicked(int i, int j, int k) {
        super.mouseClicked(i, j, k);
        int l = (this.width - this.backgroundWidth) / 2;
        int m = (this.height - this.backgroundHeight) / 2;

        for (int n = 0; n < 3; n++) {
            int o = i - (l + 60);
            int p = j - (m + 14 + 19 * n);
            if (o >= 0 && p >= 0 && o < 108 && p < 19 && this.menu.onButtonClick(this.minecraft.player, n)) {
                this.minecraft.interactionManager.clickMenuButton(this.menu.networkId, n);
            }
        }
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
        Project.gluPerspective(90.0F, 1.3333334F, 9.0F, 80.0F);
        float g = 1.0F;
        GlStateManager.matrixMode(5888);
        GlStateManager.loadIdentity();
        Lighting.turnOn();
        GlStateManager.translatef(0.0F, 3.3F, -16.0F);
        GlStateManager.scalef(g, g, g);
        float h = 5.0F;
        GlStateManager.scalef(h, h, h);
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
        GlStateManager.viewport(0, 0, this.minecraft.width, this.minecraft.height);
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
            int t = 86;
            String string = EnchantingPhrases.getInstance().getRandomPhrase();
            this.drawOffset = 0.0F;
            this.minecraft.getTextureManager().bind(MENU_LOCATION);
            int u = this.menu.enchantingCosts[q];
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            if (u == 0) {
                this.drawTexture(r, l + 14 + 19 * q, 0, 185, 108, 19);
            } else {
                String string2 = "" + u;
                TextRenderer textRenderer = this.minecraft.enchantingPhraseRenderer;
                int v = 6839882;
                if ((p < q + 1 || this.minecraft.player.xpLevel < u) && !this.minecraft.player.abilities.creativeMode) {
                    this.drawTexture(r, l + 14 + 19 * q, 0, 185, 108, 19);
                    this.drawTexture(r + 1, l + 15 + 19 * q, 16 * q, 239, 16, 16);
                    textRenderer.splitAndDraw(string, s, l + 16 + 19 * q, t, (v & 16711422) >> 1);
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
                    textRenderer.splitAndDraw(string, s, l + 16 + 19 * q, t, v);
                    v = 8453920;
                }

                textRenderer = this.minecraft.textRenderer;
                textRenderer.drawWithShadow(string2, s + 86 - textRenderer.getWidth(string2), l + 16 + 19 * q + 7, v);
            }
        }
    }

    @Override
    public void render(int i, int j, float f) {
        super.render(i, j, f);
        boolean bl = this.minecraft.player.abilities.creativeMode;
        int k = this.menu.getLapisCount();

        for (int l = 0; l < 3; l++) {
            int m = this.menu.enchantingCosts[l];
            int n = this.menu.enchantmentClues[l];
            int o = l + 1;
            if (this.isMouseInRegion(60, 14 + 19 * l, 108, 17, i, j) && m > 0 && n >= 0) {
                List<String> list = Lists.newArrayList();
                if (n >= 0 && Enchantment.byId(n & 0xFF) != null) {
                    String string = Enchantment.byId(n & 0xFF).getName((n & 0xFF00) >> 8);
                    list.add(Formatting.WHITE.toString() + Formatting.ITALIC.toString() + I18n.translate("container.enchant.clue", string));
                }

                if (!bl) {
                    if (n >= 0) {
                        list.add("");
                    }

                    if (this.minecraft.player.xpLevel < m) {
                        list.add(Formatting.RED.toString() + "Level Requirement: " + this.menu.enchantingCosts[l]);
                    } else {
                        String string2 = "";
                        if (o == 1) {
                            string2 = I18n.translate("container.enchant.lapis.one");
                        } else {
                            string2 = I18n.translate("container.enchant.lapis.many", o);
                        }

                        if (k >= o) {
                            list.add(Formatting.GRAY.toString() + "" + string2);
                        } else {
                            list.add(Formatting.RED.toString() + "" + string2);
                        }

                        if (o == 1) {
                            string2 = I18n.translate("container.enchant.level.one");
                        } else {
                            string2 = I18n.translate("container.enchant.level.many", o);
                        }

                        list.add(Formatting.GRAY.toString() + "" + string2);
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
        f = MathHelper.clamp(f, -g, g);
        this.pageRotationSpeed = this.pageRotationSpeed + (f - this.pageRotationSpeed) * 0.9F;
        this.nextPageAngle = this.nextPageAngle + this.pageRotationSpeed;
    }
}

