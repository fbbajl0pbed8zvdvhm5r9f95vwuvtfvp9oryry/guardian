package net.minecraft.client.gui.contextualbar;

import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.waypoints.Waypoint;

@Environment(EnvType.CLIENT)
public class LocatorBarRenderer implements ContextualBarRenderer {
    private static final ResourceLocation LOCATOR_BAR_BACKGROUND = ResourceLocation.withDefaultNamespace("hud/locator_bar_background");
    private static final ResourceLocation LOCATOR_BAR_DOT = ResourceLocation.withDefaultNamespace("hud/locator_bar_player");
    private static final Int2ObjectMap<ResourceLocation> LOCATOR_BAR_ARROWS = new Int2ObjectArrayMap<>(
        Map.of(1, ResourceLocation.withDefaultNamespace("hud/locator_bar_arrow_up"), -1, ResourceLocation.withDefaultNamespace("hud/locator_bar_arrow_down"))
    );
    private static final int DOT_SIZE = 7;
    private static final int BAR_PADDING = 1;
    private static final int VISIBLE_DEGREE_RANGE = 60;
    private static final int ARROW_WIDTH = 7;
    private static final int ARROW_HEIGHT = 5;
    private static final int ARROW_ANIMATION_FRAMES = 2;
    private static final int ARROW_ANIMATION_TICKS_SPEED = 14;
    private static final int ARROW_ANIMATION_FRAME_TICK = 9;
    private final Minecraft minecraft;
    private float arrowAnimationTicks;

    public LocatorBarRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        guiGraphics.blitSprite(
            RenderPipelines.GUI_TEXTURED, LOCATOR_BAR_BACKGROUND, this.left(this.minecraft.getWindow()), this.top(this.minecraft.getWindow()), 182, 5
        );
    }

    @Override
    public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        this.arrowAnimationTicks = this.arrowAnimationTicks + deltaTracker.getGameTimeDeltaTicks();
        int i = this.top(this.minecraft.getWindow());
        int j = this.arrowAnimationTicks % 14.0F > 9.0F ? 7 : 0;
        this.minecraft
            .player
            .connection
            .getWaypointManager()
            .forEachWaypoint(
                this.minecraft.cameraEntity,
                trackedWaypoint -> {
                    if (!trackedWaypoint.id().left().map(uUID -> uUID.equals(this.minecraft.cameraEntity.getUUID())).orElse(false)) {
                        double d = trackedWaypoint.yawAngleToEntity(this.minecraft.cameraEntity);
                        if (!(d < -60.0) && !(d > 60.0)) {
                            int k = (guiGraphics.guiWidth() - 7) / 2;
                            Waypoint.Icon icon = trackedWaypoint.icon();
                            float f = Mth.sqrt((float)trackedWaypoint.distanceSquared(this.minecraft.cameraEntity));
                            float g;
                            if (f < icon.alphaFade.nearDist()) {
                                g = icon.alphaFade.nearAlpha();
                            } else if (f < icon.alphaFade.farDist()) {
                                g = icon.alphaFade.lerpAlpha(f);
                            } else {
                                g = icon.alphaFade.farAlpha();
                            }

                            int m = icon.color
                                .orElseGet(
                                    () -> trackedWaypoint.id()
                                        .map(uUID -> ARGB.setBrightness(uUID.hashCode(), 0.9F), string -> ARGB.setBrightness(string.hashCode(), 0.9F))
                                );
                            int n = Mth.floor(d * 174.0 / 2.0 / 60.0);
                            guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, LOCATOR_BAR_DOT, k + n, i - 1, 7, 7, ARGB.color(ARGB.as8BitChannel(g), m));
                            int o = trackedWaypoint.pitchDirectionToEntity(this.minecraft.cameraEntity, this.minecraft.gameRenderer);
                            if (o != 0) {
                                int p = o < 0 ? 7 : -5;
                                guiGraphics.blitSprite(
                                    RenderPipelines.GUI_TEXTURED,
                                    LOCATOR_BAR_ARROWS.get(o),
                                    14,
                                    5,
                                    j,
                                    0,
                                    k + n,
                                    i + p - 1,
                                    7,
                                    5,
                                    ARGB.color(ARGB.as8BitChannel(g), -1)
                                );
                            }
                        }
                    }
                }
            );
    }
}

