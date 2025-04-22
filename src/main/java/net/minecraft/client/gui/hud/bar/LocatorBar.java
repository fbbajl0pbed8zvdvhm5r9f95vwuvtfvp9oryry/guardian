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
import net.minecraft.client.resource.waypoint.WaypointStyleAsset;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.waypoint.Waypoint;

@Environment(EnvType.CLIENT)
public class LocatorBar implements Bar {
    private static final Identifier BACKGROUND = Identifier.ofVanilla("hud/locator_bar_background");
    private static final Int2ObjectMap<Identifier> ARROWS = new Int2ObjectArrayMap<>(
        Map.of(1, Identifier.ofVanilla("hud/locator_bar_arrow_up"), -1, Identifier.ofVanilla("hud/locator_bar_arrow_down"))
    );
    private static final int field_59852 = 9;
    private static final int field_59854 = 60;
    private static final int field_59855 = 7;
    private static final int field_59856 = 5;
    private static final int field_60309 = 1;
    private static final int field_59857 = 2;
    private static final int field_59858 = 14;
    private static final int field_59859 = 9;
    private final MinecraftClient client;
    private float time;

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
        this.time = this.time + tickCounter.getDynamicDeltaTicks();
        int i = this.getCenterY(this.client.getWindow());
        int j = this.time % 14.0F > 9.0F ? 7 : 0;
        World world = this.client.cameraEntity.getWorld();
        this.client
            .player
            .networkHandler
            .getWaypointHandler()
            .forEachWaypoint(
                this.client.cameraEntity,
                waypoint -> {
                    if (!waypoint.getSource().left().map(uuid -> uuid.equals(this.client.cameraEntity.getUuid())).orElse(false)) {
                        double d = waypoint.getRelativeYaw(world, this.client.gameRenderer.getCamera());
                        if (!(d <= -61.0) && !(d > 60.0)) {
                            int k = MathHelper.ceil((context.getScaledWindowWidth() - 9) / 2.0F);
                            Waypoint.Config config = waypoint.getConfig();
                            WaypointStyleAsset waypointStyleAsset = this.client.getWaypointStyleAssetManager().get(config.style);
                            float f = MathHelper.sqrt((float)waypoint.squaredDistanceTo(this.client.cameraEntity));
                            Identifier identifier = waypointStyleAsset.getSpriteForDistance(f);
                            int l = config.color
                                .orElseGet(
                                    () -> waypoint.getSource()
                                        .map(
                                            uuid -> ColorHelper.withBrightness(ColorHelper.withAlpha(255, uuid.hashCode()), 0.9F),
                                            name -> ColorHelper.withBrightness(ColorHelper.withAlpha(255, name.hashCode()), 0.9F)
                                        )
                                );
                            int m = (int)(d * 173.0 / 2.0 / 60.0);
                            context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, identifier, k + m, i - 2, 9, 9, l);
                            int n = waypoint.getPitch(world, this.client.gameRenderer);
                            if (n != 0) {
                                int o = n < 0 ? 9 : -5;
                                context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, ARROWS.get(n), 14, 5, j, 0, k + m + 1, i + o - 1, 7, 5);
                            }
                        }
                    }
                }
            );
    }
}

