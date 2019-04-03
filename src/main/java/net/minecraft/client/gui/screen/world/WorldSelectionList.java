package net.minecraft.client.gui.screen.world;

import com.google.common.hash.Hashing;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.FatalErrorScreen;
import net.minecraft.client.gui.screen.ProgressScreen;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Formatting;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_8714735;
import net.minecraft.unmapped.C_9764232;
import net.minecraft.util.Utils;
import net.minecraft.world.WorldData;
import net.minecraft.world.storage.AlphaWorldStorage;
import net.minecraft.world.storage.WorldSaveInfo;
import net.minecraft.world.storage.WorldStorageSource;
import net.minecraft.world.storage.exception.WorldStorageException;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class WorldSelectionList extends EntryListWidget<WorldSelectionList.C_8357738> {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final DateFormat f_3736964 = new SimpleDateFormat();
    private static final Identifier f_8122574 = new Identifier("textures/misc/unknown_server.png");
    private static final Identifier f_1972223 = new Identifier("textures/gui/world_selection.png");
    private final SelectWorldScreen screen;
    @Nullable
    private List<WorldSaveInfo> f_8436787;

    public WorldSelectionList(
        SelectWorldScreen selectWorldScreen,
        Minecraft minecraft,
        int i,
        int j,
        int k,
        int l,
        int m,
        Supplier<String> supplier,
        @Nullable WorldSelectionList worldSelectionList
    ) {
        super(minecraft, i, j, k, l, m);
        this.screen = selectWorldScreen;
        if (worldSelectionList != null) {
            this.f_8436787 = worldSelectionList.f_8436787;
        }

        this.load(supplier, false);
    }

    public void load(Supplier<String> supplier, boolean bl) {
        this.clear();
        WorldStorageSource worldStorageSource = this.minecraft.getWorldStorageSource();
        if (this.f_8436787 == null || bl) {
            try {
                this.f_8436787 = worldStorageSource.getAll();
            } catch (WorldStorageException worldStorageException) {
                LOGGER.error("Couldn't load level list", worldStorageException);
                this.minecraft.openScreen(new FatalErrorScreen(new TranslatableText("selectWorld.unable_to_load"), worldStorageException.getMessage()));
                return;
            }

            Collections.sort(this.f_8436787);
        }

        String string = supplier.get().toLowerCase(Locale.ROOT);

        for (WorldSaveInfo worldSaveInfo : this.f_8436787) {
            if (worldSaveInfo.getName().toLowerCase(Locale.ROOT).contains(string) || worldSaveInfo.getSaveName().toLowerCase(Locale.ROOT).contains(string)) {
                this.add(new WorldSelectionList.C_8357738(this, worldSaveInfo, this.minecraft.getWorldStorageSource()));
            }
        }
    }

    @Override
    protected int m_2063474() {
        return super.m_2063474() + 20;
    }

    @Override
    public int getRowWidth() {
        return super.getRowWidth() + 50;
    }

    @Override
    protected boolean m_8025042() {
        return this.screen.getFocused() == this;
    }

    public void setSelected(@Nullable WorldSelectionList.C_8357738 c_8357738) {
        super.setSelected(c_8357738);
        if (c_8357738 != null) {
            WorldSaveInfo worldSaveInfo = c_8357738.f_4787648;
            NarratorChatListener.INSTANCE
                .m_5113231(
                    new TranslatableText(
                            "narrator.select",
                            new TranslatableText(
                                "narrator.select.world",
                                worldSaveInfo.getName(),
                                new Date(worldSaveInfo.getLastPlayed()),
                                worldSaveInfo.isHardcore()
                                    ? I18n.translate("gameMode.hardcore")
                                    : I18n.translate("gameMode." + worldSaveInfo.getGameMode().getKey()),
                                worldSaveInfo.areCheatsEnabled() ? I18n.translate("selectWorld.cheats") : "",
                                worldSaveInfo.getVersionName()
                            )
                        )
                        .getString()
                );
        }
    }

    @Override
    protected void m_5530595(int i) {
        super.m_5530595(i);
        this.screen.m_4849118(true);
    }

    public Optional<WorldSelectionList.C_8357738> m_7418614() {
        return Optional.ofNullable(this.getSelected());
    }

    public SelectWorldScreen getScreen() {
        return this.screen;
    }

    @Environment(EnvType.CLIENT)
    public final class C_8357738 extends EntryListWidget.Entry<WorldSelectionList.C_8357738> implements AutoCloseable {
        private final Minecraft f_3268950;
        private final SelectWorldScreen f_8059585;
        private final WorldSaveInfo f_4787648;
        private final Identifier f_1447482;
        private File f_6454154;
        @Nullable
        private final DynamicTexture f_6181821;
        private long f_2681107;

        public C_8357738(WorldSelectionList worldSelectionList2, WorldSaveInfo worldSaveInfo, WorldStorageSource worldStorageSource) {
            this.list = worldSelectionList2;
            this.f_8059585 = worldSelectionList2.getScreen();
            this.f_4787648 = worldSaveInfo;
            this.f_3268950 = Minecraft.getInstance();
            this.f_1447482 = new Identifier("worlds/" + Hashing.sha1().hashUnencodedChars(worldSaveInfo.getSaveName()) + "/icon");
            this.f_6454154 = worldStorageSource.getFile(worldSaveInfo.getSaveName(), "icon.png");
            if (!this.f_6454154.isFile()) {
                this.f_6454154 = null;
            }

            this.f_6181821 = this.m_7742045();
        }

        @Override
        public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            String string = this.f_4787648.getName();
            String string2 = this.f_4787648.getSaveName() + " (" + WorldSelectionList.f_3736964.format(new Date(this.f_4787648.getLastPlayed())) + ")";
            if (StringUtils.isEmpty(string)) {
                string = I18n.translate("selectWorld.world") + " " + (i + 1);
            }

            String string3 = "";
            if (this.f_4787648.isSameVersion()) {
                string3 = I18n.translate("selectWorld.conversion") + " " + string3;
            } else {
                string3 = I18n.translate("gameMode." + this.f_4787648.getGameMode().getKey());
                if (this.f_4787648.isHardcore()) {
                    string3 = Formatting.DARK_RED + I18n.translate("gameMode.hardcore") + Formatting.RESET;
                }

                if (this.f_4787648.areCheatsEnabled()) {
                    string3 = string3 + ", " + I18n.translate("selectWorld.cheats");
                }

                String string4 = this.f_4787648.getVersionName().getFormattedString();
                if (this.f_4787648.markInWorldList()) {
                    if (this.f_4787648.isTooNew()) {
                        string3 = string3 + ", " + I18n.translate("selectWorld.version") + " " + Formatting.RED + string4 + Formatting.RESET;
                    } else {
                        string3 = string3 + ", " + I18n.translate("selectWorld.version") + " " + Formatting.ITALIC + string4 + Formatting.RESET;
                    }
                } else {
                    string3 = string3 + ", " + I18n.translate("selectWorld.version") + " " + string4;
                }
            }

            this.f_3268950.textRenderer.draw(string, k + 32 + 3, j + 1, 16777215);
            this.f_3268950.textRenderer.draw(string2, k + 32 + 3, j + 9 + 3, 8421504);
            this.f_3268950.textRenderer.draw(string3, k + 32 + 3, j + 9 + 9 + 3, 8421504);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.f_3268950.getTextureManager().bind(this.f_6181821 != null ? this.f_1447482 : WorldSelectionList.f_8122574);
            GlStateManager.enableBlend();
            GuiElement.blit(k, j, 0.0F, 0.0F, 32, 32, 32, 32);
            GlStateManager.disableBlend();
            if (this.f_3268950.options.touchscreen || bl) {
                this.f_3268950.getTextureManager().bind(WorldSelectionList.f_1972223);
                GuiElement.fill(k, j, k + 32, j + 32, -1601138544);
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                int p = n - k;
                int q = p < 32 ? 32 : 0;
                if (this.f_4787648.markInWorldList()) {
                    GuiElement.blit(k, j, 32.0F, q, 32, 32, 256, 256);
                    if (this.f_4787648.isOldCustomizedWorld()) {
                        GuiElement.blit(k, j, 96.0F, q, 32, 32, 256, 256);
                        if (p < 32) {
                            Text text = new TranslatableText("selectWorld.tooltip.unsupported", this.f_4787648.getVersionName()).setFormatting(Formatting.RED);
                            this.f_8059585.setTooltip(this.f_3268950.textRenderer.insertLineBreaks(text.getFormattedString(), 175));
                        }
                    } else if (this.f_4787648.isTooNew()) {
                        GuiElement.blit(k, j, 96.0F, q, 32, 32, 256, 256);
                        if (p < 32) {
                            this.f_8059585
                                .setTooltip(
                                    Formatting.RED
                                        + I18n.translate("selectWorld.tooltip.fromNewerVersion1")
                                        + "\n"
                                        + Formatting.RED
                                        + I18n.translate("selectWorld.tooltip.fromNewerVersion2")
                                );
                        }
                    } else if (!SharedConstants.m_0171173().isStable()) {
                        GuiElement.blit(k, j, 64.0F, q, 32, 32, 256, 256);
                        if (p < 32) {
                            this.f_8059585
                                .setTooltip(
                                    Formatting.GOLD
                                        + I18n.translate("selectWorld.tooltip.snapshot1")
                                        + "\n"
                                        + Formatting.GOLD
                                        + I18n.translate("selectWorld.tooltip.snapshot2")
                                );
                        }
                    }
                } else {
                    GuiElement.blit(k, j, 0.0F, q, 32, 32, 256, 256);
                }
            }
        }

        @Override
        public boolean mouseClicked(double d, double e, int i) {
            WorldSelectionList.this.setSelected(this);
            this.f_8059585.m_4849118(WorldSelectionList.this.m_7418614().isPresent());
            if (d - WorldSelectionList.this.m_6865243() <= 32.0) {
                this.m_2046824();
                return true;
            } else if (Utils.getTimeMillis() - this.f_2681107 < 250L) {
                this.m_2046824();
                return true;
            } else {
                this.f_2681107 = Utils.getTimeMillis();
                return false;
            }
        }

        public void m_2046824() {
            if (this.f_4787648.isOutdated() || this.f_4787648.isOldCustomizedWorld()) {
                Text text = new TranslatableText("selectWorld.backupQuestion");
                Text text2 = new TranslatableText(
                    "selectWorld.backupWarning", this.f_4787648.getVersionName().getFormattedString(), SharedConstants.m_0171173().getName()
                );
                if (this.f_4787648.isOldCustomizedWorld()) {
                    text = new TranslatableText("selectWorld.backupQuestion.customized");
                    text2 = new TranslatableText("selectWorld.backupWarning.customized");
                }

                this.f_3268950.openScreen(new C_8714735(this.f_8059585, bl -> {
                    if (bl) {
                        String string = this.f_4787648.getSaveName();
                        EditWorldScreen.m_9348861(this.f_3268950.getWorldStorageSource(), string);
                    }

                    this.m_5435951();
                }, text, text2));
            } else if (this.f_4787648.isTooNew()) {
                this.f_3268950
                    .openScreen(
                        new ConfirmScreen(
                            (bl, i) -> {
                                if (bl) {
                                    try {
                                        this.m_5435951();
                                    } catch (Exception exception) {
                                        WorldSelectionList.LOGGER.error("Failure to open 'future world'", exception);
                                        this.f_3268950
                                            .openScreen(
                                                new C_9764232(
                                                    () -> this.f_3268950.openScreen(this.f_8059585),
                                                    new TranslatableText("selectWorld.futureworld.error.title"),
                                                    new TranslatableText("selectWorld.futureworld.error.text")
                                                )
                                            );
                                    }
                                } else {
                                    this.f_3268950.openScreen(this.f_8059585);
                                }
                            },
                            new TranslatableText("selectWorld.versionQuestion"),
                            new TranslatableText("selectWorld.versionWarning", this.f_4787648.getVersionName().getFormattedString()),
                            I18n.translate("selectWorld.versionJoinButton"),
                            I18n.translate("gui.cancel"),
                            0
                        )
                    );
            } else {
                this.m_5435951();
            }
        }

        public void m_0976824() {
            this.f_3268950
                .openScreen(
                    new ConfirmScreen(
                        (bl, i) -> {
                            if (bl) {
                                this.f_3268950.openScreen(new ProgressScreen());
                                WorldStorageSource worldStorageSource = this.f_3268950.getWorldStorageSource();
                                worldStorageSource.delete(this.f_4787648.getSaveName());
                                WorldSelectionList.this.load(() -> this.f_8059585.f_8575388.getText(), true);
                            }

                            this.f_3268950.openScreen(this.f_8059585);
                        },
                        new TranslatableText("selectWorld.deleteQuestion"),
                        new TranslatableText("selectWorld.deleteWarning", this.f_4787648.getName()),
                        I18n.translate("selectWorld.deleteButton"),
                        I18n.translate("gui.cancel"),
                        0
                    )
                );
        }

        public void m_3983741() {
            this.f_3268950.openScreen(new EditWorldScreen((bl, i) -> {
                if (bl) {
                    WorldSelectionList.this.load(() -> this.f_8059585.f_8575388.getText(), true);
                }

                this.f_3268950.openScreen(this.f_8059585);
            }, this.f_4787648.getSaveName()));
        }

        public void m_3178799() {
            try {
                this.f_3268950.openScreen(new ProgressScreen());
                CreateWorldScreen createWorldScreen = new CreateWorldScreen(this.f_8059585);
                AlphaWorldStorage alphaWorldStorage = this.f_3268950.getWorldStorageSource().get(this.f_4787648.getSaveName(), null);
                WorldData worldData = alphaWorldStorage.m_1613201();
                if (worldData != null) {
                    createWorldScreen.copyWorld(worldData);
                    if (this.f_4787648.isOldCustomizedWorld()) {
                        this.f_3268950
                            .openScreen(
                                new ConfirmScreen(
                                    (bl, i) -> {
                                        if (bl) {
                                            this.f_3268950.openScreen(createWorldScreen);
                                        } else {
                                            this.f_3268950.openScreen(this.f_8059585);
                                        }
                                    },
                                    new TranslatableText("selectWorld.recreate.customized.title"),
                                    new TranslatableText("selectWorld.recreate.customized.text"),
                                    I18n.translate("gui.proceed"),
                                    I18n.translate("gui.cancel"),
                                    0
                                )
                            );
                    } else {
                        this.f_3268950.openScreen(createWorldScreen);
                    }
                }
            } catch (Exception exception) {
                WorldSelectionList.LOGGER.error("Unable to recreate world", exception);
                this.f_3268950
                    .openScreen(
                        new C_9764232(
                            () -> this.f_3268950.openScreen(this.f_8059585),
                            new TranslatableText("selectWorld.recreate.error.title"),
                            new TranslatableText("selectWorld.recreate.error.text")
                        )
                    );
            }
        }

        private void m_5435951() {
            this.f_3268950.getSoundManager().play(SimpleSoundInstance.of(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            if (this.f_3268950.getWorldStorageSource().exists(this.f_4787648.getSaveName())) {
                this.f_3268950.startGame(this.f_4787648.getSaveName(), this.f_4787648.getName(), null);
            }
        }

        @Nullable
        private DynamicTexture m_7742045() {
            boolean bl = this.f_6454154 != null && this.f_6454154.isFile();
            if (bl) {
                try (InputStream inputStream = new FileInputStream(this.f_6454154)) {
                    NativeImage nativeImage = NativeImage.read(inputStream);
                    Validate.validState(nativeImage.getWidth() == 64, "Must be 64 pixels wide");
                    Validate.validState(nativeImage.getHeight() == 64, "Must be 64 pixels high");
                    DynamicTexture dynamicTexture = new DynamicTexture(nativeImage);
                    this.f_3268950.getTextureManager().register(this.f_1447482, dynamicTexture);
                    return dynamicTexture;
                } catch (Throwable throwable) {
                    WorldSelectionList.LOGGER.error("Invalid icon for world {}", this.f_4787648.getSaveName(), throwable);
                    this.f_6454154 = null;
                    return null;
                }
            } else {
                this.f_3268950.getTextureManager().close(this.f_1447482);
                return null;
            }
        }

        @Override
        public void close() {
            if (this.f_6181821 != null) {
                this.f_6181821.close();
            }
        }

        @Override
        public void renderOutOfBounds(float f) {
        }
    }
}

