package net.minecraft.client.gui.hud.bar;

import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.Colors;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.waypoint.Waypoint;

@Environment(EnvType.CLIENT)
public class LocatorBar implements Bar {
    private static final Identifier BACKGROUND = Identifier.ofVanilla("hud/locator_bar_background");
    private static final Identifier PLAYER = Identifier.ofVanilla("hud/locator_bar_player");
    private static final Int2ObjectMap<Identifier> ARROWS = new Int2ObjectArrayMap<>(
        Map.of(1, Identifier.ofVanilla("hud/locator_bar_arrow_up"), -1, Identifier.ofVanilla("hud/locator_bar_arrow_down"))
    );
    private static final int field_59852 = 7;
    private static final int field_59853 = 1;
    private static final int field_59854 = 60;
    private static final int field_59855 = 7;
    private static final int field_59856 = 5;
    private static final int field_59857 = 2;
    private static final int field_59858 = 14;
    private static final int field_59859 = 9;
    private final MinecraftClient client;
    private float field_59861;

    public LocatorBar(MinecraftClient client) {
        this.client = client;
    }

    @Override
    public void renderBar(DrawContext context, RenderTickCounter tickCounter) {
        context.drawGuiTexture(
            RenderPipelines.GUI_TEXTURED, BACKGROUND, this.getCenterX(this.client.getWindow()), this.getCenterY(this.client.getWindow()), 182, 5
        );
    }

    @Override
    public void renderAddons(DrawContext context, RenderTickCounter tickCounter) {
        this.field_59861 = this.field_59861 + tickCounter.getDynamicDeltaTicks();
        int i = this.getCenterY(this.client.getWindow());
        int j = this.field_59861 % 14.0F > 9.0F ? 7 : 0;
        this.client
            .player
            .networkHandler
            .getWaypointHandler()
            .forEachWaypoint(
                this.client.cameraEntity,
                trackedWaypoint -> {
                    if (!trackedWaypoint.getSource().left().map(uUID -> uUID.equals(this.client.cameraEntity.getUuid())).orElse(false)) {
                        double d = trackedWaypoint.getRelativeYaw(this.client.cameraEntity);
                        if (!(d < -60.0) && !(d > 60.0)) {
                            int k = (context.getScaledWindowWidth() - 7) / 2;
                            Waypoint.Config config = trackedWaypoint.getConfig();
                            float f = MathHelper.sqrt((float)trackedWaypoint.squaredDistanceTo(this.client.cameraEntity));
                            float g;
                            if (f < config.alphaFade.nearDist()) {
                                g = config.alphaFade.nearAlpha();
                            } else if (f < config.alphaFade.farDist()) {
                                g = config.alphaFade.getFade(f);
                            } else {
                                g = config.alphaFade.farAlpha();
                            }

                            int m = config.color
                                .orElseGet(
                                    () -> trackedWaypoint.getSource()
                                        .map(
                                            uUID -> ColorHelper.withBrightness(uUID.hashCode(), 0.9F),
                                            string -> ColorHelper.withBrightness(string.hashCode(), 0.9F)
                                        )
                                );
                            int n = MathHelper.floor(d * 174.0 / 2.0 / 60.0);
                            context.drawGuiTexture(
                                RenderPipelines.GUI_TEXTURED, PLAYER, k + n, i - 1, 7, 7, ColorHelper.withAlpha(ColorHelper.channelFromFloat(g), m)
                            );
                            int o = trackedWaypoint.getPitch(this.client.cameraEntity, this.client.gameRenderer);
                            if (o != 0) {
                                int p = o < 0 ? 7 : -5;
                                context.drawGuiTexture(
                                    RenderPipelines.GUI_TEXTURED,
                                    ARROWS.get(o),
                                    14,
                                    5,
                                    j,
                                    0,
                                    k + n,
                                    i + p - 1,
                                    7,
                                    5,
                                    ColorHelper.withAlpha(ColorHelper.channelFromFloat(g), Colors.WHITE)
                                );
                            }
                        }
                    }
                }
            );
    }
}

