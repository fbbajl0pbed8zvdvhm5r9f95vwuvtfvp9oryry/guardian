package net.minecraft.client.gui.overlay;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.client.sound.SoundEventListener;
import net.minecraft.client.sound.SoundPool;
import net.minecraft.client.sound.instance.SoundInstance;
import net.minecraft.util.Utils;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class SubtitleOverlay extends GuiElement implements SoundEventListener {
    private final Minecraft minecraft;
    private final List<SubtitleOverlay.Subtitle> subtitles = Lists.newArrayList();
    private boolean listening;

    public SubtitleOverlay(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void render() {
        if (!this.listening && this.minecraft.options.showSubtitles) {
            this.minecraft.getSoundManager().addListener(this);
            this.listening = true;
        } else if (this.listening && !this.minecraft.options.showSubtitles) {
            this.minecraft.getSoundManager().removeListener(this);
            this.listening = false;
        }

        if (this.listening && !this.subtitles.isEmpty()) {
            GlStateManager.m_55305366();
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO
            );
            Vec3d vec3d = new Vec3d(this.minecraft.player.x, this.minecraft.player.y + this.minecraft.player.getEyeHeight(), this.minecraft.player.z);
            Vec3d vec3d2 = new Vec3d(0.0, 0.0, -1.0)
                .rotateX(-this.minecraft.player.pitch * (float) (Math.PI / 180.0))
                .rotateY(-this.minecraft.player.yaw * (float) (Math.PI / 180.0));
            Vec3d vec3d3 = new Vec3d(0.0, 1.0, 0.0)
                .rotateX(-this.minecraft.player.pitch * (float) (Math.PI / 180.0))
                .rotateY(-this.minecraft.player.yaw * (float) (Math.PI / 180.0));
            Vec3d vec3d4 = vec3d2.cross(vec3d3);
            int i = 0;
            int j = 0;
            Iterator<SubtitleOverlay.Subtitle> iterator = this.subtitles.iterator();

            while (iterator.hasNext()) {
                SubtitleOverlay.Subtitle subtitle = iterator.next();
                if (subtitle.getTime() + 3000L <= Utils.getTimeMillis()) {
                    iterator.remove();
                } else {
                    j = Math.max(j, this.minecraft.textRenderer.getWidth(subtitle.getText()));
                }
            }

            j += this.minecraft.textRenderer.getWidth("<")
                + this.minecraft.textRenderer.getWidth(" ")
                + this.minecraft.textRenderer.getWidth(">")
                + this.minecraft.textRenderer.getWidth(" ");

            for (SubtitleOverlay.Subtitle subtitle2 : this.subtitles) {
                int k = 255;
                String string = subtitle2.getText();
                Vec3d vec3d5 = subtitle2.getPos().subtract(vec3d).normalize();
                double d = -vec3d4.dot(vec3d5);
                double e = -vec3d2.dot(vec3d5);
                boolean bl = e > 0.5;
                int l = j / 2;
                int m = this.minecraft.textRenderer.fontHeight;
                int n = m / 2;
                float f = 1.0F;
                int o = this.minecraft.textRenderer.getWidth(string);
                int p = MathHelper.floor(MathHelper.clampedLerp(255.0, 75.0, (float)(Utils.getTimeMillis() - subtitle2.getTime()) / 3000.0F));
                int q = p << 16 | p << 8 | p;
                GlStateManager.m_55305366();
                GlStateManager.m_36201038(
                    this.minecraft.window.getGuiScaledWidth() - l * 1.0F - 2.0F, this.minecraft.window.getGuiScaledHeight() - 30 - i * (m + 1) * 1.0F, 0.0F
                );
                GlStateManager.m_77345436(1.0F, 1.0F, 1.0F);
                fill(-l - 1, -n - 1, l + 1, n + 1, -872415232);
                GlStateManager.enableBlend();
                if (!bl) {
                    if (d > 0.0) {
                        this.minecraft.textRenderer.draw(">", l - this.minecraft.textRenderer.getWidth(">"), -n, q + -16777216);
                    } else if (d < 0.0) {
                        this.minecraft.textRenderer.draw("<", -l, -n, q + -16777216);
                    }
                }

                this.minecraft.textRenderer.draw(string, -o / 2, -n, q + -16777216);
                GlStateManager.m_23590488();
                i++;
            }

            GlStateManager.disableBlend();
            GlStateManager.m_23590488();
        }
    }

    @Override
    public void onPlaySound(SoundInstance soundInstance, SoundPool soundPool) {
        if (soundPool.getSubtitle() != null) {
            String string = soundPool.getSubtitle().getFormattedString();
            if (!this.subtitles.isEmpty()) {
                for (SubtitleOverlay.Subtitle subtitle : this.subtitles) {
                    if (subtitle.getText().equals(string)) {
                        subtitle.refresh(new Vec3d(soundInstance.getX(), soundInstance.getY(), soundInstance.getZ()));
                        return;
                    }
                }
            }

            this.subtitles.add(new SubtitleOverlay.Subtitle(string, new Vec3d(soundInstance.getX(), soundInstance.getY(), soundInstance.getZ())));
        }
    }

    @Environment(EnvType.CLIENT)
    public class Subtitle {
        private final String text;
        private long time;
        private Vec3d pos;

        public Subtitle(String string, Vec3d vec3d) {
            this.text = string;
            this.pos = vec3d;
            this.time = Utils.getTimeMillis();
        }

        public String getText() {
            return this.text;
        }

        public long getTime() {
            return this.time;
        }

        public Vec3d getPos() {
            return this.pos;
        }

        public void refresh(Vec3d vec3d) {
            this.pos = vec3d;
            this.time = Utils.getTimeMillis();
        }
    }
}

