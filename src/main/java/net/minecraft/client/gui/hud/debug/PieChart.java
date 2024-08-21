package net.minecraft.client.gui.hud.debug;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Colors;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.profiler.ProfileResult;
import net.minecraft.util.profiler.ProfilerTiming;

@Environment(EnvType.CLIENT)
public class PieChart {
    private static final int field_52773 = 105;
    private static final int field_52774 = 5;
    private static final int field_52775 = 10;
    private final TextRenderer textRenderer;
    @Nullable
    private ProfileResult profileResult;
    private String currentPath = "root";
    private int bottomMargin = 0;

    public PieChart(TextRenderer textRenderer) {
        this.textRenderer = textRenderer;
    }

    public void setProfileResult(@Nullable ProfileResult profileResult) {
        this.profileResult = profileResult;
    }

    public void setBottomMargin(int bottomMargin) {
        this.bottomMargin = bottomMargin;
    }

    public void render(DrawContext context) {
        if (this.profileResult != null) {
            List<ProfilerTiming> list = this.profileResult.getTimings(this.currentPath);
            ProfilerTiming profilerTiming = list.removeFirst();
            int i = context.getScaledWindowWidth() - 105 - 10;
            int j = i - 105;
            int k = i + 105;
            int l = list.size() * 9;
            int m = context.getScaledWindowHeight() - this.bottomMargin - 5;
            int n = m - l;
            int o = 62;
            int p = n - 62 - 5;
            context.fill(j - 5, p - 62 - 5, k + 5, m + 5, -1873784752);
            double d = 0.0;

            for (ProfilerTiming profilerTiming2 : list) {
                int q = MathHelper.floor(profilerTiming2.parentSectionUsagePercentage / 4.0) + 1;
                VertexConsumer vertexConsumer = context.getVertexConsumers().getBuffer(RenderLayer.getDebugTriangleFan());
                int r = ColorHelper.fullAlpha(profilerTiming2.getColor());
                int s = ColorHelper.mix(r, Colors.GRAY);
                MatrixStack.Entry entry = context.getMatrices().peek();
                vertexConsumer.vertex(entry, i, p, 10.0F).color(r);

                for (int t = q; t >= 0; t--) {
                    float f = (float)((d + profilerTiming2.parentSectionUsagePercentage * t / q) * (float) (Math.PI * 2) / 100.0);
                    float g = MathHelper.sin(f) * 105.0F;
                    float h = MathHelper.cos(f) * 105.0F * 0.5F;
                    vertexConsumer.vertex(entry, i + g, p - h, 10.0F).color(r);
                }

                vertexConsumer = context.getVertexConsumers().getBuffer(RenderLayer.getDebugQuads());

                for (int u = q; u > 0; u--) {
                    float v = (float)((d + profilerTiming2.parentSectionUsagePercentage * u / q) * (float) (Math.PI * 2) / 100.0);
                    float w = MathHelper.sin(v) * 105.0F;
                    float x = MathHelper.cos(v) * 105.0F * 0.5F;
                    float y = (float)((d + profilerTiming2.parentSectionUsagePercentage * (u - 1) / q) * (float) (Math.PI * 2) / 100.0);
                    float z = MathHelper.sin(y) * 105.0F;
                    float ab = MathHelper.cos(y) * 105.0F * 0.5F;
                    if (!((x + ab) / 2.0F > 0.0F)) {
                        vertexConsumer.vertex(entry, i + w, p - x, 10.0F).color(s);
                        vertexConsumer.vertex(entry, i + w, p - x + 10.0F, 10.0F).color(s);
                        vertexConsumer.vertex(entry, i + z, p - ab + 10.0F, 10.0F).color(s);
                        vertexConsumer.vertex(entry, i + z, p - ab, 10.0F).color(s);
                    }
                }

                d += profilerTiming2.parentSectionUsagePercentage;
            }

            DecimalFormat decimalFormat = new DecimalFormat("##0.00");
            decimalFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ROOT));
            String string = ProfileResult.getHumanReadableName(profilerTiming.name);
            String string2 = "";
            if (!"unspecified".equals(string)) {
                string2 = string2 + "[0] ";
            }

            if (string.isEmpty()) {
                string2 = string2 + "ROOT ";
            } else {
                string2 = string2 + string + " ";
            }

            int bb = 16777215;
            int cb = p - 62;
            context.drawTextWithShadow(this.textRenderer, string2, j, cb, 16777215);
            string2 = decimalFormat.format(profilerTiming.totalUsagePercentage) + "%";
            context.drawTextWithShadow(this.textRenderer, string2, k - this.textRenderer.getWidth(string2), cb, 16777215);

            for (int db = 0; db < list.size(); db++) {
                ProfilerTiming profilerTiming3 = list.get(db);
                StringBuilder stringBuilder = new StringBuilder();
                if ("unspecified".equals(profilerTiming3.name)) {
                    stringBuilder.append("[?] ");
                } else {
                    stringBuilder.append("[").append(db + 1).append("] ");
                }

                String string3 = stringBuilder.append(profilerTiming3.name).toString();
                int eb = n + db * 9;
                context.drawTextWithShadow(this.textRenderer, string3, j, eb, profilerTiming3.getColor());
                string3 = decimalFormat.format(profilerTiming3.parentSectionUsagePercentage) + "%";
                context.drawTextWithShadow(this.textRenderer, string3, k - 50 - this.textRenderer.getWidth(string3), eb, profilerTiming3.getColor());
                string3 = decimalFormat.format(profilerTiming3.totalUsagePercentage) + "%";
                context.drawTextWithShadow(this.textRenderer, string3, k - this.textRenderer.getWidth(string3), eb, profilerTiming3.getColor());
            }
        }
    }

    public void select(int index) {
        if (this.profileResult != null) {
            List<ProfilerTiming> list = this.profileResult.getTimings(this.currentPath);
            if (!list.isEmpty()) {
                ProfilerTiming profilerTiming = list.remove(0);
                if (index == 0) {
                    if (!profilerTiming.name.isEmpty()) {
                        int i = this.currentPath.lastIndexOf(30);
                        if (i >= 0) {
                            this.currentPath = this.currentPath.substring(0, i);
                        }
                    }
                } else if (--index < list.size() && !"unspecified".equals(list.get(index).name)) {
                    if (!this.currentPath.isEmpty()) {
                        this.currentPath = this.currentPath + "\u001e";
                    }

                    this.currentPath = this.currentPath + list.get(index).name;
                }
            }
        }
    }
}

