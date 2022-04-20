package net.minecraft.client.gui.screen.world;

import com.google.common.collect.ImmutableList;
import com.google.common.hash.Hashing;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.class_528$class_7414;
import net.minecraft.class_528$class_7415;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.BackupPromptScreen;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.FatalErrorScreen;
import net.minecraft.client.gui.screen.MessageScreen;
import net.minecraft.client.gui.screen.NoticeScreen;
import net.minecraft.client.gui.screen.ProgressScreen;
import net.minecraft.client.gui.screen.ScreenTexts;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.AlwaysSelectedEntryListWidget;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.toast.SystemToast;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.server.SaveLoader;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.WorldSavePath;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.level.storage.LevelStorage;
import net.minecraft.world.level.storage.LevelStorageException;
import net.minecraft.world.level.storage.LevelSummary;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class WorldListWidget extends AlwaysSelectedEntryListWidget<class_528$class_7414> {
    static final Logger LOGGER = LogUtils.getLogger();
    static final DateFormat DATE_FORMAT = new SimpleDateFormat();
    static final Identifier UNKNOWN_SERVER_LOCATION = new Identifier("textures/misc/unknown_server.png");
    static final Identifier WORLD_SELECTION_LOCATION = new Identifier("textures/gui/world_selection.png");
    static final Text FROM_NEWER_VERSION_FIRST_LINE = Text.method_43471("selectWorld.tooltip.fromNewerVersion1").formatted(Formatting.RED);
    static final Text FROM_NEWER_VERSION_SECOND_LINE = Text.method_43471("selectWorld.tooltip.fromNewerVersion2").formatted(Formatting.RED);
    static final Text SNAPSHOT_FIRST_LINE = Text.method_43471("selectWorld.tooltip.snapshot1").formatted(Formatting.GOLD);
    static final Text SNAPSHOT_SECOND_LINE = Text.method_43471("selectWorld.tooltip.snapshot2").formatted(Formatting.GOLD);
    static final Text LOCKED_TEXT = Text.method_43471("selectWorld.locked").formatted(Formatting.RED);
    static final Text CONVERSION_TOOLTIP = Text.method_43471("selectWorld.conversion.tooltip").formatted(Formatting.RED);
    private static final Duration field_38995 = Duration.ofMillis(100L);
    private final SelectWorldScreen parent;
    @Nullable
    private CompletableFuture<List<LevelSummary>> field_38996;
    private final class_528$class_7415 field_38994;

    public WorldListWidget(
        SelectWorldScreen parent,
        MinecraftClient client,
        int width,
        int height,
        int top,
        int bottom,
        int itemHeight,
        Supplier<String> searchFilter,
        @Nullable WorldListWidget worldListWidget
    ) {
        super(client, width, height, top, bottom, itemHeight);
        this.parent = parent;
        this.field_38994 = new class_528$class_7415(client);
        if (worldListWidget != null) {
            this.field_38996 = worldListWidget.field_38996;
            this.filter(searchFilter.get());
        } else {
            this.method_43458(searchFilter);
        }
    }

    public void method_43458(Supplier<String> supplier) {
        this.field_38996 = this.method_43462();
        List<LevelSummary> list = this.method_43457(this.field_38996, field_38995);
        if (list != null) {
            this.method_43454(supplier.get(), list);
        } else {
            this.method_43463();
            this.field_38996.thenAcceptAsync(listx -> this.method_43454(supplier.get(), listx), this.client);
        }
    }

    public void filter(String string) {
        if (this.field_38996 == null) {
            this.clearEntries();
        } else {
            List<LevelSummary> list = this.method_43457(this.field_38996, Duration.ZERO);
            if (list != null) {
                this.method_43454(string, list);
            } else {
                this.method_43463();
            }
        }
    }

    private CompletableFuture<List<LevelSummary>> method_43462() {
        LevelStorage.class_7410 record;
        try {
            record = this.client.getLevelStorage().getLevelList();
        } catch (LevelStorageException levelStorageException) {
            LOGGER.error("Couldn't load level list", levelStorageException);
            this.method_43460(levelStorageException.method_43416());
            return CompletableFuture.completedFuture(List.of());
        }

        if (record.method_43421()) {
            CreateWorldScreen.create(this.client, null);
            return CompletableFuture.completedFuture(List.of());
        } else {
            return this.client.getLevelStorage().method_43417(record).thenApply(list -> {
                Collections.sort((List<LevelSummary>)list);
                return list;
            }).exceptionally(throwable -> {
                this.client.setCrashReportSupplier(() -> CrashReport.create(throwable, "Couldn't load level list"));
                return List.of();
            });
        }
    }

    @Nullable
    private List<LevelSummary> method_43457(CompletableFuture<List<LevelSummary>> completableFuture, Duration duration) {
        List<LevelSummary> list = null;

        try {
            list = completableFuture.get(duration.toMillis(), TimeUnit.MILLISECONDS);
        } catch (InterruptedException | ExecutionException | TimeoutException var5) {
        }

        return list;
    }

    private void method_43454(String string, List<LevelSummary> list) {
        this.clearEntries();
        string = string.toLowerCase(Locale.ROOT);

        for (LevelSummary levelSummary : list) {
            if (this.method_43453(string, levelSummary)) {
                this.addEntry(new WorldListWidget.Entry(this, levelSummary));
            }
        }

        this.method_43464();
    }

    private boolean method_43453(String string, LevelSummary levelSummary) {
        return levelSummary.getDisplayName().toLowerCase(Locale.ROOT).contains(string) || levelSummary.getName().toLowerCase(Locale.ROOT).contains(string);
    }

    private void method_43463() {
        this.clearEntries();
        this.addEntry(this.field_38994);
        this.method_43464();
    }

    private void method_43464() {
        this.parent.narrateScreenIfNarrationEnabled(true);
    }

    private void method_43460(Text text) {
        this.client.setScreen(new FatalErrorScreen(Text.method_43471("selectWorld.unable_to_load"), text));
    }

    @Override
    protected int getScrollbarPositionX() {
        return super.getScrollbarPositionX() + 20;
    }

    @Override
    public int getRowWidth() {
        return super.getRowWidth() + 50;
    }

    @Override
    protected boolean isFocused() {
        return this.parent.getFocused() == this;
    }

    public void setSelected(@Nullable class_528$class_7414 entry) {
        super.setSelected(entry);
        this.parent.worldSelected(entry != null && entry.method_43465());
    }

    @Override
    protected void moveSelection(EntryListWidget.MoveDirection direction) {
        this.moveSelectionIf(direction, class_528$class_7414::method_43465);
    }

    public Optional<WorldListWidget.Entry> getSelectedAsOptional() {
        class_528$class_7414 entry = this.getSelectedOrNull();
        return entry instanceof WorldListWidget.Entry entry2 ? Optional.of(entry2) : Optional.empty();
    }

    public SelectWorldScreen getParent() {
        return this.parent;
    }

    @Override
    public void appendNarrations(NarrationMessageBuilder builder) {
        if (this.children().contains(this.field_38994)) {
            this.field_38994.appendNarrations(builder);
        } else {
            super.appendNarrations(builder);
        }
    }

    @Environment(EnvType.CLIENT)
    public final class Entry extends class_528$class_7414 implements AutoCloseable {
        private static final int field_32435 = 32;
        private static final int field_32436 = 32;
        private static final int field_32437 = 0;
        private static final int field_32438 = 32;
        private static final int field_32439 = 64;
        private static final int field_32440 = 96;
        private static final int field_32441 = 0;
        private static final int field_32442 = 32;
        private final MinecraftClient client;
        private final SelectWorldScreen screen;
        private final LevelSummary level;
        private final Identifier iconLocation;
        @Nullable
        private Path iconFile;
        @Nullable
        private final NativeImageBackedTexture icon;
        private long time;

        public Entry(WorldListWidget levelList, LevelSummary level) {
            this.client = levelList.client;
            this.screen = levelList.getParent();
            this.level = level;
            String string = level.getName();
            this.iconLocation = new Identifier(
                "minecraft",
                "worlds/" + Util.replaceInvalidChars(string, Identifier::isPathCharacterValid) + "/" + Hashing.sha1().hashUnencodedChars(string) + "/icon"
            );
            this.iconFile = level.getFile();
            if (!Files.isRegularFile(this.iconFile)) {
                this.iconFile = null;
            }

            this.icon = this.getIconTexture();
        }

        @Override
        public Text getNarration() {
            Text text = Text.method_43469(
                "narrator.select.world",
                this.level.getDisplayName(),
                new Date(this.level.getLastPlayed()),
                this.level.isHardcore() ? Text.method_43471("gameMode.hardcore") : Text.method_43471("gameMode." + this.level.getGameMode().getName()),
                this.level.hasCheats() ? Text.method_43471("selectWorld.cheats") : ScreenTexts.field_39003,
                this.level.getVersion()
            );
            Text text2;
            if (this.level.isLocked()) {
                text2 = ScreenTexts.joinSentences(text, WorldListWidget.LOCKED_TEXT);
            } else {
                text2 = text;
            }

            return Text.method_43469("narrator.select", text2);
        }

        @Override
        public void render(
            MatrixStack matrices, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float tickDelta
        ) {
            String string = this.level.getDisplayName();
            String string2 = this.level.getName() + " (" + WorldListWidget.DATE_FORMAT.format(new Date(this.level.getLastPlayed())) + ")";
            if (StringUtils.isEmpty(string)) {
                string = I18n.translate("selectWorld.world") + " " + (index + 1);
            }

            Text text = this.level.getDetails();
            this.client.textRenderer.draw(matrices, string, x + 32 + 3, y + 1, 16777215);
            this.client.textRenderer.draw(matrices, string2, x + 32 + 3, y + 9 + 3, 8421504);
            this.client.textRenderer.draw(matrices, text, x + 32 + 3, y + 9 + 9 + 3, 8421504);
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.setShaderTexture(0, this.icon != null ? this.iconLocation : WorldListWidget.UNKNOWN_SERVER_LOCATION);
            RenderSystem.enableBlend();
            DrawableHelper.drawTexture(matrices, x, y, 0.0F, 0.0F, 32, 32, 32, 32);
            RenderSystem.disableBlend();
            if (this.client.options.getTouchscreen().getValue() || hovered) {
                RenderSystem.setShaderTexture(0, WorldListWidget.WORLD_SELECTION_LOCATION);
                DrawableHelper.fill(matrices, x, y, x + 32, y + 32, -1601138544);
                RenderSystem.setShader(GameRenderer::getPositionTexShader);
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                int i = mouseX - x;
                boolean bl = i < 32;
                int j = bl ? 32 : 0;
                if (this.level.isLocked()) {
                    DrawableHelper.drawTexture(matrices, x, y, 96.0F, j, 32, 32, 256, 256);
                    if (bl) {
                        this.screen.setTooltip(this.client.textRenderer.wrapLines(WorldListWidget.LOCKED_TEXT, 175));
                    }
                } else if (this.level.requiresConversion()) {
                    DrawableHelper.drawTexture(matrices, x, y, 96.0F, j, 32, 32, 256, 256);
                    if (bl) {
                        this.screen.setTooltip(this.client.textRenderer.wrapLines(WorldListWidget.CONVERSION_TOOLTIP, 175));
                    }
                } else if (this.level.isDifferentVersion()) {
                    DrawableHelper.drawTexture(matrices, x, y, 32.0F, j, 32, 32, 256, 256);
                    if (this.level.isFutureLevel()) {
                        DrawableHelper.drawTexture(matrices, x, y, 96.0F, j, 32, 32, 256, 256);
                        if (bl) {
                            this.screen
                                .setTooltip(
                                    ImmutableList.of(
                                        WorldListWidget.FROM_NEWER_VERSION_FIRST_LINE.asOrderedText(),
                                        WorldListWidget.FROM_NEWER_VERSION_SECOND_LINE.asOrderedText()
                                    )
                                );
                        }
                    } else if (!SharedConstants.getGameVersion().isStable()) {
                        DrawableHelper.drawTexture(matrices, x, y, 64.0F, j, 32, 32, 256, 256);
                        if (bl) {
                            this.screen
                                .setTooltip(
                                    ImmutableList.of(WorldListWidget.SNAPSHOT_FIRST_LINE.asOrderedText(), WorldListWidget.SNAPSHOT_SECOND_LINE.asOrderedText())
                                );
                        }
                    }
                } else {
                    DrawableHelper.drawTexture(matrices, x, y, 0.0F, j, 32, 32, 256, 256);
                }
            }
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (this.level.isUnavailable()) {
                return true;
            } else {
                WorldListWidget.this.setSelected(this);
                this.screen.worldSelected(WorldListWidget.this.getSelectedAsOptional().isPresent());
                if (mouseX - WorldListWidget.this.getRowLeft() <= 32.0) {
                    this.play();
                    return true;
                } else if (Util.getMeasuringTimeMs() - this.time < 250L) {
                    this.play();
                    return true;
                } else {
                    this.time = Util.getMeasuringTimeMs();
                    return false;
                }
            }
        }

        public void play() {
            if (!this.level.isUnavailable()) {
                LevelSummary.ConversionWarning conversionWarning = this.level.getConversionWarning();
                if (conversionWarning.promptsBackup()) {
                    String string = "selectWorld.backupQuestion." + conversionWarning.getTranslationKeySuffix();
                    String string2 = "selectWorld.backupWarning." + conversionWarning.getTranslationKeySuffix();
                    MutableText mutableText = Text.method_43471(string);
                    if (conversionWarning.needsBoldRedFormatting()) {
                        mutableText.formatted(Formatting.BOLD, Formatting.RED);
                    }

                    Text text = Text.method_43469(string2, this.level.getVersion(), SharedConstants.getGameVersion().getName());
                    this.client.setScreen(new BackupPromptScreen(this.screen, (backup, eraseCache) -> {
                        if (backup) {
                            String stringx = this.level.getName();

                            try (LevelStorage.Session session = this.client.getLevelStorage().createSession(stringx)) {
                                EditWorldScreen.backupLevel(session);
                            } catch (IOException iOException) {
                                SystemToast.addWorldAccessFailureToast(this.client, stringx);
                                WorldListWidget.LOGGER.error("Failed to backup level {}", stringx, iOException);
                            }
                        }

                        this.start();
                    }, mutableText, text, false));
                } else if (this.level.isFutureLevel()) {
                    this.client
                        .setScreen(
                            new ConfirmScreen(
                                confirmed -> {
                                    if (confirmed) {
                                        try {
                                            this.start();
                                        } catch (Exception exception) {
                                            WorldListWidget.LOGGER.error("Failure to open 'future world'", exception);
                                            this.client
                                                .setScreen(
                                                    new NoticeScreen(
                                                        () -> this.client.setScreen(this.screen),
                                                        Text.method_43471("selectWorld.futureworld.error.title"),
                                                        Text.method_43471("selectWorld.futureworld.error.text")
                                                    )
                                                );
                                        }
                                    } else {
                                        this.client.setScreen(this.screen);
                                    }
                                },
                                Text.method_43471("selectWorld.versionQuestion"),
                                Text.method_43469("selectWorld.versionWarning", this.level.getVersion()),
                                Text.method_43471("selectWorld.versionJoinButton"),
                                ScreenTexts.CANCEL
                            )
                        );
                } else {
                    this.start();
                }
            }
        }

        public void deleteIfConfirmed() {
            this.client
                .setScreen(
                    new ConfirmScreen(
                        confirmed -> {
                            if (confirmed) {
                                this.client.setScreen(new ProgressScreen(true));
                                this.delete();
                            }

                            this.client.setScreen(this.screen);
                        },
                        Text.method_43471("selectWorld.deleteQuestion"),
                        Text.method_43469("selectWorld.deleteWarning", this.level.getDisplayName()),
                        Text.method_43471("selectWorld.deleteButton"),
                        ScreenTexts.CANCEL
                    )
                );
        }

        public void delete() {
            LevelStorage levelStorage = this.client.getLevelStorage();
            String string = this.level.getName();

            try (LevelStorage.Session session = levelStorage.createSession(string)) {
                session.deleteSessionLock();
            } catch (IOException iOException) {
                SystemToast.addWorldDeleteFailureToast(this.client, string);
                WorldListWidget.LOGGER.error("Failed to delete world {}", string, iOException);
            }

            WorldListWidget.this.method_43458(this.screen.method_43450());
        }

        public void edit() {
            this.openReadingWorldScreen();
            String string = this.level.getName();

            try {
                LevelStorage.Session session = this.client.getLevelStorage().createSession(string);
                this.client.setScreen(new EditWorldScreen(edited -> {
                    try {
                        session.close();
                    } catch (IOException iOExceptionx) {
                        WorldListWidget.LOGGER.error("Failed to unlock level {}", string, iOExceptionx);
                    }

                    if (edited) {
                        WorldListWidget.this.method_43458(this.screen.method_43450());
                    }

                    this.client.setScreen(this.screen);
                }, session));
            } catch (IOException iOException) {
                SystemToast.addWorldAccessFailureToast(this.client, string);
                WorldListWidget.LOGGER.error("Failed to access level {}", string, iOException);
                WorldListWidget.this.method_43458(this.screen.method_43450());
            }
        }

        public void recreate() {
            this.openReadingWorldScreen();

            try (
                LevelStorage.Session session = this.client.getLevelStorage().createSession(this.level.getName());
                SaveLoader saveLoader = this.client.method_41735().createSaveLoader(session, false);
            ) {
                GeneratorOptions generatorOptions = saveLoader.saveProperties().getGeneratorOptions();
                Path path = CreateWorldScreen.copyDataPack(session.getDirectory(WorldSavePath.DATAPACKS), this.client);
                if (generatorOptions.isLegacyCustomizedType()) {
                    this.client
                        .setScreen(
                            new ConfirmScreen(
                                bl -> this.client.setScreen(bl ? CreateWorldScreen.create(this.screen, saveLoader, path) : this.screen),
                                Text.method_43471("selectWorld.recreate.customized.title"),
                                Text.method_43471("selectWorld.recreate.customized.text"),
                                ScreenTexts.PROCEED,
                                ScreenTexts.CANCEL
                            )
                        );
                } else {
                    this.client.setScreen(CreateWorldScreen.create(this.screen, saveLoader, path));
                }
            } catch (Exception exception) {
                WorldListWidget.LOGGER.error("Unable to recreate world", exception);
                this.client
                    .setScreen(
                        new NoticeScreen(
                            () -> this.client.setScreen(this.screen),
                            Text.method_43471("selectWorld.recreate.error.title"),
                            Text.method_43471("selectWorld.recreate.error.text")
                        )
                    );
            }
        }

        private void start() {
            this.client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            if (this.client.getLevelStorage().levelExists(this.level.getName())) {
                this.openReadingWorldScreen();
                this.client.method_41735().start(this.screen, this.level.getName());
            }
        }

        private void openReadingWorldScreen() {
            this.client.setScreenAndRender(new MessageScreen(Text.method_43471("selectWorld.data_read")));
        }

        @Nullable
        private NativeImageBackedTexture getIconTexture() {
            boolean bl = this.iconFile != null && Files.isRegularFile(this.iconFile);
            if (bl) {
                try (InputStream inputStream = Files.newInputStream(this.iconFile)) {
                    NativeImage nativeImage = NativeImage.read(inputStream);
                    Validate.validState(nativeImage.getWidth() == 64, "Must be 64 pixels wide");
                    Validate.validState(nativeImage.getHeight() == 64, "Must be 64 pixels high");
                    NativeImageBackedTexture nativeImageBackedTexture = new NativeImageBackedTexture(nativeImage);
                    this.client.getTextureManager().registerTexture(this.iconLocation, nativeImageBackedTexture);
                    return nativeImageBackedTexture;
                } catch (Throwable throwable) {
                    WorldListWidget.LOGGER.error("Invalid icon for world {}", this.level.getName(), throwable);
                    this.iconFile = null;
                    return null;
                }
            } else {
                this.client.getTextureManager().destroyTexture(this.iconLocation);
                return null;
            }
        }

        @Override
        public void close() {
            if (this.icon != null) {
                this.icon.close();
            }
        }

        public String getLevelDisplayName() {
            return this.level.getDisplayName();
        }

        @Override
        public boolean method_43465() {
            return !this.level.isUnavailable();
        }
    }
}

