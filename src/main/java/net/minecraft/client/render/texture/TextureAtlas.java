package net.minecraft.client.render.texture;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.item.Item;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class TextureAtlas extends AbstractTexture implements TickableTexture, SpriteRegistry {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final Identifier BLOCKS_LOCATION = new Identifier("textures/atlas/blocks.png");
    public static final Identifier ITEMS_LOCATION = new Identifier("textures/atlas/items.png");
    private final List animatedSprites = Lists.newArrayList();
    private final Map sourcedSprites = Maps.newHashMap();
    private final Map stitchedSprites = Maps.newHashMap();
    private final int type;
    private final String path;
    private int maxMipLevel;
    private int anisotropicFiltering = 1;
    private final TextureAtlasSprite missingSprite = new TextureAtlasSprite("missingno");

    public TextureAtlas(int var1, String var2) {
        this.type = var1;
        this.path = var2;
        this.registerSprites();
    }

    private void loadMissingTexture() {
        int[] var1;
        if (this.anisotropicFiltering > 1.0F) {
            byte var2 = 16;
            byte var3 = 32;
            byte var4 = 32;
            this.missingSprite.setWidth(32);
            this.missingSprite.setHeight(32);
            var1 = new int[1024];
            System.arraycopy(TextureUtil.MISSING_DATA, 0, var1, 0, TextureUtil.MISSING_DATA.length);
            TextureUtil.setTextureFrames(var1, 16, 16);
        } else {
            var1 = TextureUtil.MISSING_DATA;
            this.missingSprite.setWidth(16);
            this.missingSprite.setHeight(16);
        }

        this.missingSprite.setFrames(Lists.newArrayList(TextureUtil.generateMipmaps(this.maxMipLevel, this.missingSprite.getWidth(), var1)));
    }

    @Override
    public void load(ResourceManager var1) {
        this.loadMissingTexture();
        this.loadAndStitch(var1);
    }

    public void loadAndStitch(ResourceManager var1) {
        int var2 = Minecraft.getMaxTextureSize();
        Stitcher var3 = new Stitcher(var2, var2, true, 0, this.maxMipLevel);
        this.stitchedSprites.clear();
        this.animatedSprites.clear();

        for (Entry var5 : this.sourcedSprites.entrySet()) {
            Identifier var6 = new Identifier((String)var5.getKey());
            TextureAtlasSprite var7 = (TextureAtlasSprite)var5.getValue();
            Identifier var8 = new Identifier(var6.getNamespace(), String.format("%s/%s%s", this.path, var6.getPath(), ".png"));

            try {
                var7.load(var1.getResource(var8), this.maxMipLevel, this.anisotropicFiltering > 1.0F);
            } catch (RuntimeException var13) {
                LOGGER.error("Unable to parse animation metadata from " + var8, var13);
                continue;
            } catch (IOException var14) {
                LOGGER.error("Using missing texture, unable to load " + var8, var14);
                continue;
            }

            var3.registerSprite(var7);
        }

        var3.registerSprite(this.missingSprite);

        try {
            var3.stitch();
        } catch (StitcherException var12) {
            throw var12;
        }

        TextureUtil.prepare(this.getGlId(), this.maxMipLevel, var3.getWidth(), var3.getHeight(), this.anisotropicFiltering);
        HashMap var15 = Maps.newHashMap(this.sourcedSprites);

        for (TextureAtlasSprite var18 : var3.collectSprites()) {
            String var20 = var18.getName();
            var15.remove(var20);
            this.stitchedSprites.put(var20, var18);

            try {
                TextureUtil.upload(var18.getFrame(0), var18.getWidth(), var18.getHeight(), var18.getX(), var18.getY(), false, false);
            } catch (Throwable var11) {
                CrashReport var9 = CrashReport.of(var11, "Stitching texture atlas");
                CrashReportCategory var10 = var9.addCategory("Texture being stitched together");
                var10.add("Atlas path", this.path);
                var10.add("Sprite", var18);
                throw new CrashException(var9);
            }

            if (var18.isAnimated()) {
                this.animatedSprites.add(var18);
            } else {
                var18.clearFrames();
            }
        }

        for (TextureAtlasSprite var19 : var15.values()) {
            var19.set(this.missingSprite);
        }
    }

    private void registerSprites() {
        this.sourcedSprites.clear();
        if (this.type == 0) {
            for (Block var2 : Block.REGISTRY) {
                if (var2.getMaterial() != Material.AIR) {
                    var2.registerSprites(this);
                }
            }

            Minecraft.getInstance().worldRenderer.registerSprites(this);
            EntityRenderDispatcher.INSTANCE.registerSprites(this);
        }

        for (Item var4 : Item.REGISTRY) {
            if (var4 != null && var4.getAtlasType() == this.type) {
                var4.registerSprites(this);
            }
        }
    }

    public TextureAtlasSprite getSprite(String var1) {
        TextureAtlasSprite var2 = (TextureAtlasSprite)this.stitchedSprites.get(var1);
        if (var2 == null) {
            var2 = this.missingSprite;
        }

        return var2;
    }

    public void bindAndTick() {
        TextureUtil.bind(this.getGlId());

        for (TextureAtlasSprite var2 : this.animatedSprites) {
            var2.tick();
        }
    }

    @Override
    public Sprite registerSprite(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("Name cannot be null!");
        }

        TextureAtlasSprite var2 = (TextureAtlasSprite)this.sourcedSprites.get(var1);
        if (var2 == null) {
            if (this.type == 1) {
                if ("clock".equals(var1)) {
                    var2 = new ClockSprite(var1);
                } else if ("compass".equals(var1)) {
                    var2 = new CompassSprite(var1);
                } else {
                    var2 = new TextureAtlasSprite(var1);
                }
            } else {
                var2 = new TextureAtlasSprite(var1);
            }

            this.sourcedSprites.put(var1, var2);
        }

        return var2;
    }

    public int getType() {
        return this.type;
    }

    @Override
    public void tick() {
        this.bindAndTick();
    }

    public void setMaxMipLevel(int var1) {
        this.maxMipLevel = var1;
    }

    public void setAnisotropicFiltering(int var1) {
        this.anisotropicFiltering = var1;
    }
}

