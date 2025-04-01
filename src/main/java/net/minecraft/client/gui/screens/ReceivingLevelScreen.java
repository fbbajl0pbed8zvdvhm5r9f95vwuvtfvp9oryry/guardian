package net.minecraft.client.gui.screens;

import java.util.List;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.multiplayer.ServerReconfigScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;

@Environment(EnvType.CLIENT)
public class ReceivingLevelScreen extends Screen {
    private static final Component DOWNLOADING_TERRAIN_TEXT = Component.translatable("multiplayer.downloadingTerrain");
    private static final int ENTERING_MAP_TEXT_COMPONENTS = 49;
    private static final List<Component> ENTERING_MAP_TEXT;
    private static final long CHUNK_LOADING_START_WAIT_LIMIT_MS = 120000L;
    private final long createdAt;
    private BooleanSupplier levelReceived;
    private ReceivingLevelScreen.Reason reason;
    @Nullable
    private TextureAtlasSprite cachedNetherPortalSprite;
    private int mapTextCountdown;
    @Nullable
    private Component activeText;
    private final RandomSource random;
    @Nullable
    private final Connection connection;

    public ReceivingLevelScreen(BooleanSupplier booleanSupplier, ReceivingLevelScreen.Reason reason, RandomSource randomSource, @Nullable Connection connection) {
        super(GameNarrator.NO_TITLE);
        this.levelReceived = booleanSupplier;
        this.reason = reason;
        this.random = randomSource;
        this.connection = connection;
        this.createdAt = Util.getMillis();
    }

    public void updateScreen(BooleanSupplier booleanSupplier, ReceivingLevelScreen.Reason reason) {
        this.levelReceived = booleanSupplier;
        this.reason = reason;
    }

    public ReceivingLevelScreen.Reason getReason() {
        return this.reason;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    protected boolean shouldNarrateNavigation() {
        return false;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int i, int j, float f) {
        super.render(guiGraphics, i, j, f);
        switch (this.reason) {
            case ENTERING_MAP:
            case RECONFIGURING:
                if (this.activeText != null) {
                    guiGraphics.drawCenteredString(this.font, this.activeText, this.width / 2, this.height / 2 - 50, -1);
                }
                break;
            default:
                guiGraphics.drawCenteredString(this.font, DOWNLOADING_TERRAIN_TEXT, this.width / 2, this.height / 2 - 50, -1);
        }
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int i, int j, float f) {
        switch (this.reason) {
            case NETHER_PORTAL:
                guiGraphics.blitSprite(
                    RenderType::guiOpaqueTexturedBackground, this.getNetherPortalSprite(), 0, 0, guiGraphics.guiWidth(), guiGraphics.guiHeight()
                );
                break;
            case END_PORTAL:
                guiGraphics.fillRenderType(RenderType.endPortal(), 0, 0, this.width, this.height, 0);
                break;
            case ENTERING_MAP:
            case RECONFIGURING:
                this.renderPanorama(guiGraphics, f);
                break;
            case OTHER:
                this.renderPanorama(guiGraphics, f);
                this.renderBlurredBackground();
                this.renderMenuBackground(guiGraphics);
        }
    }

    private TextureAtlasSprite getNetherPortalSprite() {
        if (this.cachedNetherPortalSprite != null) {
            return this.cachedNetherPortalSprite;
        }

        this.cachedNetherPortalSprite = this.minecraft.getBlockRenderer().getBlockModelShaper().getParticleIcon(Blocks.NETHER_PORTAL.defaultBlockState());
        return this.cachedNetherPortalSprite;
    }

    @Override
    public void tick() {
        if (--this.mapTextCountdown < 0) {
            this.mapTextCountdown = 100;
            this.activeText = Util.getRandom(ENTERING_MAP_TEXT, this.random);
        }

        if (this.levelReceived.getAsBoolean() || Util.getMillis() > this.createdAt + 120000L) {
            this.onClose();
        }

        if (this.connection != null) {
            ServerReconfigScreen.tickTheConnectionPls(this.connection);
        }
    }

    @Override
    public void onClose() {
        this.minecraft.getNarrator().sayNow(Component.translatable("narrator.ready_to_play"));
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    static {
        Component[] components = new Component[49];

        for (int i = 0; i < 49; i++) {
            components[i] = Component.translatable("multiplayer.enteringMap." + i);
        }

        ENTERING_MAP_TEXT = List.of(components);
    }

    @Environment(EnvType.CLIENT)
    public enum Reason {
        NETHER_PORTAL,
        END_PORTAL,
        ENTERING_MAP,
        RECONFIGURING,
        OTHER;
    }
}

