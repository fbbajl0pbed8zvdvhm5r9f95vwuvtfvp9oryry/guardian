package net.minecraft;

import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.world.WorldListWidget;
import net.minecraft.world.level.storage.LevelSummary;

@Environment(EnvType.CLIENT)
public class class_528$class_11780 {
    private final MinecraftClient field_62192;
    private final Screen field_62193;
    private int field_62194;
    private int field_62195;
    private String field_62196 = "";
    private WorldListWidget.class_11781 field_62197 = WorldListWidget.class_11781.SINGLEPLAYER;
    @Nullable
    private WorldListWidget field_62198 = null;
    @Nullable
    private Consumer<LevelSummary> field_62199 = null;
    @Nullable
    private Consumer<WorldListWidget.WorldEntry> field_62200 = null;

    public class_528$class_11780(MinecraftClient minecraftClient, Screen screen) {
        this.field_62192 = minecraftClient;
        this.field_62193 = screen;
    }

    public class_528$class_11780 method_73456(int i) {
        this.field_62194 = i;
        return this;
    }

    public class_528$class_11780 method_73461(int i) {
        this.field_62195 = i;
        return this;
    }

    public class_528$class_11780 method_73458(String string) {
        this.field_62196 = string;
        return this;
    }

    public class_528$class_11780 method_73457(@Nullable WorldListWidget worldListWidget) {
        this.field_62198 = worldListWidget;
        return this;
    }

    public class_528$class_11780 method_73459(Consumer<LevelSummary> consumer) {
        this.field_62199 = consumer;
        return this;
    }

    public class_528$class_11780 method_73462(Consumer<WorldListWidget.WorldEntry> consumer) {
        this.field_62200 = consumer;
        return this;
    }

    public class_528$class_11780 method_73455() {
        this.field_62197 = WorldListWidget.class_11781.UPLOAD_WORLD;
        return this;
    }

    public WorldListWidget method_73460() {
        return new WorldListWidget(
            this.field_62193,
            this.field_62192,
            this.field_62194,
            this.field_62195,
            this.field_62196,
            this.field_62198,
            this.field_62199,
            this.field_62200,
            this.field_62197
        );
    }
}

