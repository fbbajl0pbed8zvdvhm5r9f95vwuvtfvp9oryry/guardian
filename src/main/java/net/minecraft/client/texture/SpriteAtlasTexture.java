package net.minecraft.client.texture;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.Writer;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.class_7764$class_12298;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.jspecify.annotations.Nullable;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class SpriteAtlasTexture extends AbstractTexture implements DynamicTexture, TextureTickListener {
    private static final Logger LOGGER = LogUtils.getLogger();
    @Deprecated
    public static final Identifier BLOCK_ATLAS_TEXTURE = Identifier.ofVanilla("textures/atlas/blocks.png");
    @Deprecated
    public static final Identifier ITEMS_ATLAS_TEXTURE = Identifier.ofVanilla("textures/atlas/items.png");
    @Deprecated
    public static final Identifier PARTICLE_ATLAS_TEXTURE = Identifier.ofVanilla("textures/atlas/particles.png");
    private List<Sprite> spritesToLoad = List.of();
    private List<class_7764$class_12298> field_64243 = List.of();
    private Map<Identifier, Sprite> sprites = Map.of();
    private @Nullable Sprite missingSprite;
    private final Identifier id;
    private final int maxTextureSize;
    private int width;
    private int height;
    private int field_64244;
    private int field_64245;
    private GpuTextureView[] field_64246 = new GpuTextureView[0];
    private @Nullable GpuBuffer field_64247;

    public SpriteAtlasTexture(Identifier identifier) {
        this.id = identifier;
        this.maxTextureSize = RenderSystem.getDevice().getMaxTextureSize();
    }

    private void createTexture(int width, int height, int mipLevel) {
        LOGGER.info("Created: {}x{}x{} {}-atlas", width, height, mipLevel, this.id);
        GpuDevice gpuDevice = RenderSystem.getDevice();
        this.close();
        this.glTexture = gpuDevice.createTexture(this.id::toString, 15, TextureFormat.RGBA8, width, height, 1, mipLevel + 1);
        this.glTextureView = gpuDevice.createTextureView(this.glTexture);
        this.width = width;
        this.height = height;
        this.field_64244 = mipLevel;
        this.field_64245 = mipLevel + 1;
        this.field_64246 = new GpuTextureView[this.field_64245];

        for (int i = 0; i <= this.field_64244; i++) {
            this.field_64246[i] = gpuDevice.createTextureView(this.glTexture, i, 1);
        }
    }

    public void upload(SpriteLoader.StitchResult stitchResult) {
        this.createTexture(stitchResult.width(), stitchResult.height(), stitchResult.mipLevel());
        this.clear();
        this.sampler = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
        this.sprites = Map.copyOf(stitchResult.sprites());
        this.missingSprite = this.sprites.get(MissingSprite.getMissingSpriteId());
        if (this.missingSprite == null) {
            throw new IllegalStateException("Atlas '" + this.id + "' (" + this.sprites.size() + " sprites) has no missing texture sprite");
        }

        List<Sprite> list = new ArrayList<>();
        List<class_7764$class_12298> list2 = new ArrayList<>();
        int i = (int)stitchResult.sprites().values().stream().filter(Sprite::isAnimated).count();
        int j = MathHelper.roundUpToMultiple(SpriteContents.field_64235, RenderSystem.getDevice().getUniformOffsetAlignment());
        int k = j * this.field_64245;
        ByteBuffer byteBuffer = MemoryUtil.memAlloc(i * k);
        int l = 0;

        for (Sprite sprite : stitchResult.sprites().values()) {
            if (sprite.isAnimated()) {
                sprite.method_76320(byteBuffer, l * k, this.field_64244, this.width, this.height, j);
                l++;
            }
        }

        GpuBuffer gpuBuffer = l > 0 ? RenderSystem.getDevice().createBuffer(() -> this.id + " sprite UBOs", GpuBuffer.USAGE_UNIFORM, byteBuffer) : null;
        l = 0;

        for (Sprite sprite2 : stitchResult.sprites().values()) {
            list.add(sprite2);
            if (sprite2.isAnimated() && gpuBuffer != null) {
                class_7764$class_12298 autoCloseable = sprite2.method_76319(gpuBuffer.slice(l * k, k), j);
                l++;
                if (autoCloseable != null) {
                    list2.add(autoCloseable);
                }
            }
        }

        this.field_64247 = gpuBuffer;
        this.spritesToLoad = list;
        this.field_64243 = List.copyOf(list2);
        this.method_76314();
        if (SharedConstants.DUMP_TEXTURE_ATLAS) {
            Path path = TextureUtil.getDebugTexturePath();

            try {
                Files.createDirectories(path);
                this.save(this.id, path);
            } catch (IOException iOException) {
                LOGGER.warn("Failed to dump atlas contents to {}", path);
            }
        }
    }

    private void method_76314() {
        GpuDevice gpuDevice = RenderSystem.getDevice();
        int i = MathHelper.roundUpToMultiple(SpriteContents.field_64235, RenderSystem.getDevice().getUniformOffsetAlignment());
        int j = i * this.field_64245;
        GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.NEAREST, true);
        List<Sprite> list = this.spritesToLoad.stream().filter(sprite -> !sprite.isAnimated()).toList();
        List<GpuTextureView[]> list2 = new ArrayList<>();
        ByteBuffer byteBuffer = MemoryUtil.memAlloc(list.size() * j);

        for (int k = 0; k < list.size(); k++) {
            Sprite sprite = list.get(k);
            sprite.method_76320(byteBuffer, k * j, this.field_64244, this.width, this.height, i);
            GpuTexture gpuTexture = gpuDevice.createTexture(
                () -> sprite.getContents().getId().toString(),
                5,
                TextureFormat.RGBA8,
                sprite.getContents().getWidth(),
                sprite.getContents().getHeight(),
                1,
                this.field_64245
            );
            GpuTextureView[] gpuTextureViews = new GpuTextureView[this.field_64245];

            for (int l = 0; l <= this.field_64244; l++) {
                sprite.upload(gpuTexture, l);
                gpuTextureViews[l] = gpuDevice.createTextureView(gpuTexture);
            }

            list2.add(gpuTextureViews);
        }

        try (GpuBuffer gpuBuffer = gpuDevice.createBuffer(() -> "SpriteAnimationInfo", GpuBuffer.USAGE_UNIFORM, byteBuffer)) {
            for (int m = 0; m < this.field_64245; m++) {
                try (RenderPass renderPass = RenderSystem.getDevice()
                        .createCommandEncoder()
                        .createRenderPass(() -> "Animate " + this.id, this.field_64246[m], OptionalInt.empty())) {
                    renderPass.setPipeline(RenderPipelines.ANIMATE_SPRITE_BLIT);

                    for (int n = 0; n < list.size(); n++) {
                        renderPass.bindTexture("Sprite", list2.get(n)[m], gpuSampler);
                        renderPass.setUniform("SpriteAnimationInfo", gpuBuffer.slice(n * j + m * i, SpriteContents.field_64235));
                        renderPass.draw(0, 6);
                    }
                }
            }
        }

        for (GpuTextureView[] gpuTextureViews2 : list2) {
            for (GpuTextureView gpuTextureView : gpuTextureViews2) {
                gpuTextureView.close();
                gpuTextureView.texture().close();
            }
        }

        MemoryUtil.memFree(byteBuffer);
        this.method_76669();
    }

    @Override
    public void save(Identifier id, Path path) throws IOException {
        String string = id.toUnderscoreSeparatedString();
        TextureUtil.writeAsPNG(path, string, this.getGlTexture(), this.field_64244, color -> color);
        dumpAtlasInfos(path, string, this.sprites);
    }

    private static void dumpAtlasInfos(Path path, String id, Map<Identifier, Sprite> sprites) {
        Path path2 = path.resolve(id + ".txt");

        try (Writer writer = Files.newBufferedWriter(path2)) {
            for (Entry<Identifier, Sprite> entry : sprites.entrySet().stream().sorted(Entry.comparingByKey()).toList()) {
                Sprite sprite = entry.getValue();
                writer.write(
                    String.format(
                        Locale.ROOT,
                        "%s\tx=%d\ty=%d\tw=%d\th=%d%n",
                        entry.getKey(),
                        sprite.getX(),
                        sprite.getY(),
                        sprite.getContents().getWidth(),
                        sprite.getContents().getHeight()
                    )
                );
            }
        } catch (IOException iOException) {
            LOGGER.warn("Failed to write file {}", path2, iOException);
        }
    }

    public void tickAnimatedSprites() {
        if (this.glTexture != null) {
            for (class_7764$class_12298 autoCloseable : this.field_64243) {
                autoCloseable.method_76307();
            }

            this.method_76669();
        }
    }

    private void method_76669() {
        if (this.field_64243.stream().anyMatch(class_7764$class_12298::method_76310)) {
            for (int i = 0; i <= this.field_64244; i++) {
                try (RenderPass renderPass = RenderSystem.getDevice()
                        .createCommandEncoder()
                        .createRenderPass(() -> "Animate " + this.id, this.field_64246[i], OptionalInt.empty())) {
                    for (class_7764$class_12298 autoCloseable : this.field_64243) {
                        if (autoCloseable.method_76310()) {
                            autoCloseable.method_76309(renderPass, autoCloseable.method_76308(i));
                        }
                    }
                }
            }
        }
    }

    @Override
    public void tick() {
        this.tickAnimatedSprites();
    }

    public Sprite getSprite(Identifier id) {
        Sprite sprite = this.sprites.getOrDefault(id, this.missingSprite);
        if (sprite == null) {
            throw new IllegalStateException("Tried to lookup sprite, but atlas is not initialized");
        } else {
            return sprite;
        }
    }

    public Sprite getMissingSprite() {
        return Objects.requireNonNull(this.missingSprite, "Atlas not initialized");
    }

    public void clear() {
        this.spritesToLoad.forEach(Sprite::close);
        this.spritesToLoad = List.of();
        this.field_64243 = List.of();
        this.sprites = Map.of();
        this.missingSprite = null;
    }

    @Override
    public void close() {
        super.close();

        for (GpuTextureView gpuTextureView : this.field_64246) {
            gpuTextureView.close();
        }

        for (class_7764$class_12298 autoCloseable : this.field_64243) {
            autoCloseable.close();
        }

        if (this.field_64247 != null) {
            this.field_64247.close();
            this.field_64247 = null;
        }
    }

    public Identifier getId() {
        return this.id;
    }

    public int getMaxTextureSize() {
        return this.maxTextureSize;
    }

    int getWidth() {
        return this.width;
    }

    int getHeight() {
        return this.height;
    }
}

