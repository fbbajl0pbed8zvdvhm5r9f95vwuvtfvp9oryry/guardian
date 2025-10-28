package net.minecraft.client.renderer.rendertype;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.blockentity.AbstractEndPortalRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public class RenderTypes {
    static final BiFunction<ResourceLocation, Boolean, RenderType> OUTLINE = Util.memoize(
        (resourceLocation, boolean_) -> RenderType.create(
            "outline",
            RenderSetup.builder(boolean_ ? RenderPipelines.OUTLINE_CULL : RenderPipelines.OUTLINE_NO_CULL)
                .withTexture("Sampler0", resourceLocation)
                .setOutputTarget(OutputTarget.OUTLINE_TARGET)
                .setOutline(RenderSetup.OutlineProperty.IS_OUTLINE)
                .createRenderSetup()
        )
    );
    private static final RenderType SOLID = RenderType.create(
        "solid",
        RenderSetup.builder(RenderPipelines.SOLID_BLOCK)
            .useLightmap()
            .withTexture("Sampler0", TextureAtlas.LOCATION_BLOCKS)
            .affectsCrumbling()
            .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
            .createRenderSetup()
    );
    private static final RenderType CUTOUT = RenderType.create(
        "cutout",
        RenderSetup.builder(RenderPipelines.CUTOUT_BLOCK)
            .useLightmap()
            .withTexture("Sampler0", TextureAtlas.LOCATION_BLOCKS)
            .affectsCrumbling()
            .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
            .createRenderSetup()
    );
    private static final RenderType TRANSLUCENT_MOVING_BLOCK = RenderType.create(
        "translucent_moving_block",
        RenderSetup.builder(RenderPipelines.TRANSLUCENT_MOVING_BLOCK)
            .useLightmap()
            .withTexture("Sampler0", TextureAtlas.LOCATION_BLOCKS)
            .setOutputTarget(OutputTarget.ITEM_ENTITY_TARGET)
            .sortOnUpload()
            .bufferSize(786432)
            .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
            .createRenderSetup()
    );
    private static final Function<ResourceLocation, RenderType> ARMOR_CUTOUT_NO_CULL = Util.memoize(
        resourceLocation -> {
            RenderSetup renderSetup = RenderSetup.builder(RenderPipelines.ARMOR_CUTOUT_NO_CULL)
                .withTexture("Sampler0", resourceLocation)
                .useLightmap()
                .useOverlay()
                .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
                .affectsCrumbling()
                .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                .createRenderSetup();
            return RenderType.create("armor_cutout_no_cull", renderSetup);
        }
    );
    private static final Function<ResourceLocation, RenderType> ARMOR_TRANSLUCENT = Util.memoize(
        resourceLocation -> {
            RenderSetup renderSetup = RenderSetup.builder(RenderPipelines.ARMOR_TRANSLUCENT)
                .withTexture("Sampler0", resourceLocation)
                .useLightmap()
                .useOverlay()
                .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
                .affectsCrumbling()
                .sortOnUpload()
                .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                .createRenderSetup();
            return RenderType.create("armor_translucent", renderSetup);
        }
    );
    private static final Function<ResourceLocation, RenderType> ENTITY_SOLID = Util.memoize(
        resourceLocation -> {
            RenderSetup renderSetup = RenderSetup.builder(RenderPipelines.ENTITY_SOLID)
                .withTexture("Sampler0", resourceLocation)
                .useLightmap()
                .useOverlay()
                .affectsCrumbling()
                .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                .createRenderSetup();
            return RenderType.create("entity_solid", renderSetup);
        }
    );
    private static final Function<ResourceLocation, RenderType> ENTITY_SOLID_Z_OFFSET_FORWARD = Util.memoize(
        resourceLocation -> {
            RenderSetup renderSetup = RenderSetup.builder(RenderPipelines.ENTITY_SOLID_Z_OFFSET_FORWARD)
                .withTexture("Sampler0", resourceLocation)
                .useLightmap()
                .useOverlay()
                .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING_FORWARD)
                .affectsCrumbling()
                .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                .createRenderSetup();
            return RenderType.create("entity_solid_z_offset_forward", renderSetup);
        }
    );
    private static final Function<ResourceLocation, RenderType> ENTITY_CUTOUT = Util.memoize(
        resourceLocation -> {
            RenderSetup renderSetup = RenderSetup.builder(RenderPipelines.ENTITY_CUTOUT)
                .withTexture("Sampler0", resourceLocation)
                .useLightmap()
                .useOverlay()
                .affectsCrumbling()
                .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                .createRenderSetup();
            return RenderType.create("entity_cutout", renderSetup);
        }
    );
    private static final BiFunction<ResourceLocation, Boolean, RenderType> ENTITY_CUTOUT_NO_CULL = Util.memoize(
        (resourceLocation, boolean_) -> {
            RenderSetup renderSetup = RenderSetup.builder(RenderPipelines.ENTITY_CUTOUT_NO_CULL)
                .withTexture("Sampler0", resourceLocation)
                .useLightmap()
                .useOverlay()
                .affectsCrumbling()
                .setOutline(boolean_ ? RenderSetup.OutlineProperty.AFFECTS_OUTLINE : RenderSetup.OutlineProperty.NONE)
                .createRenderSetup();
            return RenderType.create("entity_cutout_no_cull", renderSetup);
        }
    );
    private static final BiFunction<ResourceLocation, Boolean, RenderType> ENTITY_CUTOUT_NO_CULL_Z_OFFSET = Util.memoize(
        (resourceLocation, boolean_) -> {
            RenderSetup renderSetup = RenderSetup.builder(RenderPipelines.ENTITY_CUTOUT_NO_CULL_Z_OFFSET)
                .withTexture("Sampler0", resourceLocation)
                .useLightmap()
                .useOverlay()
                .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
                .affectsCrumbling()
                .setOutline(boolean_ ? RenderSetup.OutlineProperty.AFFECTS_OUTLINE : RenderSetup.OutlineProperty.NONE)
                .createRenderSetup();
            return RenderType.create("entity_cutout_no_cull_z_offset", renderSetup);
        }
    );
    private static final Function<ResourceLocation, RenderType> ITEM_ENTITY_TRANSLUCENT_CULL = Util.memoize(
        resourceLocation -> {
            RenderSetup renderSetup = RenderSetup.builder(RenderPipelines.ITEM_ENTITY_TRANSLUCENT_CULL)
                .withTexture("Sampler0", resourceLocation)
                .setOutputTarget(OutputTarget.ITEM_ENTITY_TARGET)
                .useLightmap()
                .useOverlay()
                .affectsCrumbling()
                .sortOnUpload()
                .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                .createRenderSetup();
            return RenderType.create("item_entity_translucent_cull", renderSetup);
        }
    );
    private static final BiFunction<ResourceLocation, Boolean, RenderType> ENTITY_TRANSLUCENT = Util.memoize(
        (resourceLocation, boolean_) -> {
            RenderSetup renderSetup = RenderSetup.builder(RenderPipelines.ENTITY_TRANSLUCENT)
                .withTexture("Sampler0", resourceLocation)
                .useLightmap()
                .useOverlay()
                .affectsCrumbling()
                .sortOnUpload()
                .setOutline(boolean_ ? RenderSetup.OutlineProperty.AFFECTS_OUTLINE : RenderSetup.OutlineProperty.NONE)
                .createRenderSetup();
            return RenderType.create("entity_translucent", renderSetup);
        }
    );
    private static final BiFunction<ResourceLocation, Boolean, RenderType> ENTITY_TRANSLUCENT_EMISSIVE = Util.memoize(
        (resourceLocation, boolean_) -> {
            RenderSetup renderSetup = RenderSetup.builder(RenderPipelines.ENTITY_TRANSLUCENT_EMISSIVE)
                .withTexture("Sampler0", resourceLocation)
                .useOverlay()
                .affectsCrumbling()
                .sortOnUpload()
                .setOutline(boolean_ ? RenderSetup.OutlineProperty.AFFECTS_OUTLINE : RenderSetup.OutlineProperty.NONE)
                .createRenderSetup();
            return RenderType.create("entity_translucent_emissive", renderSetup);
        }
    );
    private static final Function<ResourceLocation, RenderType> ENTITY_SMOOTH_CUTOUT = Util.memoize(
        resourceLocation -> {
            RenderSetup renderSetup = RenderSetup.builder(RenderPipelines.ENTITY_SMOOTH_CUTOUT)
                .withTexture("Sampler0", resourceLocation)
                .useLightmap()
                .useOverlay()
                .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                .createRenderSetup();
            return RenderType.create("entity_smooth_cutout", renderSetup);
        }
    );
    private static final BiFunction<ResourceLocation, Boolean, RenderType> BEACON_BEAM = Util.memoize(
        (resourceLocation, boolean_) -> {
            RenderSetup renderSetup = RenderSetup.builder(boolean_ ? RenderPipelines.BEACON_BEAM_TRANSLUCENT : RenderPipelines.BEACON_BEAM_OPAQUE)
                .withTexture("Sampler0", resourceLocation)
                .sortOnUpload()
                .createRenderSetup();
            return RenderType.create("beacon_beam", renderSetup);
        }
    );
    private static final Function<ResourceLocation, RenderType> ENTITY_DECAL = Util.memoize(
        resourceLocation -> {
            RenderSetup renderSetup = RenderSetup.builder(RenderPipelines.ENTITY_DECAL)
                .withTexture("Sampler0", resourceLocation)
                .useLightmap()
                .useOverlay()
                .createRenderSetup();
            return RenderType.create("entity_decal", renderSetup);
        }
    );
    private static final Function<ResourceLocation, RenderType> ENTITY_NO_OUTLINE = Util.memoize(
        resourceLocation -> {
            RenderSetup renderSetup = RenderSetup.builder(RenderPipelines.ENTITY_NO_OUTLINE)
                .withTexture("Sampler0", resourceLocation)
                .useLightmap()
                .useOverlay()
                .sortOnUpload()
                .createRenderSetup();
            return RenderType.create("entity_no_outline", renderSetup);
        }
    );
    private static final Function<ResourceLocation, RenderType> ENTITY_SHADOW = Util.memoize(
        resourceLocation -> {
            RenderSetup renderSetup = RenderSetup.builder(RenderPipelines.ENTITY_SHADOW)
                .withTexture("Sampler0", resourceLocation)
                .useLightmap()
                .useOverlay()
                .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
                .createRenderSetup();
            return RenderType.create("entity_shadow", renderSetup);
        }
    );
    private static final Function<ResourceLocation, RenderType> DRAGON_EXPLOSION_ALPHA = Util.memoize(
        resourceLocation -> {
            RenderSetup renderSetup = RenderSetup.builder(RenderPipelines.DRAGON_EXPLOSION_ALPHA)
                .withTexture("Sampler0", resourceLocation)
                .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                .createRenderSetup();
            return RenderType.create("entity_alpha", renderSetup);
        }
    );
    private static final Function<ResourceLocation, RenderType> EYES = Util.memoize(
        resourceLocation -> RenderType.create(
            "eyes", RenderSetup.builder(RenderPipelines.EYES).withTexture("Sampler0", resourceLocation).sortOnUpload().createRenderSetup()
        )
    );
    private static final RenderType LEASH = RenderType.create("leash", RenderSetup.builder(RenderPipelines.LEASH).useLightmap().createRenderSetup());
    private static final RenderType WATER_MASK = RenderType.create("water_mask", RenderSetup.builder(RenderPipelines.WATER_MASK).createRenderSetup());
    private static final RenderType ARMOR_ENTITY_GLINT = RenderType.create(
        "armor_entity_glint",
        RenderSetup.builder(RenderPipelines.GLINT)
            .withTexture("Sampler0", ItemRenderer.ENCHANTED_GLINT_ARMOR)
            .setTextureTransform(TextureTransform.ARMOR_ENTITY_GLINT_TEXTURING)
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .createRenderSetup()
    );
    private static final RenderType GLINT_TRANSLUCENT = RenderType.create(
        "glint_translucent",
        RenderSetup.builder(RenderPipelines.GLINT)
            .withTexture("Sampler0", ItemRenderer.ENCHANTED_GLINT_ITEM)
            .setTextureTransform(TextureTransform.GLINT_TEXTURING)
            .setOutputTarget(OutputTarget.ITEM_ENTITY_TARGET)
            .createRenderSetup()
    );
    private static final RenderType GLINT = RenderType.create(
        "glint",
        RenderSetup.builder(RenderPipelines.GLINT)
            .withTexture("Sampler0", ItemRenderer.ENCHANTED_GLINT_ITEM)
            .setTextureTransform(TextureTransform.GLINT_TEXTURING)
            .createRenderSetup()
    );
    private static final RenderType ENTITY_GLINT = RenderType.create(
        "entity_glint",
        RenderSetup.builder(RenderPipelines.GLINT)
            .withTexture("Sampler0", ItemRenderer.ENCHANTED_GLINT_ITEM)
            .setTextureTransform(TextureTransform.ENTITY_GLINT_TEXTURING)
            .createRenderSetup()
    );
    private static final Function<ResourceLocation, RenderType> CRUMBLING = Util.memoize(
        resourceLocation -> RenderType.create(
            "crumbling", RenderSetup.builder(RenderPipelines.CRUMBLING).withTexture("Sampler0", resourceLocation).sortOnUpload().createRenderSetup()
        )
    );
    private static final Function<ResourceLocation, RenderType> TEXT = Util.memoize(
        resourceLocation -> RenderType.create(
            "text", RenderSetup.builder(RenderPipelines.TEXT).withTexture("Sampler0", resourceLocation).useLightmap().bufferSize(786432).createRenderSetup()
        )
    );
    private static final RenderType TEXT_BACKGROUND = RenderType.create(
        "text_background", RenderSetup.builder(RenderPipelines.TEXT_BACKGROUND).useLightmap().sortOnUpload().createRenderSetup()
    );
    private static final Function<ResourceLocation, RenderType> TEXT_INTENSITY = Util.memoize(
        resourceLocation -> RenderType.create(
            "text_intensity",
            RenderSetup.builder(RenderPipelines.TEXT_INTENSITY).withTexture("Sampler0", resourceLocation).useLightmap().bufferSize(786432).createRenderSetup()
        )
    );
    private static final Function<ResourceLocation, RenderType> TEXT_POLYGON_OFFSET = Util.memoize(
        resourceLocation -> RenderType.create(
            "text_polygon_offset",
            RenderSetup.builder(RenderPipelines.TEXT_POLYGON_OFFSET).withTexture("Sampler0", resourceLocation).useLightmap().sortOnUpload().createRenderSetup()
        )
    );
    private static final Function<ResourceLocation, RenderType> TEXT_INTENSITY_POLYGON_OFFSET = Util.memoize(
        resourceLocation -> RenderType.create(
            "text_intensity_polygon_offset",
            RenderSetup.builder(RenderPipelines.TEXT_INTENSITY).withTexture("Sampler0", resourceLocation).useLightmap().sortOnUpload().createRenderSetup()
        )
    );
    private static final Function<ResourceLocation, RenderType> TEXT_SEE_THROUGH = Util.memoize(
        resourceLocation -> RenderType.create(
            "text_see_through",
            RenderSetup.builder(RenderPipelines.TEXT_SEE_THROUGH).withTexture("Sampler0", resourceLocation).useLightmap().createRenderSetup()
        )
    );
    private static final RenderType TEXT_BACKGROUND_SEE_THROUGH = RenderType.create(
        "text_background_see_through", RenderSetup.builder(RenderPipelines.TEXT_BACKGROUND_SEE_THROUGH).useLightmap().sortOnUpload().createRenderSetup()
    );
    private static final Function<ResourceLocation, RenderType> TEXT_INTENSITY_SEE_THROUGH = Util.memoize(
        resourceLocation -> RenderType.create(
            "text_intensity_see_through",
            RenderSetup.builder(RenderPipelines.TEXT_INTENSITY_SEE_THROUGH)
                .withTexture("Sampler0", resourceLocation)
                .useLightmap()
                .sortOnUpload()
                .createRenderSetup()
        )
    );
    private static final RenderType LIGHTNING = RenderType.create(
        "lightning", RenderSetup.builder(RenderPipelines.LIGHTNING).setOutputTarget(OutputTarget.WEATHER_TARGET).sortOnUpload().createRenderSetup()
    );
    private static final RenderType DRAGON_RAYS = RenderType.create("dragon_rays", RenderSetup.builder(RenderPipelines.DRAGON_RAYS).createRenderSetup());
    private static final RenderType DRAGON_RAYS_DEPTH = RenderType.create(
        "dragon_rays_depth", RenderSetup.builder(RenderPipelines.DRAGON_RAYS_DEPTH).createRenderSetup()
    );
    private static final RenderType TRIPWIRE = RenderType.create(
        "tripwire",
        RenderSetup.builder(RenderPipelines.TRIPWIRE_BLOCK)
            .useLightmap()
            .withTexture("Sampler0", TextureAtlas.LOCATION_BLOCKS)
            .setOutputTarget(OutputTarget.WEATHER_TARGET)
            .affectsCrumbling()
            .sortOnUpload()
            .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
            .createRenderSetup()
    );
    private static final RenderType END_PORTAL = RenderType.create(
        "end_portal",
        RenderSetup.builder(RenderPipelines.END_PORTAL)
            .withTexture("Sampler0", AbstractEndPortalRenderer.END_SKY_LOCATION)
            .withTexture("Sampler1", AbstractEndPortalRenderer.END_PORTAL_LOCATION)
            .createRenderSetup()
    );
    private static final RenderType END_GATEWAY = RenderType.create(
        "end_gateway",
        RenderSetup.builder(RenderPipelines.END_GATEWAY)
            .withTexture("Sampler0", AbstractEndPortalRenderer.END_SKY_LOCATION)
            .withTexture("Sampler1", AbstractEndPortalRenderer.END_PORTAL_LOCATION)
            .createRenderSetup()
    );
    public static final RenderType LINES = RenderType.create(
        "lines",
        RenderSetup.builder(RenderPipelines.LINES)
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .setOutputTarget(OutputTarget.ITEM_ENTITY_TARGET)
            .createRenderSetup()
    );
    public static final RenderType SECONDARY_BLOCK_OUTLINE = RenderType.create(
        "secondary_block_outline",
        RenderSetup.builder(RenderPipelines.SECONDARY_BLOCK_OUTLINE)
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .setOutputTarget(OutputTarget.ITEM_ENTITY_TARGET)
            .createRenderSetup()
    );
    private static final RenderType DEBUG_FILLED_BOX = RenderType.create(
        "debug_filled_box",
        RenderSetup.builder(RenderPipelines.DEBUG_FILLED_BOX).sortOnUpload().setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING).createRenderSetup()
    );
    private static final RenderType DEBUG_POINT = RenderType.create("debug_point", RenderSetup.builder(RenderPipelines.DEBUG_POINTS).createRenderSetup());
    private static final RenderType DEBUG_QUADS = RenderType.create(
        "debug_quads", RenderSetup.builder(RenderPipelines.DEBUG_QUADS).sortOnUpload().createRenderSetup()
    );
    private static final RenderType DEBUG_TRIANGLE_FAN = RenderType.create(
        "debug_triangle_fan", RenderSetup.builder(RenderPipelines.DEBUG_TRIANGLE_FAN).sortOnUpload().createRenderSetup()
    );
    private static final Function<ResourceLocation, RenderType> WEATHER_DEPTH_WRITE = createWeather(RenderPipelines.WEATHER_DEPTH_WRITE);
    private static final Function<ResourceLocation, RenderType> WEATHER_NO_DEPTH_WRITE = createWeather(RenderPipelines.WEATHER_NO_DEPTH_WRITE);
    private static final Function<ResourceLocation, RenderType> BLOCK_SCREEN_EFFECT = Util.memoize(
        resourceLocation -> RenderType.create(
            "block_screen_effect", RenderSetup.builder(RenderPipelines.BLOCK_SCREEN_EFFECT).withTexture("Sampler0", resourceLocation).createRenderSetup()
        )
    );
    private static final Function<ResourceLocation, RenderType> FIRE_SCREEN_EFFECT = Util.memoize(
        resourceLocation -> RenderType.create(
            "fire_screen_effect", RenderSetup.builder(RenderPipelines.FIRE_SCREEN_EFFECT).withTexture("Sampler0", resourceLocation).createRenderSetup()
        )
    );

    public static RenderType solid() {
        return SOLID;
    }

    public static RenderType cutout() {
        return CUTOUT;
    }

    public static RenderType translucentMovingBlock() {
        return TRANSLUCENT_MOVING_BLOCK;
    }

    public static RenderType armorCutoutNoCull(ResourceLocation resourceLocation) {
        return ARMOR_CUTOUT_NO_CULL.apply(resourceLocation);
    }

    public static RenderType createArmorDecalCutoutNoCull(ResourceLocation resourceLocation) {
        RenderSetup renderSetup = RenderSetup.builder(RenderPipelines.ARMOR_DECAL_CUTOUT_NO_CULL)
            .withTexture("Sampler0", resourceLocation)
            .useLightmap()
            .useOverlay()
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .affectsCrumbling()
            .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
            .createRenderSetup();
        return RenderType.create("armor_decal_cutout_no_cull", renderSetup);
    }

    public static RenderType armorTranslucent(ResourceLocation resourceLocation) {
        return ARMOR_TRANSLUCENT.apply(resourceLocation);
    }

    public static RenderType entitySolid(ResourceLocation resourceLocation) {
        return ENTITY_SOLID.apply(resourceLocation);
    }

    public static RenderType entitySolidZOffsetForward(ResourceLocation resourceLocation) {
        return ENTITY_SOLID_Z_OFFSET_FORWARD.apply(resourceLocation);
    }

    public static RenderType entityCutout(ResourceLocation resourceLocation) {
        return ENTITY_CUTOUT.apply(resourceLocation);
    }

    public static RenderType entityCutoutNoCull(ResourceLocation resourceLocation, boolean bl) {
        return ENTITY_CUTOUT_NO_CULL.apply(resourceLocation, bl);
    }

    public static RenderType entityCutoutNoCull(ResourceLocation resourceLocation) {
        return entityCutoutNoCull(resourceLocation, true);
    }

    public static RenderType entityCutoutNoCullZOffset(ResourceLocation resourceLocation, boolean bl) {
        return ENTITY_CUTOUT_NO_CULL_Z_OFFSET.apply(resourceLocation, bl);
    }

    public static RenderType entityCutoutNoCullZOffset(ResourceLocation resourceLocation) {
        return entityCutoutNoCullZOffset(resourceLocation, true);
    }

    public static RenderType itemEntityTranslucentCull(ResourceLocation resourceLocation) {
        return ITEM_ENTITY_TRANSLUCENT_CULL.apply(resourceLocation);
    }

    public static RenderType entityTranslucent(ResourceLocation resourceLocation, boolean bl) {
        return ENTITY_TRANSLUCENT.apply(resourceLocation, bl);
    }

    public static RenderType entityTranslucent(ResourceLocation resourceLocation) {
        return entityTranslucent(resourceLocation, true);
    }

    public static RenderType entityTranslucentEmissive(ResourceLocation resourceLocation, boolean bl) {
        return ENTITY_TRANSLUCENT_EMISSIVE.apply(resourceLocation, bl);
    }

    public static RenderType entityTranslucentEmissive(ResourceLocation resourceLocation) {
        return entityTranslucentEmissive(resourceLocation, true);
    }

    public static RenderType entitySmoothCutout(ResourceLocation resourceLocation) {
        return ENTITY_SMOOTH_CUTOUT.apply(resourceLocation);
    }

    public static RenderType beaconBeam(ResourceLocation resourceLocation, boolean bl) {
        return BEACON_BEAM.apply(resourceLocation, bl);
    }

    public static RenderType entityDecal(ResourceLocation resourceLocation) {
        return ENTITY_DECAL.apply(resourceLocation);
    }

    public static RenderType entityNoOutline(ResourceLocation resourceLocation) {
        return ENTITY_NO_OUTLINE.apply(resourceLocation);
    }

    public static RenderType entityShadow(ResourceLocation resourceLocation) {
        return ENTITY_SHADOW.apply(resourceLocation);
    }

    public static RenderType dragonExplosionAlpha(ResourceLocation resourceLocation) {
        return DRAGON_EXPLOSION_ALPHA.apply(resourceLocation);
    }

    public static RenderType eyes(ResourceLocation resourceLocation) {
        return EYES.apply(resourceLocation);
    }

    public static RenderType breezeEyes(ResourceLocation resourceLocation) {
        return ENTITY_TRANSLUCENT_EMISSIVE.apply(resourceLocation, false);
    }

    public static RenderType breezeWind(ResourceLocation resourceLocation, float f, float g) {
        return RenderType.create(
            "breeze_wind",
            RenderSetup.builder(RenderPipelines.BREEZE_WIND)
                .withTexture("Sampler0", resourceLocation)
                .setTextureTransform(new TextureTransform.OffsetTextureTransform(f, g))
                .useLightmap()
                .sortOnUpload()
                .createRenderSetup()
        );
    }

    public static RenderType energySwirl(ResourceLocation resourceLocation, float f, float g) {
        return RenderType.create(
            "energy_swirl",
            RenderSetup.builder(RenderPipelines.ENERGY_SWIRL)
                .withTexture("Sampler0", resourceLocation)
                .setTextureTransform(new TextureTransform.OffsetTextureTransform(f, g))
                .useLightmap()
                .useOverlay()
                .sortOnUpload()
                .createRenderSetup()
        );
    }

    public static RenderType leash() {
        return LEASH;
    }

    public static RenderType waterMask() {
        return WATER_MASK;
    }

    public static RenderType outline(ResourceLocation resourceLocation) {
        return OUTLINE.apply(resourceLocation, false);
    }

    public static RenderType armorEntityGlint() {
        return ARMOR_ENTITY_GLINT;
    }

    public static RenderType glintTranslucent() {
        return GLINT_TRANSLUCENT;
    }

    public static RenderType glint() {
        return GLINT;
    }

    public static RenderType entityGlint() {
        return ENTITY_GLINT;
    }

    public static RenderType crumbling(ResourceLocation resourceLocation) {
        return CRUMBLING.apply(resourceLocation);
    }

    public static RenderType text(ResourceLocation resourceLocation) {
        return TEXT.apply(resourceLocation);
    }

    public static RenderType textBackground() {
        return TEXT_BACKGROUND;
    }

    public static RenderType textIntensity(ResourceLocation resourceLocation) {
        return TEXT_INTENSITY.apply(resourceLocation);
    }

    public static RenderType textPolygonOffset(ResourceLocation resourceLocation) {
        return TEXT_POLYGON_OFFSET.apply(resourceLocation);
    }

    public static RenderType textIntensityPolygonOffset(ResourceLocation resourceLocation) {
        return TEXT_INTENSITY_POLYGON_OFFSET.apply(resourceLocation);
    }

    public static RenderType textSeeThrough(ResourceLocation resourceLocation) {
        return TEXT_SEE_THROUGH.apply(resourceLocation);
    }

    public static RenderType textBackgroundSeeThrough() {
        return TEXT_BACKGROUND_SEE_THROUGH;
    }

    public static RenderType textIntensitySeeThrough(ResourceLocation resourceLocation) {
        return TEXT_INTENSITY_SEE_THROUGH.apply(resourceLocation);
    }

    public static RenderType lightning() {
        return LIGHTNING;
    }

    public static RenderType dragonRays() {
        return DRAGON_RAYS;
    }

    public static RenderType dragonRaysDepth() {
        return DRAGON_RAYS_DEPTH;
    }

    public static RenderType tripwire() {
        return TRIPWIRE;
    }

    public static RenderType endPortal() {
        return END_PORTAL;
    }

    public static RenderType endGateway() {
        return END_GATEWAY;
    }

    public static RenderType lines() {
        return LINES;
    }

    public static RenderType secondaryBlockOutline() {
        return SECONDARY_BLOCK_OUTLINE;
    }

    public static RenderType debugFilledBox() {
        return DEBUG_FILLED_BOX;
    }

    public static RenderType debugPoint() {
        return DEBUG_POINT;
    }

    public static RenderType debugQuads() {
        return DEBUG_QUADS;
    }

    public static RenderType debugTriangleFan() {
        return DEBUG_TRIANGLE_FAN;
    }

    private static Function<ResourceLocation, RenderType> createWeather(RenderPipeline renderPipeline) {
        return Util.memoize(
            resourceLocation -> RenderType.create(
                "weather",
                RenderSetup.builder(renderPipeline)
                    .withTexture("Sampler0", resourceLocation)
                    .setOutputTarget(OutputTarget.WEATHER_TARGET)
                    .useLightmap()
                    .createRenderSetup()
            )
        );
    }

    public static RenderType weather(ResourceLocation resourceLocation, boolean bl) {
        return (bl ? WEATHER_DEPTH_WRITE : WEATHER_NO_DEPTH_WRITE).apply(resourceLocation);
    }

    public static RenderType blockScreenEffect(ResourceLocation resourceLocation) {
        return BLOCK_SCREEN_EFFECT.apply(resourceLocation);
    }

    public static RenderType fireScreenEffect(ResourceLocation resourceLocation) {
        return FIRE_SCREEN_EFFECT.apply(resourceLocation);
    }
}

