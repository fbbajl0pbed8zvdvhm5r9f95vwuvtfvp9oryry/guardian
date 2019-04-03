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
import net.minecraft.unmapped.C_16027341;
import net.minecraft.unmapped.C_52910124;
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
public class WorldSelectionList extends EntryListWidget<WorldSelectionList.C_13896933> {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final DateFormat f_94756235 = new SimpleDateFormat();
    private static final Identifier f_83577918 = new Identifier("textures/misc/unknown_server.png");
    private static final Identifier f_00580881 = new Identifier("textures/gui/world_selection.png");
    private final SelectWorldScreen screen;
    @Nullable
    private List<WorldSaveInfo> f_95092773;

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
            this.f_95092773 = worldSelectionList.f_95092773;
        }

        this.load(supplier, false);
    }

    public void load(Supplier<String> supplier, boolean bl) {
        this.clear();
        WorldStorageSource worldStorageSource = this.minecraft.getWorldStorageSource();
        if (this.f_95092773 == null || bl) {
            try {
                this.f_95092773 = worldStorageSource.getAll();
            } catch (WorldStorageException worldStorageException) {
                LOGGER.error("Couldn't load level list", worldStorageException);
                this.minecraft.openScreen(new FatalErrorScreen(new TranslatableText("selectWorld.unable_to_load"), worldStorageException.getMessage()));
                return;
            }

            Collections.sort(this.f_95092773);
        }

        String string = supplier.get().toLowerCase(Locale.ROOT);

        for (WorldSaveInfo worldSaveInfo : this.f_95092773) {
            if (worldSaveInfo.getName().toLowerCase(Locale.ROOT).contains(string) || worldSaveInfo.getSaveName().toLowerCase(Locale.ROOT).contains(string)) {
                this.add(new WorldSelectionList.C_13896933(this, worldSaveInfo, this.minecraft.getWorldStorageSource()));
            }
        }
    }

    @Override
    protected int m_16236042() {
        return super.m_16236042() + 20;
    }

    @Override
    public int getRowWidth() {
        return super.getRowWidth() + 50;
    }

    @Override
    protected boolean m_11149223() {
        return this.screen.m_47978329() == this;
    }

    public void setSelected(@Nullable WorldSelectionList.C_13896933 c_13896933) {
        super.setSelected(c_13896933);
        if (c_13896933 != null) {
            WorldSaveInfo worldSaveInfo = c_13896933.f_65569109;
            NarratorChatListener.INSTANCE
                .m_23498058(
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
    protected void m_64376010(int i) {
        super.m_64376010(i);
        this.screen.m_83910302(true);
    }

    public Optional<WorldSelectionList.C_13896933> m_10460571() {
        return Optional.ofNullable(this.getSelected());
    }

    public SelectWorldScreen getScreen() {
        return this.screen;
    }

    @Environment(EnvType.CLIENT)
    public final class C_13896933 extends EntryListWidget.Entry<WorldSelectionList.C_13896933> implements AutoCloseable {
        private final Minecraft f_11839034;
        private final SelectWorldScreen f_80852037;
        private final WorldSaveInfo f_65569109;
        private final Identifier f_90212004;
        private File f_80891415;
        @Nullable
        private final DynamicTexture f_99263309;
        private long f_73575139;

        public C_13896933(WorldSelectionList worldSelectionList2, WorldSaveInfo worldSaveInfo, WorldStorageSource worldStorageSource) {
            this.list = worldSelectionList2;
            this.f_80852037 = worldSelectionList2.getScreen();
            this.f_65569109 = worldSaveInfo;
            this.f_11839034 = Minecraft.getInstance();
            this.f_90212004 = new Identifier("worlds/" + Hashing.sha1().hashUnencodedChars(worldSaveInfo.getSaveName()) + "/icon");
            this.f_80891415 = worldStorageSource.getFile(worldSaveInfo.getSaveName(), "icon.png");
            if (!this.f_80891415.isFile()) {
                this.f_80891415 = null;
            }

            this.f_99263309 = this.m_93902933();
        }

        @Override
        public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            String string = this.f_65569109.getName();
            String string2 = this.f_65569109.getSaveName() + " (" + WorldSelectionList.f_94756235.format(new Date(this.f_65569109.getLastPlayed())) + ")";
            if (StringUtils.isEmpty(string)) {
                string = I18n.translate("selectWorld.world") + " " + (i + 1);
            }

            String string3 = "";
            if (this.f_65569109.isSameVersion()) {
                string3 = I18n.translate("selectWorld.conversion") + " " + string3;
            } else {
                string3 = I18n.translate("gameMode." + this.f_65569109.getGameMode().getKey());
                if (this.f_65569109.isHardcore()) {
                    string3 = Formatting.DARK_RED + I18n.translate("gameMode.hardcore") + Formatting.RESET;
                }

                if (this.f_65569109.areCheatsEnabled()) {
                    string3 = string3 + ", " + I18n.translate("selectWorld.cheats");
                }

                String string4 = this.f_65569109.getVersionName().getFormattedString();
                if (this.f_65569109.markInWorldList()) {
                    if (this.f_65569109.isTooNew()) {
                        string3 = string3 + ", " + I18n.translate("selectWorld.version") + " " + Formatting.RED + string4 + Formatting.RESET;
                    } else {
                        string3 = string3 + ", " + I18n.translate("selectWorld.version") + " " + Formatting.ITALIC + string4 + Formatting.RESET;
                    }
                } else {
                    string3 = string3 + ", " + I18n.translate("selectWorld.version") + " " + string4;
                }
            }

            this.f_11839034.textRenderer.draw(string, k + 32 + 3, j + 1, 16777215);
            this.f_11839034.textRenderer.draw(string2, k + 32 + 3, j + 9 + 3, 8421504);
            this.f_11839034.textRenderer.draw(string3, k + 32 + 3, j + 9 + 9 + 3, 8421504);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            this.f_11839034.getTextureManager().bind(this.f_99263309 != null ? this.f_90212004 : WorldSelectionList.f_83577918);
            GlStateManager.enableBlend();
            GuiElement.drawTexture(k, j, 0.0F, 0.0F, 32, 32, 32, 32);
            GlStateManager.disableBlend();
            if (this.f_11839034.options.touchscreen || bl) {
                this.f_11839034.getTextureManager().bind(WorldSelectionList.f_00580881);
                GuiElement.fill(k, j, k + 32, j + 32, -1601138544);
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                int p = n - k;
                int q = p < 32 ? 32 : 0;
                if (this.f_65569109.markInWorldList()) {
                    GuiElement.drawTexture(k, j, 32.0F, q, 32, 32, 256, 256);
                    if (this.f_65569109.isOldCustomizedWorld()) {
                        GuiElement.drawTexture(k, j, 96.0F, q, 32, 32, 256, 256);
                        if (p < 32) {
                            Text text = new TranslatableText("selectWorld.tooltip.unsupported", this.f_65569109.getVersionName()).setFormatting(Formatting.RED);
                            this.f_80852037.setTooltip(this.f_11839034.textRenderer.insertLineBreaks(text.getFormattedString(), 175));
                        }
                    } else if (this.f_65569109.isTooNew()) {
                        GuiElement.drawTexture(k, j, 96.0F, q, 32, 32, 256, 256);
                        if (p < 32) {
                            this.f_80852037
                                .setTooltip(
                                    Formatting.RED
                                        + I18n.translate("selectWorld.tooltip.fromNewerVersion1")
                                        + "\n"
                                        + Formatting.RED
                                        + I18n.translate("selectWorld.tooltip.fromNewerVersion2")
                                );
                        }
                    } else if (!SharedConstants.m_66841122().isStable()) {
                        GuiElement.drawTexture(k, j, 64.0F, q, 32, 32, 256, 256);
                        if (p < 32) {
                            this.f_80852037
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
                    GuiElement.drawTexture(k, j, 0.0F, q, 32, 32, 256, 256);
                }
            }
        }

        @Override
        public boolean mouseClicked(double d, double e, int i) {
            WorldSelectionList.this.setSelected(this);
            this.f_80852037.m_83910302(WorldSelectionList.this.m_10460571().isPresent());
            if (d - WorldSelectionList.this.m_26712707() <= 32.0) {
                this.m_29356828();
                return true;
            } else if (Utils.getTimeMillis() - this.f_73575139 < 250L) {
                this.m_29356828();
                return true;
            } else {
                this.f_73575139 = Utils.getTimeMillis();
                return false;
            }
        }

        public void m_29356828() {
            if (this.f_65569109.isOutdated() || this.f_65569109.isOldCustomizedWorld()) {
                Text text = new TranslatableText("selectWorld.backupQuestion");
                Text text2 = new TranslatableText(
                    "selectWorld.backupWarning", this.f_65569109.getVersionName().getFormattedString(), SharedConstants.m_66841122().getName()
                );
                if (this.f_65569109.isOldCustomizedWorld()) {
                    text = new TranslatableText("selectWorld.backupQuestion.customized");
                    text2 = new TranslatableText("selectWorld.backupWarning.customized");
                }

                this.f_11839034.openScreen(new C_16027341(this.f_80852037, bl -> {
                    if (bl) {
                        String string = this.f_65569109.getSaveName();
                        EditWorldScreen.m_32128473(this.f_11839034.getWorldStorageSource(), string);
                    }

                    this.m_95557056();
                }, text, text2));
            } else if (this.f_65569109.isTooNew()) {
                this.f_11839034
                    .openScreen(
                        new ConfirmScreen(
                            (bl, i) -> {
                                if (bl) {
                                    try {
                                        this.m_95557056();
                                    } catch (Exception exception) {
                                        WorldSelectionList.LOGGER.error("Failure to open 'future world'", exception);
                                        this.f_11839034
                                            .openScreen(
                                                new C_52910124(
                                                    () -> this.f_11839034.openScreen(this.f_80852037),
                                                    new TranslatableText("selectWorld.futureworld.error.title"),
                                                    new TranslatableText("selectWorld.futureworld.error.text")
                                                )
                                            );
                                    }
                                } else {
                                    this.f_11839034.openScreen(this.f_80852037);
                                }
                            },
                            new TranslatableText("selectWorld.versionQuestion"),
                            new TranslatableText("selectWorld.versionWarning", this.f_65569109.getVersionName().getFormattedString()),
                            I18n.translate("selectWorld.versionJoinButton"),
                            I18n.translate("gui.cancel"),
                            0
                        )
                    );
            } else {
                this.m_95557056();
            }
        }

        public void m_23399258() {
            this.f_11839034
                .openScreen(
                    new ConfirmScreen(
                        (bl, i) -> {
                            if (bl) {
                                this.f_11839034.openScreen(new ProgressScreen());
                                WorldStorageSource worldStorageSource = this.f_11839034.getWorldStorageSource();
                                worldStorageSource.delete(this.f_65569109.getSaveName());
                                WorldSelectionList.this.load(() -> this.f_80852037.f_33034138.getText(), true);
                            }

                            this.f_11839034.openScreen(this.f_80852037);
                        },
                        new TranslatableText("selectWorld.deleteQuestion"),
                        new TranslatableText("selectWorld.deleteWarning", this.f_65569109.getName()),
                        I18n.translate("selectWorld.deleteButton"),
                        I18n.translate("gui.cancel"),
                        0
                    )
                );
        }

        public void m_30553931() {
            this.f_11839034.openScreen(new EditWorldScreen((bl, i) -> {
                if (bl) {
                    WorldSelectionList.this.load(() -> this.f_80852037.f_33034138.getText(), true);
                }

                this.f_11839034.openScreen(this.f_80852037);
            }, this.f_65569109.getSaveName()));
        }

        public void m_77358018() {
            try {
                this.f_11839034.openScreen(new ProgressScreen());
                CreateWorldScreen createWorldScreen = new CreateWorldScreen(this.f_80852037);
                AlphaWorldStorage alphaWorldStorage = this.f_11839034.getWorldStorageSource().get(this.f_65569109.getSaveName(), null);
                WorldData worldData = alphaWorldStorage.m_16306786();
                if (worldData != null) {
                    createWorldScreen.copyWorld(worldData);
                    if (this.f_65569109.isOldCustomizedWorld()) {
                        this.f_11839034
                            .openScreen(
                                new ConfirmScreen(
                                    (bl, i) -> {
                                        if (bl) {
                                            this.f_11839034.openScreen(createWorldScreen);
                                        } else {
                                            this.f_11839034.openScreen(this.f_80852037);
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
                        this.f_11839034.openScreen(createWorldScreen);
                    }
                }
            } catch (Exception exception) {
                WorldSelectionList.LOGGER.error("Unable to recreate world", exception);
                this.f_11839034
                    .openScreen(
                        new C_52910124(
                            () -> this.f_11839034.openScreen(this.f_80852037),
                            new TranslatableText("selectWorld.recreate.error.title"),
                            new TranslatableText("selectWorld.recreate.error.text")
                        )
                    );
            }
        }

        private void m_95557056() {
            this.f_11839034.getSoundManager().play(SimpleSoundInstance.of(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            if (this.f_11839034.getWorldStorageSource().exists(this.f_65569109.getSaveName())) {
                this.f_11839034.startGame(this.f_65569109.getSaveName(), this.f_65569109.getName(), null);
            }
        }

        @Nullable
        private DynamicTexture m_93902933() {
            boolean bl = this.f_80891415 != null && this.f_80891415.isFile();
            if (bl) {
                try (InputStream inputStream = new FileInputStream(this.f_80891415)) {
                    NativeImage nativeImage = NativeImage.read(inputStream);
                    Validate.validState(nativeImage.getWidth() == 64, "Must be 64 pixels wide");
                    Validate.validState(nativeImage.getHeight() == 64, "Must be 64 pixels high");
                    DynamicTexture dynamicTexture = new DynamicTexture(nativeImage);
                    this.f_11839034.getTextureManager().register(this.f_90212004, dynamicTexture);
                    return dynamicTexture;
                } catch (Throwable throwable) {
                    WorldSelectionList.LOGGER.error("Invalid icon for world {}", this.f_65569109.getSaveName(), throwable);
                    this.f_80891415 = null;
                    return null;
                }
            } else {
                this.f_11839034.getTextureManager().close(this.f_90212004);
                return null;
            }
        }

        @Override
        public void close() {
            if (this.f_99263309 != null) {
                this.f_99263309.close();
            }
        }

        @Override
        public void renderOutOfBounds(float f) {
        }
    }
}

