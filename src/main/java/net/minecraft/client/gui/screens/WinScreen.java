package net.minecraft.client.gui.screens;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.GsonHelper;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class WinScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final ResourceLocation LOGO_LOCATION = new ResourceLocation("textures/gui/title/minecraft.png");
    private static final ResourceLocation EDITION_LOCATION = new ResourceLocation("textures/gui/title/edition.png");
    private static final ResourceLocation VIGNETTE_LOCATION = new ResourceLocation("textures/misc/vignette.png");
    private static final Component SECTION_HEADING = new TextComponent("============").withStyle(ChatFormatting.WHITE);
    private static final String NAME_PREFIX = "           ";
    private static final String OBFUSCATE_TOKEN = "" + ChatFormatting.WHITE + ChatFormatting.OBFUSCATED + ChatFormatting.GREEN + ChatFormatting.AQUA;
    private static final int LOGO_WIDTH = 274;
    private static final float SPEEDUP_FACTOR = 5.0F;
    private static final float SPEEDUP_FACTOR_FAST = 15.0F;
    private final boolean poem;
    private final Runnable onFinished;
    private float scroll;
    private List<FormattedCharSequence> lines;
    private IntSet centeredLines;
    private int totalScrollLength;
    private boolean speedupActive;
    private final IntSet speedupModifiers = new IntOpenHashSet();
    private float scrollSpeed;
    private final float unmodifiedScrollSpeed;

    public WinScreen(boolean bl, Runnable runnable) {
        super(NarratorChatListener.NO_TITLE);
        this.poem = bl;
        this.onFinished = runnable;
        if (!bl) {
            this.unmodifiedScrollSpeed = 0.75F;
        } else {
            this.unmodifiedScrollSpeed = 0.5F;
        }

        this.scrollSpeed = this.unmodifiedScrollSpeed;
    }

    private float calculateScrollSpeed() {
        return this.speedupActive ? this.unmodifiedScrollSpeed * (5.0F + this.speedupModifiers.size() * 15.0F) : this.unmodifiedScrollSpeed;
    }

    @Override
    public void tick() {
        this.minecraft.getMusicManager().tick();
        this.minecraft.getSoundManager().tick(false);
        float f = this.totalScrollLength + this.height + this.height + 24;
        if (this.scroll > f) {
            this.respawn();
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 341 || keyCode == 345) {
            this.speedupModifiers.add(keyCode);
        } else if (keyCode == 32) {
            this.speedupActive = true;
        }

        this.scrollSpeed = this.calculateScrollSpeed();
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 32) {
            this.speedupActive = false;
        } else if (keyCode == 341 || keyCode == 345) {
            this.speedupModifiers.remove(keyCode);
        }

        this.scrollSpeed = this.calculateScrollSpeed();
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public void onClose() {
        this.respawn();
    }

    private void respawn() {
        this.onFinished.run();
        this.minecraft.setScreen(null);
    }

    @Override
    protected void init() {
        if (this.lines == null) {
            this.lines = Lists.newArrayList();
            this.centeredLines = new IntOpenHashSet();
            Resource resource = null;

            try {
                if (this.poem) {
                    resource = this.minecraft.getResourceManager().getResource(new ResourceLocation("texts/end.txt"));
                    InputStream inputStream = resource.getInputStream();
                    BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
                    Random random = new Random(8124371L);

                    String string;
                    while ((string = bufferedReader.readLine()) != null) {
                        string = string.replaceAll("PLAYERNAME", this.minecraft.getUser().getName());

                        int i;
                        while ((i = string.indexOf(OBFUSCATE_TOKEN)) != -1) {
                            String string2 = string.substring(0, i);
                            String string3 = string.substring(i + OBFUSCATE_TOKEN.length());
                            string = string2 + ChatFormatting.WHITE + ChatFormatting.OBFUSCATED + "XXXXXXXX".substring(0, random.nextInt(4) + 3) + string3;
                        }

                        this.addPoemLines(string);
                        this.addEmptyLine();
                    }

                    inputStream.close();

                    for (int j = 0; j < 8; j++) {
                        this.addEmptyLine();
                    }
                }

                resource = this.minecraft.getResourceManager().getResource(new ResourceLocation("texts/credits.json"));
                JsonArray jsonArray = GsonHelper.parseArray(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8));

                for (JsonElement jsonElement : jsonArray.getAsJsonArray()) {
                    JsonObject jsonObject = jsonElement.getAsJsonObject();
                    String string4 = jsonObject.get("section").getAsString();
                    this.addCreditsLine(SECTION_HEADING, true);
                    this.addCreditsLine(new TextComponent(string4).withStyle(ChatFormatting.YELLOW), true);
                    this.addCreditsLine(SECTION_HEADING, true);
                    this.addEmptyLine();
                    this.addEmptyLine();

                    for (JsonElement jsonElement2 : jsonObject.getAsJsonArray("titles")) {
                        JsonObject jsonObject2 = jsonElement2.getAsJsonObject();
                        String string5 = jsonObject2.get("title").getAsString();
                        JsonArray jsonArray4 = jsonObject2.getAsJsonArray("names");
                        this.addCreditsLine(new TextComponent(string5).withStyle(ChatFormatting.GRAY), false);

                        for (JsonElement jsonElement3 : jsonArray4) {
                            String string6 = jsonElement3.getAsString();
                            this.addCreditsLine(new TextComponent("           ").append(string6).withStyle(ChatFormatting.WHITE), false);
                        }

                        this.addEmptyLine();
                        this.addEmptyLine();
                    }
                }

                this.totalScrollLength = this.lines.size() * 12;
            } catch (Exception exception) {
                LOGGER.error("Couldn't load credits", exception);
            } finally {
                IOUtils.closeQuietly(resource);
            }
        }
    }

    private void addEmptyLine() {
        this.lines.add(FormattedCharSequence.EMPTY);
    }

    private void addPoemLines(String string) {
        this.lines.addAll(this.minecraft.font.split(new TextComponent(string), 274));
    }

    private void addCreditsLine(Component component, boolean bl) {
        if (bl) {
            this.centeredLines.add(this.lines.size());
        }

        this.lines.add(component.getVisualOrderText());
    }

    private void renderBg() {
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, GuiComponent.BACKGROUND_LOCATION);
        int i = this.width;
        float f = -this.scroll * 0.5F;
        float g = this.height - 0.5F * this.scroll;
        float h = 0.015625F;
        float j = this.scroll / this.unmodifiedScrollSpeed;
        float k = j * 0.02F;
        float l = (this.totalScrollLength + this.height + this.height + 24) / this.unmodifiedScrollSpeed;
        float m = (l - 20.0F - j) * 0.005F;
        if (m < k) {
            k = m;
        }

        if (k > 1.0F) {
            k = 1.0F;
        }

        k *= k;
        k = k * 96.0F / 255.0F;
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        bufferBuilder.vertex(0.0, this.height, this.getBlitOffset()).uv(0.0F, f * 0.015625F).color(k, k, k, 1.0F).endVertex();
        bufferBuilder.vertex(i, this.height, this.getBlitOffset()).uv(i * 0.015625F, f * 0.015625F).color(k, k, k, 1.0F).endVertex();
        bufferBuilder.vertex(i, 0.0, this.getBlitOffset()).uv(i * 0.015625F, g * 0.015625F).color(k, k, k, 1.0F).endVertex();
        bufferBuilder.vertex(0.0, 0.0, this.getBlitOffset()).uv(0.0F, g * 0.015625F).color(k, k, k, 1.0F).endVertex();
        tesselator.end();
    }

    @Override
    public void render(PoseStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        this.scroll = this.scroll + partialTicks * this.scrollSpeed;
        this.renderBg();
        int i = this.width / 2 - 137;
        int j = this.height + 50;
        float f = -this.scroll;
        matrixStack.pushPose();
        matrixStack.translate(0.0, f, 0.0);
        RenderSystem.setShaderTexture(0, LOGO_LOCATION);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableBlend();
        this.blitOutlineBlack(i, j, (integer, integer2) -> {
            this.blit(matrixStack, integer + 0, integer2, 0, 0, 155, 44);
            this.blit(matrixStack, integer + 155, integer2, 0, 45, 155, 44);
        });
        RenderSystem.disableBlend();
        RenderSystem.setShaderTexture(0, EDITION_LOCATION);
        blit(matrixStack, i + 88, j + 37, 0.0F, 0.0F, 98, 14, 128, 16);
        int k = j + 100;

        for (int l = 0; l < this.lines.size(); l++) {
            if (l == this.lines.size() - 1) {
                float g = k + f - (this.height / 2 - 6);
                if (g < 0.0F) {
                    matrixStack.translate(0.0, -g, 0.0);
                }
            }

            if (k + f + 12.0F + 8.0F > 0.0F && k + f < this.height) {
                FormattedCharSequence formattedCharSequence = this.lines.get(l);
                if (this.centeredLines.contains(l)) {
                    this.font.drawShadow(matrixStack, formattedCharSequence, i + (274 - this.font.width(formattedCharSequence)) / 2, k, 16777215);
                } else {
                    this.font.drawShadow(matrixStack, formattedCharSequence, i, k, 16777215);
                }
            }

            k += 12;
        }

        matrixStack.popPose();
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, VIGNETTE_LOCATION);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR);
        int m = this.width;
        int n = this.height;
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        bufferBuilder.vertex(0.0, n, this.getBlitOffset()).uv(0.0F, 1.0F).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferBuilder.vertex(m, n, this.getBlitOffset()).uv(1.0F, 1.0F).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferBuilder.vertex(m, 0.0, this.getBlitOffset()).uv(1.0F, 0.0F).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferBuilder.vertex(0.0, 0.0, this.getBlitOffset()).uv(0.0F, 0.0F).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        tesselator.end();
        RenderSystem.disableBlend();
        super.render(matrixStack, mouseX, mouseY, partialTicks);
    }
}

