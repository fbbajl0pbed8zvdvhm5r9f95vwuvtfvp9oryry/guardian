package net.minecraft.client.gui.screens;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class WinScreen extends Screen {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation VIGNETTE_LOCATION = new ResourceLocation("textures/misc/vignette.png");
    private static final Component SECTION_HEADING;
    private static final String NAME_PREFIX = "           ";
    private static final String OBFUSCATE_TOKEN;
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
    private int direction;
    private final LogoRenderer logoRenderer = new LogoRenderer(false);

    public WinScreen(boolean bl, Runnable runnable) {
        super(GameNarrator.NO_TITLE);
        this.poem = bl;
        this.onFinished = runnable;
        if (!bl) {
            this.unmodifiedScrollSpeed = 0.75F;
        } else {
            this.unmodifiedScrollSpeed = 0.5F;
        }

        this.direction = 1;
        this.scrollSpeed = this.unmodifiedScrollSpeed;
    }

    private float calculateScrollSpeed() {
        return this.speedupActive ? this.unmodifiedScrollSpeed * (5.0F + (float)this.speedupModifiers.size() * 15.0F) * (float)this.direction : this.unmodifiedScrollSpeed * (float)this.direction;
    }

    public void tick() {
        this.minecraft.getMusicManager().tick();
        this.minecraft.getSoundManager().tick(false);
        float f = (float)(this.totalScrollLength + this.height + this.height + 24);
        if (this.scroll > f) {
            this.respawn();
        }

    }

    public boolean keyPressed(int i, int j, int k) {
        if (i == 265) {
            this.direction = -1;
        } else if (i != 341 && i != 345) {
            if (i == 32) {
                this.speedupActive = true;
            }
        } else {
            this.speedupModifiers.add(i);
        }

        this.scrollSpeed = this.calculateScrollSpeed();
        return super.keyPressed(i, j, k);
    }

    public boolean keyReleased(int i, int j, int k) {
        if (i == 265) {
            this.direction = 1;
        }

        if (i == 32) {
            this.speedupActive = false;
        } else if (i == 341 || i == 345) {
            this.speedupModifiers.remove(i);
        }

        this.scrollSpeed = this.calculateScrollSpeed();
        return super.keyReleased(i, j, k);
    }

    public void onClose() {
        this.respawn();
    }

    private void respawn() {
        this.onFinished.run();
    }

    protected void init() {
        if (this.lines == null) {
            this.lines = Lists.newArrayList();
            this.centeredLines = new IntOpenHashSet();
            if (this.poem) {
                this.wrapCreditsIO("texts/end.txt", this::addPoemFile);
            }

            this.wrapCreditsIO("texts/credits.json", this::addCreditsFile);
            if (this.poem) {
                this.wrapCreditsIO("texts/postcredits.txt", this::addPoemFile);
            }

            this.totalScrollLength = this.lines.size() * 12;
        }
    }

    private void wrapCreditsIO(String string, CreditsReader creditsReader) {
        try {
            Reader reader = this.minecraft.getResourceManager().openAsReader(new ResourceLocation(string));

            try {
                creditsReader.read(reader);
            } catch (Throwable var7) {
                if (reader != null) {
                    try {
                        reader.close();
                    } catch (Throwable var6) {
                        var7.addSuppressed(var6);
                    }
                }

                throw var7;
            }

            if (reader != null) {
                reader.close();
            }
        } catch (Exception var8) {
            LOGGER.error((String)"Couldn't load credits", (Throwable)var8);
        }

    }

    private void addPoemFile(Reader reader) throws IOException {
        BufferedReader bufferedReader = new BufferedReader(reader);
        RandomSource randomSource = RandomSource.create(8124371L);

        String string;
        int i;
        while((string = bufferedReader.readLine()) != null) {
            String string2;
            String string3;
            for(string = string.replaceAll("PLAYERNAME", this.minecraft.getUser().getName()); (i = string.indexOf(OBFUSCATE_TOKEN)) != -1; string = string2 + ChatFormatting.WHITE + ChatFormatting.OBFUSCATED + "XXXXXXXX".substring(0, randomSource.nextInt(4) + 3) + string3) {
                string2 = string.substring(0, i);
                string3 = string.substring(i + OBFUSCATE_TOKEN.length());
            }

            this.addPoemLines(string);
            this.addEmptyLine();
        }

        for(i = 0; i < 8; ++i) {
            this.addEmptyLine();
        }

    }

    private void addCreditsFile(Reader reader) {
        JsonArray jsonArray = GsonHelper.parseArray(reader);
        Iterator var3 = jsonArray.iterator();

        while(var3.hasNext()) {
            JsonElement jsonElement = (JsonElement)var3.next();
            JsonObject jsonObject = jsonElement.getAsJsonObject();
            String string = jsonObject.get("section").getAsString();
            this.addCreditsLine(SECTION_HEADING, true);
            this.addCreditsLine(Component.literal(string).withStyle(ChatFormatting.YELLOW), true);
            this.addCreditsLine(SECTION_HEADING, true);
            this.addEmptyLine();
            this.addEmptyLine();
            JsonArray jsonArray2 = jsonObject.getAsJsonArray("disciplines");
            Iterator var8 = jsonArray2.iterator();

            while(var8.hasNext()) {
                JsonElement jsonElement2 = (JsonElement)var8.next();
                JsonObject jsonObject2 = jsonElement2.getAsJsonObject();
                String string2 = jsonObject2.get("discipline").getAsString();
                if (StringUtils.isNotEmpty(string2)) {
                    this.addCreditsLine(Component.literal(string2).withStyle(ChatFormatting.YELLOW), true);
                    this.addEmptyLine();
                    this.addEmptyLine();
                }

                JsonArray jsonArray3 = jsonObject2.getAsJsonArray("titles");
                Iterator var13 = jsonArray3.iterator();

                while(var13.hasNext()) {
                    JsonElement jsonElement3 = (JsonElement)var13.next();
                    JsonObject jsonObject3 = jsonElement3.getAsJsonObject();
                    String string3 = jsonObject3.get("title").getAsString();
                    JsonArray jsonArray4 = jsonObject3.getAsJsonArray("names");
                    this.addCreditsLine(Component.literal(string3).withStyle(ChatFormatting.GRAY), false);
                    Iterator var18 = jsonArray4.iterator();

                    while(var18.hasNext()) {
                        JsonElement jsonElement4 = (JsonElement)var18.next();
                        String string4 = jsonElement4.getAsString();
                        this.addCreditsLine(Component.literal("           ").append(string4).withStyle(ChatFormatting.WHITE), false);
                    }

                    this.addEmptyLine();
                    this.addEmptyLine();
                }
            }
        }

    }

    private void addEmptyLine() {
        this.lines.add(FormattedCharSequence.EMPTY);
    }

    private void addPoemLines(String string) {
        this.lines.addAll(this.minecraft.font.split(Component.literal(string), 256));
    }

    private void addCreditsLine(Component component, boolean bl) {
        if (bl) {
            this.centeredLines.add(this.lines.size());
        }

        this.lines.add(component.getVisualOrderText());
    }

    private void renderBg(GuiGraphics guiGraphics) {
        int i = this.width;
        float f = this.scroll * 0.5F;
        int j = true;
        float g = this.scroll / this.unmodifiedScrollSpeed;
        float h = g * 0.02F;
        float k = (float)(this.totalScrollLength + this.height + this.height + 24) / this.unmodifiedScrollSpeed;
        float l = (k - 20.0F - g) * 0.005F;
        if (l < h) {
            h = l;
        }

        if (h > 1.0F) {
            h = 1.0F;
        }

        h *= h;
        h = h * 96.0F / 255.0F;
        guiGraphics.setColor(h, h, h, 1.0F);
        guiGraphics.blit(BACKGROUND_LOCATION, 0, 0, 0, 0.0F, f, i, this.height, 64, 64);
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public void render(GuiGraphics guiGraphics, int i, int j, float f) {
        this.scroll = Math.max(0.0F, this.scroll + f * this.scrollSpeed);
        this.renderBg(guiGraphics);
        int k = this.width / 2 - 128;
        int l = this.height + 50;
        float g = -this.scroll;
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0.0F, g, 0.0F);
        this.logoRenderer.renderLogo(guiGraphics, this.width, 1.0F, l);
        int m = l + 100;

        for(int n = 0; n < this.lines.size(); ++n) {
            if (n == this.lines.size() - 1) {
                float h = (float)m + g - (float)(this.height / 2 - 6);
                if (h < 0.0F) {
                    guiGraphics.pose().translate(0.0F, -h, 0.0F);
                }
            }

            if ((float)m + g + 12.0F + 8.0F > 0.0F && (float)m + g < (float)this.height) {
                FormattedCharSequence formattedCharSequence = (FormattedCharSequence)this.lines.get(n);
                if (this.centeredLines.contains(n)) {
                    guiGraphics.drawCenteredString(this.font, formattedCharSequence, k + 128, m, 16777215);
                } else {
                    guiGraphics.drawString(this.font, formattedCharSequence, k, m, 16777215);
                }
            }

            m += 12;
        }

        guiGraphics.pose().popPose();
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR);
        guiGraphics.blit(VIGNETTE_LOCATION, 0, 0, 0, 0.0F, 0.0F, this.width, this.height, this.width, this.height);
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        super.render(guiGraphics, i, j, f);
    }

    public void removed() {
        this.minecraft.getMusicManager().stopPlaying(Musics.CREDITS);
    }

    public Music getBackgroundMusic() {
        return Musics.CREDITS;
    }

    static {
        SECTION_HEADING = Component.literal("============").withStyle(ChatFormatting.WHITE);
        OBFUSCATE_TOKEN = ChatFormatting.WHITE + ChatFormatting.OBFUSCATED + ChatFormatting.GREEN + ChatFormatting.AQUA;
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    interface CreditsReader {
        void read(Reader var1) throws IOException;
    }
}

