package net.minecraft.client.realms.gui.screen;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.realms.RealmsLabel;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public abstract class RealmsScreen extends Screen {
    protected static final int field_33055 = 17;
    protected static final int field_33057 = 7;
    protected static final long MAX_FILE_SIZE = 5368709120L;
    /**
     * Hex color {@code 0xFF4C4C4C}.
     */
    protected static final int DARK_GRAY = -11776948;
    /**
     * Hex color {@code 0xFF6C6C6C}.
     */
    protected static final int GRAY = -9671572;
    /**
     * Hex color {@code 0xFF7FFF7F}.
     */
    protected static final int GREEN = -8388737;
    /**
     * Hex color {@code 0xFF3366BB}
     */
    protected static final int BLUE = -13408581;
    /**
     * Hex color {@code 0xFF6C71C4}.
     */
    protected static final int PURPLE = -9670204;
    protected static final int field_39676 = 32;
    protected static final int field_54866 = 8;
    private final List<RealmsLabel> labels = Lists.newArrayList();

    public RealmsScreen(Text text) {
        super(text);
    }

    /**
     * Moved from RealmsConstants in 20w10a
     */
    protected static int row(int index) {
        return 40 + index * 13;
    }

    protected RealmsLabel addLabel(RealmsLabel label) {
        this.labels.add(label);
        return this.addDrawable(label);
    }

    public Text narrateLabels() {
        return ScreenTexts.joinLines(this.labels.stream().map(RealmsLabel::getText).collect(Collectors.toList()));
    }
}

