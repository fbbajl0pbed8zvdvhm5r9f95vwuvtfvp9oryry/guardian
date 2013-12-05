package net.minecraft.client.gui.screen.resourcepack;

import com.google.gson.JsonParseException;
import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ResourcePacksScreen;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.texture.TextureUtil;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.metadata.ResourcePackMetadata;
import net.minecraft.client.resource.pack.ResourcePack;
import net.minecraft.text.Formatting;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class DefaultResourcePackEntry extends ResourcePackEntry {
    private static final Logger LOGGER = LogManager.getLogger();
    private final ResourcePack pack = this.minecraft.getResourcePacks().defaultPack;
    private final Identifier iconLocation;

    public DefaultResourcePackEntry(ResourcePacksScreen var1) {
        super(var1);

        DynamicTexture var2;
        try {
            var2 = new DynamicTexture(this.pack.getIcon());
        } catch (IOException var4) {
            var2 = TextureUtil.MISSING_TEXTURE;
        }

        this.iconLocation = this.minecraft.getTextureManager().register("texturepackicon", var2);
    }

    @Override
    protected String getDescription() {
        try {
            ResourcePackMetadata var1 = (ResourcePackMetadata)this.pack.getMetadataSection(this.minecraft.getResourcePacks().metadataSerializers, "pack");
            if (var1 != null) {
                return var1.getDescription().getFormattedString();
            }
        } catch (JsonParseException var2) {
            LOGGER.error("Couldn't load metadata info", var2);
        } catch (IOException var3) {
            LOGGER.error("Couldn't load metadata info", var3);
        }

        return Formatting.RED + "Missing " + "pack.mcmeta" + " :(";
    }

    @Override
    protected boolean canMoveRight() {
        return false;
    }

    @Override
    protected boolean canMoveLeft() {
        return false;
    }

    @Override
    protected boolean canMoveUp() {
        return false;
    }

    @Override
    protected boolean canMoveDown() {
        return false;
    }

    @Override
    protected String getName() {
        return "Default";
    }

    @Override
    protected void bindIcon() {
        this.minecraft.getTextureManager().bind(this.iconLocation);
    }

    @Override
    protected boolean canMove() {
        return false;
    }
}

