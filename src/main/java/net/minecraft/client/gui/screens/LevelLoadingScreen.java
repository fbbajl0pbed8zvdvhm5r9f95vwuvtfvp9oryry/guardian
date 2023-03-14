package net.minecraft.client.gui.screens;

import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.progress.StoringChunkProgressListener;
import net.minecraft.util.Mth;
import net.minecraft.world.level.chunk.ChunkStatus;

@Environment(EnvType.CLIENT)
public class LevelLoadingScreen extends Screen {
    private static final long NARRATION_DELAY_MS = 2000L;
    private final StoringChunkProgressListener progressListener;
    private long lastNarration = -1L;
    private boolean done;
    private static final Object2IntMap<ChunkStatus> COLORS = Util.make(new Object2IntOpenHashMap<>(), map -> {
        map.defaultReturnValue(0);
        map.put(ChunkStatus.EMPTY, 5526612);
        map.put(ChunkStatus.STRUCTURE_STARTS, 10066329);
        map.put(ChunkStatus.STRUCTURE_REFERENCES, 6250897);
        map.put(ChunkStatus.BIOMES, 8434258);
        map.put(ChunkStatus.NOISE, 13750737);
        map.put(ChunkStatus.SURFACE, 7497737);
        map.put(ChunkStatus.CARVERS, 7169628);
        map.put(ChunkStatus.LIQUID_CARVERS, 3159410);
        map.put(ChunkStatus.FEATURES, 2213376);
        map.put(ChunkStatus.LIGHT, 13421772);
        map.put(ChunkStatus.SPAWN, 15884384);
        map.put(ChunkStatus.HEIGHTMAPS, 15658734);
        map.put(ChunkStatus.FULL, 16777215);
    });

    public LevelLoadingScreen(StoringChunkProgressListener progressListener) {
        super(GameNarrator.NO_TITLE);
        this.progressListener = progressListener;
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
    public void removed() {
        this.done = true;
        this.triggerImmediateNarration(true);
    }

    @Override
    protected void updateNarratedWidget(NarrationElementOutput narrationElementOutput) {
        if (this.done) {
            narrationElementOutput.add(NarratedElementType.TITLE, Component.translatable("narrator.loading.done"));
        } else {
            String string = this.getFormattedProgress();
            narrationElementOutput.add(NarratedElementType.TITLE, string);
        }
    }

    private String getFormattedProgress() {
        return Mth.clamp(this.progressListener.getProgress(), 0, 100) + "%";
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(poseStack);
        long l = Util.getMillis();
        if (l - this.lastNarration > 2000L) {
            this.lastNarration = l;
            this.triggerImmediateNarration(true);
        }

        int i = this.width / 2;
        int j = this.height / 2;
        int k = 30;
        renderChunks(poseStack, this.progressListener, i, j + 30, 2, 0);
        drawCenteredString(poseStack, this.font, this.getFormattedProgress(), i, j - 9 / 2 - 30, 16777215);
    }

    public static void renderChunks(PoseStack poseStack, StoringChunkProgressListener progressListener, int x, int y, int i, int j) {
        int k = i + j;
        int l = progressListener.getFullDiameter();
        int m = l * k - j;
        int n = progressListener.getDiameter();
        int o = n * k - j;
        int p = x - o / 2;
        int q = y - o / 2;
        int r = m / 2 + 1;
        int s = -16772609;
        if (j != 0) {
            fill(poseStack, x - r, y - r, x - r + 1, y + r, -16772609);
            fill(poseStack, x + r - 1, y - r, x + r, y + r, -16772609);
            fill(poseStack, x - r, y - r, x + r, y - r + 1, -16772609);
            fill(poseStack, x - r, y + r - 1, x + r, y + r, -16772609);
        }

        for (int t = 0; t < n; t++) {
            for (int u = 0; u < n; u++) {
                ChunkStatus chunkStatus = progressListener.getStatus(t, u);
                int v = p + t * k;
                int w = q + u * k;
                fill(poseStack, v, w, v + i, w + i, COLORS.getInt(chunkStatus) | 0xFF000000);
            }
        }
    }
}

