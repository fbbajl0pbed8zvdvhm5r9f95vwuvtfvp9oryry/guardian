package net.minecraft.client.gui.screen.resourcepack;

import com.google.gson.JsonParseException;
import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ResourcePacksScreen;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.texture.TextureUtil;
import net.minecraft.client.resource.metadata.ResourcePackMetadata;
import net.minecraft.client.resource.pack.ResourcePack;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ServerResourcePackEntry extends ResourcePackEntry {
    private static final Logger LOGGER = LogManager.getLogger();
    private final ResourcePack pack;
    private final Identifier iconLocation;

    public ServerResourcePackEntry(ResourcePacksScreen resourcePacksScreen, ResourcePack resourcePack) {
        super(resourcePacksScreen);
        this.pack = resourcePack;

        DynamicTexture dynamicTexture;
        try {
            dynamicTexture = new DynamicTexture(resourcePack.getIcon());
        } catch (IOException iOException) {
            dynamicTexture = TextureUtil.MISSING_TEXTURE;
        }

        this.iconLocation = this.minecraft.getTextureManager().register("texturepackicon", dynamicTexture);
    }

    @Override
    protected int getFormat() {
        return 2;
    }

    @Override
    protected String getDescription() {
        try {
            ResourcePackMetadata resourcePackMetadata = this.pack.getMetadataSection(this.minecraft.getResourcePacks().metadataSerializers, "pack");
            if (resourcePackMetadata != null) {
                return resourcePackMetadata.getDescription().getFormattedString();
            }
        } catch (JsonParseException jsonParseException) {
            LOGGER.error("Couldn't load metadata info", jsonParseException);
        } catch (IOException iOException) {
            LOGGER.error("Couldn't load metadata info", iOException);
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
        return "Server";
    }

    @Override
    protected void bindIcon() {
        this.minecraft.getTextureManager().bind(this.iconLocation);
    }

    @Override
    protected boolean canMove() {
        return false;
    }

    @Override
    public boolean m_42427629() {
        return true;
    }
}

