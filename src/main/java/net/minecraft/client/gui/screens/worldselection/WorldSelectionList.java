package net.minecraft.client.gui.screens.worldselection;

import com.google.common.collect.ImmutableList;
import com.google.common.hash.Hashing;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.CrashReport;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.ErrorScreen;
import net.minecraft.client.gui.screens.GenericDirtMessageScreen;
import net.minecraft.client.gui.screens.LoadingDotsText;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.WorldStem;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageException;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class WorldSelectionList extends ObjectSelectionList<Entry> {
    static final Logger LOGGER = LogUtils.getLogger();
    static final DateFormat DATE_FORMAT = new SimpleDateFormat();
    static final ResourceLocation ICON_MISSING = new ResourceLocation("textures/misc/unknown_server.png");
    static final ResourceLocation ICON_OVERLAY_LOCATION = new ResourceLocation("textures/gui/world_selection.png");
    static final Component FROM_NEWER_TOOLTIP_1;
    static final Component FROM_NEWER_TOOLTIP_2;
    static final Component SNAPSHOT_TOOLTIP_1;
    static final Component SNAPSHOT_TOOLTIP_2;
    static final Component WORLD_LOCKED_TOOLTIP;
    static final Component WORLD_REQUIRES_CONVERSION;
    private static final Duration MAX_LOAD_BLOCK_TIME;
    private final SelectWorldScreen screen;
    @Nullable
    private CompletableFuture<List<LevelSummary>> levelsFuture;
    private final LoadingHeader loadingHeader;

    public WorldSelectionList(SelectWorldScreen selectWorldScreen, Minecraft minecraft, int i, int j, int k, int l, int m, Supplier<String> supplier, @Nullable WorldSelectionList worldSelectionList) {
        super(minecraft, i, j, k, l, m);
        this.screen = selectWorldScreen;
        this.loadingHeader = new LoadingHeader(minecraft);
        if (worldSelectionList != null) {
            this.levelsFuture = worldSelectionList.levelsFuture;
            this.refreshList((String)supplier.get());
        } else {
            this.reloadLevels(supplier);
        }

    }

    public void reloadLevels(Supplier<String> supplier) {
        this.levelsFuture = this.loadLevels();
        List<LevelSummary> list = this.pollReadyLevels(this.levelsFuture, MAX_LOAD_BLOCK_TIME);
        if (list != null) {
            this.fillLevels((String)supplier.get(), list);
        } else {
            this.fillLoadingLevels();
            this.levelsFuture.thenAcceptAsync((listx) -> {
                this.fillLevels((String)supplier.get(), listx);
            }, this.minecraft);
        }

    }

    public void refreshList(String string) {
        if (this.levelsFuture == null) {
            this.clearEntries();
        } else {
            List<LevelSummary> list = this.pollReadyLevels(this.levelsFuture, Duration.ZERO);
            if (list != null) {
                this.fillLevels(string, list);
            } else {
                this.fillLoadingLevels();
            }

        }
    }

    private CompletableFuture<List<LevelSummary>> loadLevels() {
        LevelStorageSource.LevelCandidates levelCandidates2;
        try {
            levelCandidates2 = this.minecraft.getLevelSource().findLevelCandidates();
        } catch (LevelStorageException var3) {
            LOGGER.error((String)"Couldn't load level list", (Throwable)var3);
            this.handleLevelLoadFailure(var3.getMessageComponent());
            return CompletableFuture.completedFuture(List.of());
        }

        if (levelCandidates2.isEmpty()) {
            CreateWorldScreen.openFresh(this.minecraft, (Screen)null);
            return CompletableFuture.completedFuture(List.of());
        } else {
            return this.minecraft.getLevelSource().loadLevelSummaries(levelCandidates2).thenApply((list) -> {
                List listxx = new ArrayList(list);
                Collections.sort(listxx);
                return listxx;
            }).exceptionally((throwable) -> {
                this.minecraft.delayCrash(() -> {
                    return CrashReport.forThrowable(throwable, "Couldn't load level list");
                });
                return List.of();
            });
        }
    }

    @Nullable
    private List<LevelSummary> pollReadyLevels(CompletableFuture<List<LevelSummary>> completableFuture, Duration duration) {
        List<LevelSummary> list = null;

        try {
            list = (List)completableFuture.get(duration.toMillis(), TimeUnit.MILLISECONDS);
        } catch (ExecutionException | TimeoutException | InterruptedException var5) {
        }

        return list;
    }

    private void fillLevels(String string, List<LevelSummary> list) {
        this.clearEntries();
        string = string.toLowerCase(Locale.ROOT);
        Iterator var3 = list.iterator();

        while(var3.hasNext()) {
            LevelSummary levelSummary = (LevelSummary)var3.next();
            if (this.filterAccepts(string, levelSummary)) {
                this.addEntry(new WorldListEntry(this, levelSummary));
            }
        }

        this.notifyListUpdated();
    }

    private boolean filterAccepts(String string, LevelSummary levelSummary) {
        return levelSummary.getLevelName().toLowerCase(Locale.ROOT).contains(string) || levelSummary.getLevelId().toLowerCase(Locale.ROOT).contains(string);
    }

    private void fillLoadingLevels() {
        this.clearEntries();
        this.addEntry(this.loadingHeader);
        this.notifyListUpdated();
    }

    private void notifyListUpdated() {
        this.screen.triggerImmediateNarration(true);
    }

    private void handleLevelLoadFailure(Component component) {
        this.minecraft.setScreen(new ErrorScreen(Component.translatable("selectWorld.unable_to_load"), component));
    }

    protected int getScrollbarPosition() {
        return super.getScrollbarPosition() + 20;
    }

    public int getRowWidth() {
        return super.getRowWidth() + 50;
    }

    protected boolean isFocused() {
        return this.screen.getFocused() == this;
    }

    public void setSelected(@Nullable Entry entry) {
        super.setSelected(entry);
        this.screen.updateButtonStatus(entry != null && entry.isSelectable());
    }

    protected void moveSelection(AbstractSelectionList.SelectionDirection selectionDirection) {
        this.moveSelection(selectionDirection, Entry::isSelectable);
    }

    public Optional<WorldListEntry> getSelectedOpt() {
        Entry entry = (Entry)this.getSelected();
        if (entry instanceof WorldListEntry worldListEntry) {
            return Optional.of(worldListEntry);
        } else {
            return Optional.empty();
        }
    }

    public SelectWorldScreen getScreen() {
        return this.screen;
    }

    public void updateNarration(NarrationElementOutput narrationElementOutput) {
        if (this.children().contains(this.loadingHeader)) {
            this.loadingHeader.updateNarration(narrationElementOutput);
        } else {
            super.updateNarration(narrationElementOutput);
        }
    }

    static {
        FROM_NEWER_TOOLTIP_1 = Component.translatable("selectWorld.tooltip.fromNewerVersion1").withStyle(ChatFormatting.RED);
        FROM_NEWER_TOOLTIP_2 = Component.translatable("selectWorld.tooltip.fromNewerVersion2").withStyle(ChatFormatting.RED);
        SNAPSHOT_TOOLTIP_1 = Component.translatable("selectWorld.tooltip.snapshot1").withStyle(ChatFormatting.GOLD);
        SNAPSHOT_TOOLTIP_2 = Component.translatable("selectWorld.tooltip.snapshot2").withStyle(ChatFormatting.GOLD);
        WORLD_LOCKED_TOOLTIP = Component.translatable("selectWorld.locked").withStyle(ChatFormatting.RED);
        WORLD_REQUIRES_CONVERSION = Component.translatable("selectWorld.conversion.tooltip").withStyle(ChatFormatting.RED);
        MAX_LOAD_BLOCK_TIME = Duration.ofMillis(100L);
    }

    @Environment(EnvType.CLIENT)
    public static class LoadingHeader extends Entry {
        private static final Component LOADING_LABEL = Component.translatable("selectWorld.loading_list");
        private final Minecraft minecraft;

        public LoadingHeader(Minecraft minecraft) {
            this.minecraft = minecraft;
        }

        public void render(PoseStack poseStack, int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            int p = (this.minecraft.screen.width - this.minecraft.font.width((FormattedText)LOADING_LABEL)) / 2;
            Objects.requireNonNull(this.minecraft.font);
            int q = j + (m - 9) / 2;
            this.minecraft.font.draw(poseStack, LOADING_LABEL, (float)p, (float)q, 16777215);
            String string = LoadingDotsText.get(Util.getMillis());
            int r = (this.minecraft.screen.width - this.minecraft.font.width(string)) / 2;
            Objects.requireNonNull(this.minecraft.font);
            int s = q + 9;
            this.minecraft.font.draw(poseStack, string, (float)r, (float)s, 8421504);
        }

        public Component getNarration() {
            return LOADING_LABEL;
        }

        public boolean isSelectable() {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    public final class WorldListEntry extends Entry implements AutoCloseable {
        private static final int ICON_WIDTH = 32;
        private static final int ICON_HEIGHT = 32;
        private static final int ICON_OVERLAY_X_JOIN = 0;
        private static final int ICON_OVERLAY_X_JOIN_WITH_NOTIFY = 32;
        private static final int ICON_OVERLAY_X_WARNING = 64;
        private static final int ICON_OVERLAY_X_ERROR = 96;
        private static final int ICON_OVERLAY_Y_UNSELECTED = 0;
        private static final int ICON_OVERLAY_Y_SELECTED = 32;
        private final Minecraft minecraft;
        private final SelectWorldScreen screen;
        private final LevelSummary summary;
        private final ResourceLocation iconLocation;
        @Nullable
        private Path iconFile;
        @Nullable
        private final DynamicTexture icon;
        private long lastClickTime;

        public WorldListEntry(WorldSelectionList worldSelectionList2, LevelSummary levelSummary) {
            this.minecraft = worldSelectionList2.minecraft;
            this.screen = worldSelectionList2.getScreen();
            this.summary = levelSummary;
            String string = levelSummary.getLevelId();
            String var10004 = Util.sanitizeName(string, ResourceLocation::validPathChar);
            this.iconLocation = new ResourceLocation("minecraft", "worlds/" + var10004 + "/" + Hashing.sha1().hashUnencodedChars(string) + "/icon");
            this.iconFile = levelSummary.getIcon();
            if (!Files.isRegularFile(this.iconFile, new LinkOption[0])) {
                this.iconFile = null;
            }

            this.icon = this.loadServerIcon();
        }

        public Component getNarration() {
            Component component = Component.translatable("narrator.select.world", this.summary.getLevelName(), new Date(this.summary.getLastPlayed()), this.summary.isHardcore() ? Component.translatable("gameMode.hardcore") : Component.translatable("gameMode." + this.summary.getGameMode().getName()), this.summary.hasCheats() ? Component.translatable("selectWorld.cheats") : CommonComponents.EMPTY, this.summary.getWorldVersionName());
            MutableComponent component3;
            if (this.summary.isLocked()) {
                component3 = CommonComponents.joinForNarration(component, WorldSelectionList.WORLD_LOCKED_TOOLTIP);
            } else {
                component3 = component;
            }

            return Component.translatable("narrator.select", component3);
        }

        public void render(PoseStack poseStack, int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            String string = this.summary.getLevelName();
            String var10000 = this.summary.getLevelId();
            String string2 = var10000 + " (" + WorldSelectionList.DATE_FORMAT.format(new Date(this.summary.getLastPlayed())) + ")";
            if (StringUtils.isEmpty(string)) {
                var10000 = I18n.get("selectWorld.world");
                string = var10000 + " " + (i + 1);
            }

            Component component = this.summary.getInfo();
            this.minecraft.font.draw(poseStack, string, (float)(k + 32 + 3), (float)(j + 1), 16777215);
            Font var17 = this.minecraft.font;
            float var10003 = (float)(k + 32 + 3);
            Objects.requireNonNull(this.minecraft.font);
            var17.draw(poseStack, string2, var10003, (float)(j + 9 + 3), 8421504);
            var17 = this.minecraft.font;
            var10003 = (float)(k + 32 + 3);
            Objects.requireNonNull(this.minecraft.font);
            int var10004 = j + 9;
            Objects.requireNonNull(this.minecraft.font);
            var17.draw(poseStack, component, var10003, (float)(var10004 + 9 + 3), 8421504);
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.setShaderTexture(0, this.icon != null ? this.iconLocation : WorldSelectionList.ICON_MISSING);
            RenderSystem.enableBlend();
            GuiComponent.blit(poseStack, k, j, 0.0F, 0.0F, 32, 32, 32, 32);
            RenderSystem.disableBlend();
            if ((Boolean)this.minecraft.options.touchscreen().get() || bl) {
                RenderSystem.setShaderTexture(0, WorldSelectionList.ICON_OVERLAY_LOCATION);
                GuiComponent.fill(poseStack, k, j, k + 32, j + 32, -1601138544);
                RenderSystem.setShader(GameRenderer::getPositionTexShader);
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                int p = n - k;
                boolean bl2 = p < 32;
                int q = bl2 ? 32 : 0;
                if (this.summary.isLocked()) {
                    GuiComponent.blit(poseStack, k, j, 96.0F, (float)q, 32, 32, 256, 256);
                    if (bl2) {
                        this.screen.setToolTip(this.minecraft.font.split(WorldSelectionList.WORLD_LOCKED_TOOLTIP, 175));
                    }
                } else if (this.summary.requiresManualConversion()) {
                    GuiComponent.blit(poseStack, k, j, 96.0F, (float)q, 32, 32, 256, 256);
                    if (bl2) {
                        this.screen.setToolTip(this.minecraft.font.split(WorldSelectionList.WORLD_REQUIRES_CONVERSION, 175));
                    }
                } else if (this.summary.markVersionInList()) {
                    GuiComponent.blit(poseStack, k, j, 32.0F, (float)q, 32, 32, 256, 256);
                    if (this.summary.askToOpenWorld()) {
                        GuiComponent.blit(poseStack, k, j, 96.0F, (float)q, 32, 32, 256, 256);
                        if (bl2) {
                            this.screen.setToolTip(ImmutableList.of(WorldSelectionList.FROM_NEWER_TOOLTIP_1.getVisualOrderText(), WorldSelectionList.FROM_NEWER_TOOLTIP_2.getVisualOrderText()));
                        }
                    } else if (!SharedConstants.getCurrentVersion().isStable()) {
                        GuiComponent.blit(poseStack, k, j, 64.0F, (float)q, 32, 32, 256, 256);
                        if (bl2) {
                            this.screen.setToolTip(ImmutableList.of(WorldSelectionList.SNAPSHOT_TOOLTIP_1.getVisualOrderText(), WorldSelectionList.SNAPSHOT_TOOLTIP_2.getVisualOrderText()));
                        }
                    }
                } else {
                    GuiComponent.blit(poseStack, k, j, 0.0F, (float)q, 32, 32, 256, 256);
                }
            }

        }

        public boolean mouseClicked(double d, double e, int i) {
            if (this.summary.isDisabled()) {
                return true;
            } else {
                WorldSelectionList.this.setSelected((Entry)this);
                this.screen.updateButtonStatus(WorldSelectionList.this.getSelectedOpt().isPresent());
                if (d - (double)WorldSelectionList.this.getRowLeft() <= 32.0) {
                    this.joinWorld();
                    return true;
                } else if (Util.getMillis() - this.lastClickTime < 250L) {
                    this.joinWorld();
                    return true;
                } else {
                    this.lastClickTime = Util.getMillis();
                    return false;
                }
            }
        }

        public void joinWorld() {
            if (!this.summary.isDisabled()) {
                LevelSummary.BackupStatus backupStatus = this.summary.backupStatus();
                if (backupStatus.shouldBackup()) {
                    String string = "selectWorld.backupQuestion." + backupStatus.getTranslationKey();
                    String string2 = "selectWorld.backupWarning." + backupStatus.getTranslationKey();
                    MutableComponent mutableComponent = Component.translatable(string);
                    if (backupStatus.isSevere()) {
                        mutableComponent.withStyle(ChatFormatting.BOLD, ChatFormatting.RED);
                    }

                    Component component = Component.translatable(string2, this.summary.getWorldVersionName(), SharedConstants.getCurrentVersion().getName());
                    this.minecraft.setScreen(new BackupConfirmScreen(this.screen, (bl, bl2) -> {
                        if (bl) {
                            String string = this.summary.getLevelId();

                            try {
                                LevelStorageSource.LevelStorageAccess levelStorageAccess = this.minecraft.getLevelSource().createAccess(string);

                                try {
                                    EditWorldScreen.makeBackupAndShowToast(levelStorageAccess);
                                } catch (Throwable var8) {
                                    if (levelStorageAccess != null) {
                                        try {
                                            levelStorageAccess.close();
                                        } catch (Throwable var7) {
                                            var8.addSuppressed(var7);
                                        }
                                    }

                                    throw var8;
                                }

                                if (levelStorageAccess != null) {
                                    levelStorageAccess.close();
                                }
                            } catch (IOException var9) {
                                SystemToast.onWorldAccessFailure(this.minecraft, string);
                                WorldSelectionList.LOGGER.error((String)"Failed to backup level {}", (Object)string, (Object)var9);
                            }
                        }

                        this.loadWorld();
                    }, mutableComponent, component, false));
                } else if (this.summary.askToOpenWorld()) {
                    this.minecraft.setScreen(new ConfirmScreen((bl) -> {
                        if (bl) {
                            try {
                                this.loadWorld();
                            } catch (Exception var3) {
                                WorldSelectionList.LOGGER.error((String)"Failure to open 'future world'", (Throwable)var3);
                                this.minecraft.setScreen(new AlertScreen(() -> {
                                    this.minecraft.setScreen(this.screen);
                                }, Component.translatable("selectWorld.futureworld.error.title"), Component.translatable("selectWorld.futureworld.error.text")));
                            }
                        } else {
                            this.minecraft.setScreen(this.screen);
                        }

                    }, Component.translatable("selectWorld.versionQuestion"), Component.translatable("selectWorld.versionWarning", this.summary.getWorldVersionName()), Component.translatable("selectWorld.versionJoinButton"), CommonComponents.GUI_CANCEL));
                } else {
                    this.loadWorld();
                }

            }
        }

        public void deleteWorld() {
            this.minecraft.setScreen(new ConfirmScreen((bl) -> {
                if (bl) {
                    this.minecraft.setScreen(new ProgressScreen(true));
                    this.doDeleteWorld();
                }

                this.minecraft.setScreen(this.screen);
            }, Component.translatable("selectWorld.deleteQuestion"), Component.translatable("selectWorld.deleteWarning", this.summary.getLevelName()), Component.translatable("selectWorld.deleteButton"), CommonComponents.GUI_CANCEL));
        }

        public void doDeleteWorld() {
            LevelStorageSource levelStorageSource = this.minecraft.getLevelSource();
            String string = this.summary.getLevelId();

            try {
                LevelStorageSource.LevelStorageAccess levelStorageAccess = levelStorageSource.createAccess(string);

                try {
                    levelStorageAccess.deleteLevel();
                } catch (Throwable var7) {
                    if (levelStorageAccess != null) {
                        try {
                            levelStorageAccess.close();
                        } catch (Throwable var6) {
                            var7.addSuppressed(var6);
                        }
                    }

                    throw var7;
                }

                if (levelStorageAccess != null) {
                    levelStorageAccess.close();
                }
            } catch (IOException var8) {
                SystemToast.onWorldDeleteFailure(this.minecraft, string);
                WorldSelectionList.LOGGER.error((String)"Failed to delete world {}", (Object)string, (Object)var8);
            }

            WorldSelectionList.this.reloadLevels(this.screen.getFilterSupplier());
        }

        public void editWorld() {
            this.queueLoadScreen();
            String string = this.summary.getLevelId();

            try {
                LevelStorageSource.LevelStorageAccess levelStorageAccess = this.minecraft.getLevelSource().createAccess(string);
                this.minecraft.setScreen(new EditWorldScreen((bl) -> {
                    try {
                        levelStorageAccess.close();
                    } catch (IOException var5) {
                        WorldSelectionList.LOGGER.error((String)"Failed to unlock level {}", (Object)string, (Object)var5);
                    }

                    if (bl) {
                        WorldSelectionList.this.reloadLevels(this.screen.getFilterSupplier());
                    }

                    this.minecraft.setScreen(this.screen);
                }, levelStorageAccess));
            } catch (IOException var3) {
                SystemToast.onWorldAccessFailure(this.minecraft, string);
                WorldSelectionList.LOGGER.error((String)"Failed to access level {}", (Object)string, (Object)var3);
                WorldSelectionList.this.reloadLevels(this.screen.getFilterSupplier());
            }

        }

        public void recreateWorld() {
            this.queueLoadScreen();

            try {
                LevelStorageSource.LevelStorageAccess levelStorageAccess = this.minecraft.getLevelSource().createAccess(this.summary.getLevelId());

                try {
                    WorldStem worldStem = this.minecraft.createWorldOpenFlows().loadWorldStem(levelStorageAccess, false);

                    try {
                        WorldGenSettings worldGenSettings = worldStem.worldData().worldGenSettings();
                        Path path = CreateWorldScreen.createTempDataPackDirFromExistingWorld(levelStorageAccess.getLevelPath(LevelResource.DATAPACK_DIR), this.minecraft);
                        if (worldGenSettings.isOldCustomizedWorld()) {
                            this.minecraft.setScreen(new ConfirmScreen((bl) -> {
                                this.minecraft.setScreen((Screen)(bl ? CreateWorldScreen.createFromExisting(this.screen, worldStem, path) : this.screen));
                            }, Component.translatable("selectWorld.recreate.customized.title"), Component.translatable("selectWorld.recreate.customized.text"), CommonComponents.GUI_PROCEED, CommonComponents.GUI_CANCEL));
                        } else {
                            this.minecraft.setScreen(CreateWorldScreen.createFromExisting(this.screen, worldStem, path));
                        }
                    } catch (Throwable var7) {
                        if (worldStem != null) {
                            try {
                                worldStem.close();
                            } catch (Throwable var6) {
                                var7.addSuppressed(var6);
                            }
                        }

                        throw var7;
                    }

                    if (worldStem != null) {
                        worldStem.close();
                    }
                } catch (Throwable var8) {
                    if (levelStorageAccess != null) {
                        try {
                            levelStorageAccess.close();
                        } catch (Throwable var5) {
                            var8.addSuppressed(var5);
                        }
                    }

                    throw var8;
                }

                if (levelStorageAccess != null) {
                    levelStorageAccess.close();
                }
            } catch (Exception var9) {
                WorldSelectionList.LOGGER.error((String)"Unable to recreate world", (Throwable)var9);
                this.minecraft.setScreen(new AlertScreen(() -> {
                    this.minecraft.setScreen(this.screen);
                }, Component.translatable("selectWorld.recreate.error.title"), Component.translatable("selectWorld.recreate.error.text")));
            }

        }

        private void loadWorld() {
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            if (this.minecraft.getLevelSource().levelExists(this.summary.getLevelId())) {
                this.queueLoadScreen();
                this.minecraft.createWorldOpenFlows().loadLevel(this.screen, this.summary.getLevelId());
            }

        }

        private void queueLoadScreen() {
            this.minecraft.forceSetScreen(new GenericDirtMessageScreen(Component.translatable("selectWorld.data_read")));
        }

        @Nullable
        private DynamicTexture loadServerIcon() {
            boolean bl = this.iconFile != null && Files.isRegularFile(this.iconFile, new LinkOption[0]);
            if (bl) {
                try {
                    InputStream inputStream = Files.newInputStream(this.iconFile);

                    DynamicTexture var5;
                    try {
                        NativeImage nativeImage = NativeImage.read(inputStream);
                        Validate.validState(nativeImage.getWidth() == 64, "Must be 64 pixels wide");
                        Validate.validState(nativeImage.getHeight() == 64, "Must be 64 pixels high");
                        DynamicTexture dynamicTexture = new DynamicTexture(nativeImage);
                        this.minecraft.getTextureManager().register((ResourceLocation)this.iconLocation, (AbstractTexture)dynamicTexture);
                        var5 = dynamicTexture;
                    } catch (Throwable var7) {
                        if (inputStream != null) {
                            try {
                                inputStream.close();
                            } catch (Throwable var6) {
                                var7.addSuppressed(var6);
                            }
                        }

                        throw var7;
                    }

                    if (inputStream != null) {
                        inputStream.close();
                    }

                    return var5;
                } catch (Throwable var8) {
                    WorldSelectionList.LOGGER.error((String)"Invalid icon for world {}", (Object)this.summary.getLevelId(), (Object)var8);
                    this.iconFile = null;
                    return null;
                }
            } else {
                this.minecraft.getTextureManager().release(this.iconLocation);
                return null;
            }
        }

        public void close() {
            if (this.icon != null) {
                this.icon.close();
            }

        }

        public String getLevelName() {
            return this.summary.getLevelName();
        }

        public boolean isSelectable() {
            return !this.summary.isDisabled();
        }
    }

    @Environment(EnvType.CLIENT)
    public abstract static class Entry extends ObjectSelectionList.Entry<Entry> implements AutoCloseable {
        public abstract boolean isSelectable();

        public void close() {
        }
    }
}

