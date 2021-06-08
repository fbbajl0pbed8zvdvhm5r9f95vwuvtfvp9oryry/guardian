package net.minecraft.client.gui.screens.inventory;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.BookModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

@Environment(EnvType.CLIENT)
public class EnchantmentScreen extends AbstractContainerScreen<EnchantmentMenu> {
    /**
     * The ResourceLocation containing the Enchantment GUI texture location
     */
    private static final ResourceLocation ENCHANTING_TABLE_LOCATION = new ResourceLocation("textures/gui/container/enchanting_table.png");
    /**
     * The ResourceLocation containing the texture for the Book rendered above the enchantment table
     */
    private static final ResourceLocation ENCHANTING_BOOK_LOCATION = new ResourceLocation("textures/entity/enchanting_table_book.png");
    /**
     * A Random instance for use with the enchantment gui
     */
    private final Random random = new Random();
    private BookModel bookModel;
    public int time;
    public float flip;
    public float oFlip;
    public float flipT;
    public float flipA;
    public float open;
    public float oOpen;
    private ItemStack last = ItemStack.EMPTY;

    public EnchantmentScreen(EnchantmentMenu enchantmentMenu, Inventory playerInventory, Component title) {
        super(enchantmentMenu, playerInventory, title);
    }

    @Override
    protected void init() {
        super.init();
        this.bookModel = new BookModel(this.minecraft.getEntityModels().bakeLayer(ModelLayers.BOOK));
    }

    @Override
    public void tick() {
        super.tick();
        this.tickBook();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int i = (this.width - this.imageWidth) / 2;
        int j = (this.height - this.imageHeight) / 2;

        for (int k = 0; k < 3; k++) {
            double d = mouseX - (i + 60);
            double e = mouseY - (j + 14 + 19 * k);
            if (d >= 0.0 && e >= 0.0 && d < 108.0 && e < 19.0 && this.menu.clickMenuButton(this.minecraft.player, k)) {
                this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, k);
                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderBg(PoseStack matrixStack, float partialTicks, int x, int y) {
        Lighting.setupForFlatItems();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, ENCHANTING_TABLE_LOCATION);
        int i = (this.width - this.imageWidth) / 2;
        int j = (this.height - this.imageHeight) / 2;
        this.blit(matrixStack, i, j, 0, 0, this.imageWidth, this.imageHeight);
        int k = (int)this.minecraft.getWindow().getGuiScale();
        RenderSystem.viewport((this.width - 320) / 2 * k, (this.height - 240) / 2 * k, 320 * k, 240 * k);
        Matrix4f matrix4f = Matrix4f.createTranslateMatrix(-0.34F, 0.23F, 0.0F);
        matrix4f.multiply(Matrix4f.perspective(90.0, 1.3333334F, 9.0F, 80.0F));
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(matrix4f);
        matrixStack.pushPose();
        PoseStack.Pose pose = matrixStack.last();
        pose.pose().setIdentity();
        pose.normal().setIdentity();
        matrixStack.translate(0.0, 3.3F, 1984.0);
        float f = 5.0F;
        matrixStack.scale(5.0F, 5.0F, 5.0F);
        matrixStack.mulPose(Vector3f.ZP.rotationDegrees(180.0F));
        matrixStack.mulPose(Vector3f.XP.rotationDegrees(20.0F));
        float g = Mth.lerp(partialTicks, this.oOpen, this.open);
        matrixStack.translate((1.0F - g) * 0.2F, (1.0F - g) * 0.1F, (1.0F - g) * 0.25F);
        float h = -(1.0F - g) * 90.0F - 90.0F;
        matrixStack.mulPose(Vector3f.YP.rotationDegrees(h));
        matrixStack.mulPose(Vector3f.XP.rotationDegrees(180.0F));
        float l = Mth.lerp(partialTicks, this.oFlip, this.flip) + 0.25F;
        float m = Mth.lerp(partialTicks, this.oFlip, this.flip) + 0.75F;
        l = (l - Mth.fastFloor(l)) * 1.6F - 0.3F;
        m = (m - Mth.fastFloor(m)) * 1.6F - 0.3F;
        if (l < 0.0F) {
            l = 0.0F;
        }

        if (m < 0.0F) {
            m = 0.0F;
        }

        if (l > 1.0F) {
            l = 1.0F;
        }

        if (m > 1.0F) {
            m = 1.0F;
        }

        this.bookModel.setupAnim(0.0F, l, m, g);
        MultiBufferSource.BufferSource bufferSource = MultiBufferSource.immediate(Tesselator.getInstance().getBuilder());
        VertexConsumer vertexConsumer = bufferSource.getBuffer(this.bookModel.renderType(ENCHANTING_BOOK_LOCATION));
        this.bookModel.renderToBuffer(matrixStack, vertexConsumer, 15728880, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        bufferSource.endBatch();
        matrixStack.popPose();
        RenderSystem.viewport(0, 0, this.minecraft.getWindow().getWidth(), this.minecraft.getWindow().getHeight());
        RenderSystem.restoreProjectionMatrix();
        Lighting.setupFor3DItems();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        EnchantmentNames.getInstance().initSeed(this.menu.getEnchantmentSeed());
        int n = this.menu.getGoldCount();

        for (int o = 0; o < 3; o++) {
            int p = i + 60;
            int q = p + 20;
            this.setBlitOffset(0);
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderTexture(0, ENCHANTING_TABLE_LOCATION);
            int r = this.menu.costs[o];
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            if (r == 0) {
                this.blit(matrixStack, p, j + 14 + 19 * o, 0, 185, 108, 19);
            } else {
                String string = r + "";
                int s = 86 - this.font.width(string);
                FormattedText formattedText = EnchantmentNames.getInstance().getRandomName(this.font, s);
                int t = 6839882;
                if ((n < o + 1 || this.minecraft.player.experienceLevel < r) && !this.minecraft.player.getAbilities().instabuild) {
                    this.blit(matrixStack, p, j + 14 + 19 * o, 0, 185, 108, 19);
                    this.blit(matrixStack, p + 1, j + 15 + 19 * o, 16 * o, 239, 16, 16);
                    this.font.drawWordWrap(formattedText, q, j + 16 + 19 * o, s, (t & 16711422) >> 1);
                    t = 4226832;
                } else {
                    int u = x - (i + 60);
                    int v = y - (j + 14 + 19 * o);
                    if (u >= 0 && v >= 0 && u < 108 && v < 19) {
                        this.blit(matrixStack, p, j + 14 + 19 * o, 0, 204, 108, 19);
                        t = 16777088;
                    } else {
                        this.blit(matrixStack, p, j + 14 + 19 * o, 0, 166, 108, 19);
                    }

                    this.blit(matrixStack, p + 1, j + 15 + 19 * o, 16 * o, 223, 16, 16);
                    this.font.drawWordWrap(formattedText, q, j + 16 + 19 * o, s, t);
                    t = 8453920;
                }

                this.font.drawShadow(matrixStack, string, q + 86 - this.font.width(string), j + 16 + 19 * o + 7, t);
            }
        }
    }

    @Override
    public void render(PoseStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        partialTicks = this.minecraft.getFrameTime();
        this.renderBackground(matrixStack);
        super.render(matrixStack, mouseX, mouseY, partialTicks);
        this.renderTooltip(matrixStack, mouseX, mouseY);
        boolean bl = this.minecraft.player.getAbilities().instabuild;
        int i = this.menu.getGoldCount();

        for (int j = 0; j < 3; j++) {
            int k = this.menu.costs[j];
            Enchantment enchantment = Enchantment.byId(this.menu.enchantClue[j]);
            int l = this.menu.levelClue[j];
            int m = j + 1;
            if (this.isHovering(60, 14 + 19 * j, 108, 17, mouseX, mouseY) && k > 0 && l >= 0 && enchantment != null) {
                List<Component> list = Lists.newArrayList();
                list.add(new TranslatableComponent("container.enchant.clue", enchantment.getFullname(l)).withStyle(ChatFormatting.WHITE));
                if (!bl) {
                    list.add(TextComponent.EMPTY);
                    if (this.minecraft.player.experienceLevel < k) {
                        list.add(new TranslatableComponent("container.enchant.level.requirement", this.menu.costs[j]).withStyle(ChatFormatting.RED));
                    } else {
                        MutableComponent mutableComponent;
                        if (m == 1) {
                            mutableComponent = new TranslatableComponent("container.enchant.lapis.one");
                        } else {
                            mutableComponent = new TranslatableComponent("container.enchant.lapis.many", m);
                        }

                        list.add(mutableComponent.withStyle(i >= m ? ChatFormatting.GRAY : ChatFormatting.RED));
                        MutableComponent mutableComponent3;
                        if (m == 1) {
                            mutableComponent3 = new TranslatableComponent("container.enchant.level.one");
                        } else {
                            mutableComponent3 = new TranslatableComponent("container.enchant.level.many", m);
                        }

                        list.add(mutableComponent3.withStyle(ChatFormatting.GRAY));
                    }
                }

                this.renderComponentTooltip(matrixStack, list, mouseX, mouseY);
                break;
            }
        }
    }

    public void tickBook() {
        ItemStack itemStack = this.menu.getSlot(0).getItem();
        if (!ItemStack.matches(itemStack, this.last)) {
            this.last = itemStack;

            do {
                this.flipT = this.flipT + (this.random.nextInt(4) - this.random.nextInt(4));
            } while (this.flip <= this.flipT + 1.0F && this.flip >= this.flipT - 1.0F);
        }

        this.time++;
        this.oFlip = this.flip;
        this.oOpen = this.open;
        boolean bl = false;

        for (int i = 0; i < 3; i++) {
            if (this.menu.costs[i] != 0) {
                bl = true;
            }
        }

        if (bl) {
            this.open += 0.2F;
        } else {
            this.open -= 0.2F;
        }

        this.open = Mth.clamp(this.open, 0.0F, 1.0F);
        float f = (this.flipT - this.flip) * 0.4F;
        float g = 0.2F;
        f = Mth.clamp(f, -0.2F, 0.2F);
        this.flipA = this.flipA + (f - this.flipA) * 0.9F;
        this.flip = this.flip + this.flipA;
    }
}

