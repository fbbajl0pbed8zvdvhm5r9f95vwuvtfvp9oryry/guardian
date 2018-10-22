package net.minecraft;

import java.io.IOException;
import java.io.InputStream;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class class_4286 extends class_4465 {
    @Nullable
    private final class_4277 field_21044;
    @Nullable
    private Identifier field_21045;

    public class_4286(String string, boolean bl, Supplier<class_4454> supplier, class_4454 closeable, class_4458 lvt5, class_4465.class_4466 enum_) {
        super(string, bl, supplier, closeable, lvt5, enum_);
        class_4277 autoCloseable = null;

        try (InputStream inputStream = closeable.method_21330("pack.png")) {
            autoCloseable = class_4277.method_19472(inputStream);
        } catch (IOException | IllegalArgumentException var21) {
        }

        this.field_21044 = autoCloseable;
    }

    public class_4286(
        String string,
        boolean bl,
        Supplier<class_4454> supplier,
        Text text,
        Text text2,
        class_4461 enum_,
        class_4465.class_4466 enum_2,
        boolean bl2,
        @Nullable class_4277 autoCloseable
    ) {
        super(string, bl, supplier, text, text2, enum_, enum_2, bl2);
        this.field_21044 = autoCloseable;
    }

    public void method_19556(TextureManager textureManager) {
        if (this.field_21045 == null) {
            if (this.field_21044 == null) {
                this.field_21045 = new Identifier("textures/misc/unknown_pack.png");
            } else {
                this.field_21045 = textureManager.registerDynamicTexture("texturepackicon", new NativeImageBackedTexture(this.field_21044));
            }
        }

        textureManager.bindTexture(this.field_21045);
    }
}

