package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.screen.ingame.BookEditScreen;
import net.minecraft.client.util.Rect2i;
import net.minecraft.text.Style;

@Environment(EnvType.CLIENT)
class class_473$class_5233 {
    private static final class_473$class_5233 field_24271 = new class_473$class_5233(
        "",
        new class_473$class_5234(0, 0),
        true,
        new int[]{0},
        new BookEditScreen.Position[]{new BookEditScreen.Position(Style.EMPTY, "", 0, 0)},
        new Rect2i[0]
    );
    private final String field_24272;
    private final class_473$class_5234 field_24273;
    private final boolean field_24274;
    private final int[] field_24275;
    private final BookEditScreen.Position[] field_24276;
    private final Rect2i[] field_24277;

    public class_473$class_5233(String string, class_473$class_5234 lvt2, boolean bl, int[] is, BookEditScreen.Position[] positions, Rect2i[] rect2is) {
        this.field_24272 = string;
        this.field_24273 = lvt2;
        this.field_24274 = bl;
        this.field_24275 = is;
        this.field_24276 = positions;
        this.field_24277 = rect2is;
    }

    public int method_27602(TextRenderer textRenderer, class_473$class_5234 lvt2) {
        int i = lvt2.field_24282 / 9;
        if (i < 0) {
            return 0;
        }

        if (i >= this.field_24276.length) {
            return this.field_24272.length();
        }

        BookEditScreen.Position position = this.field_24276[i];
        return this.field_24275[i]
            + textRenderer.getTextHandler()
                .getTrimmedLength(BookEditScreen.Position.method_27609(position), lvt2.field_24281, BookEditScreen.Position.method_27610(position));
    }

    public int method_27601(int i, int j) {
        int k = BookEditScreen.method_27587(this.field_24275, i);
        int l = k + j;
        int o;
        if (0 <= l && l < this.field_24275.length) {
            int m = i - this.field_24275[k];
            int n = BookEditScreen.Position.method_27609(this.field_24276[l]).length();
            o = this.field_24275[l] + Math.min(m, n);
        } else {
            o = i;
        }

        return o;
    }

    public int method_27600(int i) {
        int j = BookEditScreen.method_27587(this.field_24275, i);
        return this.field_24275[j];
    }

    public int method_27604(int i) {
        int j = BookEditScreen.method_27587(this.field_24275, i);
        return this.field_24275[j] + BookEditScreen.Position.method_27609(this.field_24276[j]).length();
    }
}

