package net.minecraft.client.resource.pack;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.pack.Pack;
import net.minecraft.resource.pack.PackCompatibility;
import net.minecraft.resource.pack.metadata.PackMetadataSection;
import net.minecraft.resource.pack.repository.UnopenedPack;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class UnopenedResourcePack extends UnopenedPack {
    @Nullable
    private NativeImage icon;
    @Nullable
    private Identifier iconLocation;

    public UnopenedResourcePack(
        String string, boolean bl, Supplier<Pack> supplier, Pack pack, PackMetadataSection packMetadataSection, UnopenedPack.Position position
    ) {
        super(string, bl, supplier, pack, packMetadataSection, position);
        NativeImage nativeImage = null;

        try (InputStream inputStream = pack.getRootResource("pack.png")) {
            nativeImage = NativeImage.read(inputStream);
        } catch (IOException | IllegalArgumentException var21) {
        }

        this.icon = nativeImage;
    }

    public UnopenedResourcePack(
        String string,
        boolean bl,
        Supplier<Pack> supplier,
        Text text,
        Text text2,
        PackCompatibility packCompatibility,
        UnopenedPack.Position position,
        boolean bl2,
        @Nullable NativeImage nativeImage
    ) {
        super(string, bl, supplier, text, text2, packCompatibility, position, bl2);
        this.icon = nativeImage;
    }

    public void bindIcon(TextureManager textureManager) {
        if (this.iconLocation == null) {
            if (this.icon == null) {
                this.iconLocation = new Identifier("textures/misc/unknown_pack.png");
            } else {
                this.iconLocation = textureManager.register("texturepackicon", new DynamicTexture(this.icon));
            }
        }

        textureManager.bind(this.iconLocation);
    }

    @Override
    public void close() {
        super.close();
        if (this.icon != null) {
            this.icon.close();
            this.icon = null;
        }
    }
}

