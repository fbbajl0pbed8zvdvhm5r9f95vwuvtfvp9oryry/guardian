package net.minecraft.client.gl;

import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.DepthTestState;
import net.minecraft.client.render.PolygonMode;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class ShaderPipelines {
    private static final Map<Identifier, ShaderPipeline> PIPELINES = new HashMap<>();
    private static final ShaderPipeline.Stage MATRICES = ShaderPipeline.builder()
        .uniform("ModelViewMat", UniformType.MATRIX4X4)
        .uniform("ProjMat", UniformType.MATRIX4X4)
        .buildStage();
    private static final ShaderPipeline.Stage FOG_NO_COLOR = ShaderPipeline.builder()
        .uniform("FogStart", UniformType.FLOAT)
        .uniform("FogEnd", UniformType.FLOAT)
        .uniform("FogShape", UniformType.INT)
        .buildStage();
    private static final ShaderPipeline.Stage FOG = ShaderPipeline.builder(FOG_NO_COLOR).uniform("FogColor", UniformType.VEC4).buildStage();
    private static final ShaderPipeline.Stage MATRICES_COLOR = ShaderPipeline.builder(MATRICES).uniform("ColorModulator", UniformType.VEC4).buildStage();
    private static final ShaderPipeline.Stage FOG_COLOR = ShaderPipeline.builder(MATRICES_COLOR, FOG).buildStage();
    private static final ShaderPipeline.Stage OFFSET_FOG_COLOR = ShaderPipeline.builder(FOG_COLOR).uniform("ModelOffset", UniformType.VEC3).buildStage();
    private static final ShaderPipeline.Stage FOG_COLOR_UV = ShaderPipeline.builder(MATRICES_COLOR, FOG)
        .uniform("Light0_Direction", UniformType.VEC3)
        .uniform("Light1_Direction", UniformType.VEC3)
        .buildStage();
    private static final ShaderPipeline.Stage TERRAIN = ShaderPipeline.builder(OFFSET_FOG_COLOR)
        .vertexShader("core/terrain")
        .fragmentShader("core/terrain")
        .samples("Sampler0")
        .samples("Sampler2")
        .format(VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS)
        .buildStage();
    private static final ShaderPipeline.Stage ENTITY = ShaderPipeline.builder(FOG_COLOR_UV)
        .vertexShader("core/entity")
        .fragmentShader("core/entity")
        .samples("Sampler0")
        .samples("Sampler2")
        .format(VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS)
        .buildStage();
    private static final ShaderPipeline.Stage RENDERTYPE_BEACON_BEAM = ShaderPipeline.builder(FOG_COLOR)
        .vertexShader("core/rendertype_beacon_beam")
        .fragmentShader("core/rendertype_beacon_beam")
        .samples("Sampler0")
        .format(VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS)
        .buildStage();
    private static final ShaderPipeline.Stage TEXT = ShaderPipeline.builder(MATRICES_COLOR)
        .blender(BlendPrograms.TRANSLUCENT)
        .format(VertexFormats.POSITION_COLOR_TEXTURE_LIGHT, VertexFormat.DrawMode.QUADS)
        .buildStage();
    private static final ShaderPipeline.Stage RENDERTYPE_END_PORTAL = ShaderPipeline.builder(MATRICES, FOG)
        .vertexShader("core/rendertype_end_portal")
        .fragmentShader("core/rendertype_end_portal")
        .samples("Sampler0")
        .samples("Sampler1")
        .uniform("GameTime", UniformType.FLOAT)
        .format(VertexFormats.POSITION, VertexFormat.DrawMode.QUADS)
        .buildStage();
    private static final ShaderPipeline.Stage RENDERTYPE_CLOUDS = ShaderPipeline.builder(OFFSET_FOG_COLOR)
        .vertexShader("core/rendertype_clouds")
        .fragmentShader("core/rendertype_clouds")
        .blender(BlendPrograms.TRANSLUCENT)
        .format(VertexFormats.POSITION_COLOR, VertexFormat.DrawMode.QUADS)
        .buildStage();
    private static final ShaderPipeline.Stage RENDERTYPE_LINES = ShaderPipeline.builder(FOG_COLOR)
        .vertexShader("core/rendertype_lines")
        .fragmentShader("core/rendertype_lines")
        .uniform("LineWidth", UniformType.FLOAT)
        .uniform("ScreenSize", UniformType.VEC2)
        .blender(BlendPrograms.TRANSLUCENT)
        .culling(false)
        .format(VertexFormats.LINES, VertexFormat.DrawMode.LINES)
        .buildStage();
    private static final ShaderPipeline.Stage POSITION_COLOR = ShaderPipeline.builder(MATRICES_COLOR)
        .vertexShader("core/position_color")
        .fragmentShader("core/position_color")
        .blender(BlendPrograms.TRANSLUCENT)
        .format(VertexFormats.POSITION_COLOR, VertexFormat.DrawMode.QUADS)
        .buildStage();
    private static final ShaderPipeline.Stage PARTICLE_TEX = ShaderPipeline.builder(FOG_COLOR)
        .vertexShader("core/particle")
        .fragmentShader("core/particle")
        .samples("Sampler0")
        .samples("Sampler2")
        .format(VertexFormats.POSITION_TEXTURE_COLOR_LIGHT, VertexFormat.DrawMode.QUADS)
        .buildStage();
    private static final ShaderPipeline.Stage WEATHER = ShaderPipeline.builder(PARTICLE_TEX).blender(BlendPrograms.TRANSLUCENT).culling(false).buildStage();
    private static final ShaderPipeline.Stage CORE_GUI = ShaderPipeline.builder(MATRICES_COLOR)
        .vertexShader("core/gui")
        .fragmentShader("core/gui")
        .blender(BlendPrograms.TRANSLUCENT)
        .format(VertexFormats.POSITION_COLOR, VertexFormat.DrawMode.QUADS)
        .buildStage();
    private static final ShaderPipeline.Stage POSITION_TEX_COLOR = ShaderPipeline.builder(MATRICES_COLOR)
        .vertexShader("core/position_tex_color")
        .fragmentShader("core/position_tex_color")
        .samples("Sampler0")
        .blender(BlendPrograms.TRANSLUCENT)
        .format(VertexFormats.POSITION_TEXTURE_COLOR, VertexFormat.DrawMode.QUADS)
        .buildStage();
    private static final ShaderPipeline.Stage RENDERTYPE_OUTLINE = ShaderPipeline.builder(MATRICES_COLOR)
        .vertexShader("core/rendertype_outline")
        .fragmentShader("core/rendertype_outline")
        .samples("Sampler0")
        .depthTestState(DepthTestState.NO_DEPTH_TEST)
        .depth(false)
        .format(VertexFormats.POSITION_TEXTURE_COLOR, VertexFormat.DrawMode.QUADS)
        .buildStage();
    public static final ShaderPipeline.Stage POST_PROCESSOR = ShaderPipeline.builder()
        .depthTestState(DepthTestState.NO_DEPTH_TEST)
        .depth(false)
        .format(VertexFormats.POSITION, VertexFormat.DrawMode.QUADS)
        .uniform("ProjMat", UniformType.MATRIX4X4)
        .uniform("OutSize", UniformType.VEC2)
        .buildStage();
    public static final ShaderPipeline SOLID = register(ShaderPipeline.builder(TERRAIN).id("pipeline/solid").buildPipeline());
    public static final ShaderPipeline WIREFRAME = register(
        ShaderPipeline.builder(TERRAIN).id("pipeline/wireframe").polygonMode(PolygonMode.WIREFRAME).buildPipeline()
    );
    public static final ShaderPipeline CUTOUT_MIPPED = register(
        ShaderPipeline.builder(TERRAIN).id("pipeline/cutout_mipped").defines("ALPHA_CUTOUT", 0.5F).buildPipeline()
    );
    public static final ShaderPipeline CUTOUT = register(ShaderPipeline.builder(TERRAIN).id("pipeline/cutout").defines("ALPHA_CUTOUT", 0.1F).buildPipeline());
    public static final ShaderPipeline TRANSLUCENT = register(
        ShaderPipeline.builder(TERRAIN).id("pipeline/translucent").blender(BlendPrograms.TRANSLUCENT).buildPipeline()
    );
    public static final ShaderPipeline TRIPWIRE = register(
        ShaderPipeline.builder(TERRAIN).id("pipeline/tripwire").defines("ALPHA_CUTOUT", 0.1F).blender(BlendPrograms.TRANSLUCENT).buildPipeline()
    );
    public static final ShaderPipeline RENDERTYPE_TRANSLUCENT_MOVING_BLOCK = register(
        ShaderPipeline.builder(MATRICES_COLOR)
            .id("pipeline/translucent_moving_block")
            .vertexShader("core/rendertype_translucent_moving_block")
            .fragmentShader("core/rendertype_translucent_moving_block")
            .samples("Sampler0")
            .samples("Sampler2")
            .blender(BlendPrograms.TRANSLUCENT)
            .format(VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS)
            .buildPipeline()
    );
    public static final ShaderPipeline ARMOR_CUTOUT_NO_CULL = register(
        ShaderPipeline.builder(ENTITY).id("pipeline/armor_cutout_no_cull").defines("ALPHA_CUTOUT", 0.1F).defines("NO_OVERLAY").culling(false).buildPipeline()
    );
    public static final ShaderPipeline ARMOR_DECAL_CUTOUT_NO_CULL = register(
        ShaderPipeline.builder(ENTITY)
            .id("pipeline/armor_decal_cutout_no_cull")
            .defines("ALPHA_CUTOUT", 0.1F)
            .defines("NO_OVERLAY")
            .culling(false)
            .depthTestState(DepthTestState.EQUAL_DEPTH_TEST)
            .buildPipeline()
    );
    public static final ShaderPipeline ARMOR_TRANSLUCENT = register(
        ShaderPipeline.builder(ENTITY)
            .id("pipeline/armor_translucent")
            .defines("ALPHA_CUTOUT", 0.1F)
            .defines("NO_OVERLAY")
            .blender(BlendPrograms.TRANSLUCENT)
            .culling(false)
            .buildPipeline()
    );
    public static final ShaderPipeline ENTITY_SOLID = register(ShaderPipeline.builder(ENTITY).id("pipeline/entity_solid").samples("Sampler1").buildPipeline());
    public static final ShaderPipeline ENTITY_SOLID_OFFSET_FORWARD = register(
        ShaderPipeline.builder(ENTITY).id("pipeline/entity_solid_offset_forward").samples("Sampler1").buildPipeline()
    );
    public static final ShaderPipeline ENTITY_CUTOUT = register(
        ShaderPipeline.builder(ENTITY).id("pipeline/entity_cutout").defines("ALPHA_CUTOUT", 0.1F).samples("Sampler1").buildPipeline()
    );
    public static final ShaderPipeline ENTITY_CUTOUT_NO_CULL = register(
        ShaderPipeline.builder(ENTITY).id("pipeline/entity_cutout_no_cull").defines("ALPHA_CUTOUT", 0.1F).samples("Sampler1").culling(false).buildPipeline()
    );
    public static final ShaderPipeline ENTITY_CUTOUT_NO_CULL_Z_OFFSET = register(
        ShaderPipeline.builder(ENTITY)
            .id("pipeline/entity_cutout_no_cull_z_offset")
            .defines("ALPHA_CUTOUT", 0.1F)
            .samples("Sampler1")
            .culling(false)
            .buildPipeline()
    );
    public static final ShaderPipeline ENTITY_TRANSLUCENT = register(
        ShaderPipeline.builder(ENTITY)
            .id("pipeline/entity_translucent")
            .defines("ALPHA_CUTOUT", 0.1F)
            .samples("Sampler1")
            .blender(BlendPrograms.TRANSLUCENT)
            .culling(false)
            .buildPipeline()
    );
    public static final ShaderPipeline ENTITY_TRANSLUCENT_EMISSIVE = register(
        ShaderPipeline.builder(ENTITY)
            .id("pipeline/entity_translucent_emissive")
            .defines("ALPHA_CUTOUT", 0.1F)
            .defines("EMISSIVE")
            .samples("Sampler1")
            .blender(BlendPrograms.TRANSLUCENT)
            .culling(false)
            .depth(false)
            .buildPipeline()
    );
    public static final ShaderPipeline ENTITY_SMOOTH_CUTOUT = register(
        ShaderPipeline.builder(ENTITY).id("pipeline/entity_smooth_cutout").defines("ALPHA_CUTOUT", 0.1F).samples("Sampler1").culling(false).buildPipeline()
    );
    public static final ShaderPipeline ENTITY_NO_OUTLINE = register(
        ShaderPipeline.builder(ENTITY)
            .id("pipeline/entity_no_outline")
            .defines("NO_OVERLAY")
            .blender(BlendPrograms.TRANSLUCENT)
            .culling(false)
            .depth(false)
            .buildPipeline()
    );
    public static final ShaderPipeline BREEZE_WIND = register(
        ShaderPipeline.builder(ENTITY)
            .id("pipeline/breeze_wind")
            .defines("ALPHA_CUTOUT", 0.1F)
            .defines("APPLY_TEXTURE_MATRIX")
            .defines("NO_OVERLAY")
            .defines("NO_CARDINAL_LIGHTING")
            .uniform("TextureMat", UniformType.MATRIX4X4)
            .blender(BlendPrograms.TRANSLUCENT)
            .culling(false)
            .buildPipeline()
    );
    public static final ShaderPipeline ENTITY_ENERGY_SWIRL = register(
        ShaderPipeline.builder(FOG_COLOR)
            .id("pipeline/energy_swirl")
            .vertexShader("core/entity")
            .fragmentShader("core/entity")
            .defines("ALPHA_CUTOUT", 0.1F)
            .defines("EMISSIVE")
            .defines("NO_OVERLAY")
            .defines("NO_CARDINAL_LIGHTING")
            .defines("APPLY_TEXTURE_MATRIX")
            .samples("Sampler0")
            .uniform("TextureMat", UniformType.MATRIX4X4)
            .blender(BlendPrograms.ADD_PROGRAM)
            .culling(false)
            .format(VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS)
            .buildPipeline()
    );
    public static final ShaderPipeline ENTITY_EYES = register(
        ShaderPipeline.builder(FOG_COLOR)
            .id("pipeline/eyes")
            .vertexShader("core/entity")
            .fragmentShader("core/entity")
            .defines("EMISSIVE")
            .defines("NO_OVERLAY")
            .defines("NO_CARDINAL_LIGHTING")
            .samples("Sampler0")
            .blender(BlendPrograms.TRANSLUCENT)
            .depth(false)
            .format(VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS)
            .buildPipeline()
    );
    public static final ShaderPipeline RENDERTYPE_ENTITY_DECAL = register(
        ShaderPipeline.builder(FOG_COLOR_UV)
            .id("pipeline/entity_decal")
            .vertexShader("core/rendertype_entity_decal")
            .fragmentShader("core/rendertype_entity_decal")
            .samples("Sampler0")
            .samples("Sampler1")
            .samples("Sampler2")
            .depthTestState(DepthTestState.EQUAL_DEPTH_TEST)
            .culling(false)
            .format(VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS)
            .buildPipeline()
    );
    public static final ShaderPipeline RENDERTYPE_ENTITY_SHADOW = register(
        ShaderPipeline.builder(FOG_COLOR)
            .id("pipeline/entity_shadow")
            .vertexShader("core/rendertype_entity_shadow")
            .fragmentShader("core/rendertype_entity_shadow")
            .samples("Sampler0")
            .blender(BlendPrograms.TRANSLUCENT)
            .depth(false)
            .format(VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS)
            .buildPipeline()
    );
    public static final ShaderPipeline RENDERTYPE_ITEM_ENTITY_TRANSLUCENT_CULL = register(
        ShaderPipeline.builder(FOG_COLOR_UV)
            .id("pipeline/item_entity_translucent_cull")
            .vertexShader("core/rendertype_item_entity_translucent_cull")
            .fragmentShader("core/rendertype_item_entity_translucent_cull")
            .samples("Sampler0")
            .samples("Sampler2")
            .blender(BlendPrograms.TRANSLUCENT)
            .format(VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS)
            .buildPipeline()
    );
    public static final ShaderPipeline BEACON_BEAM_OPAQUE = register(
        ShaderPipeline.builder(RENDERTYPE_BEACON_BEAM).id("pipeline/beacon_beam_opaque").buildPipeline()
    );
    public static final ShaderPipeline BEACON_BEAM_TRANSLUCENT = register(
        ShaderPipeline.builder(RENDERTYPE_BEACON_BEAM).id("pipeline/beacon_beam_translucent").depth(false).blender(BlendPrograms.TRANSLUCENT).buildPipeline()
    );
    public static final ShaderPipeline RENDERTYPE_ENTITY_ALPHA = register(
        ShaderPipeline.builder(MATRICES)
            .id("pipeline/dragon_explosion_alpha")
            .vertexShader("core/rendertype_entity_alpha")
            .fragmentShader("core/rendertype_entity_alpha")
            .samples("Sampler0")
            .culling(false)
            .format(VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS)
            .buildPipeline()
    );
    public static final ShaderPipeline RENDERTYPE_LEASH = register(
        ShaderPipeline.builder(FOG_COLOR)
            .id("pipeline/leash")
            .vertexShader("core/rendertype_leash")
            .fragmentShader("core/rendertype_leash")
            .samples("Sampler2")
            .culling(false)
            .format(VertexFormats.POSITION_COLOR_LIGHT, VertexFormat.DrawMode.TRIANGLE_STRIP)
            .buildPipeline()
    );
    public static final ShaderPipeline RENDERTYPE_WATER_MASK = register(
        ShaderPipeline.builder(MATRICES_COLOR)
            .id("pipeline/water_mask")
            .vertexShader("core/rendertype_water_mask")
            .fragmentShader("core/rendertype_water_mask")
            .color(false)
            .format(VertexFormats.POSITION, VertexFormat.DrawMode.QUADS)
            .buildPipeline()
    );
    public static final ShaderPipeline GLINT_TEX = register(
        ShaderPipeline.builder(MATRICES_COLOR, FOG_NO_COLOR)
            .id("pipeline/glint")
            .vertexShader("core/glint")
            .fragmentShader("core/glint")
            .samples("Sampler0")
            .uniform("TextureMat", UniformType.MATRIX4X4)
            .uniform("GlintAlpha", UniformType.FLOAT)
            .depth(false)
            .culling(false)
            .depthTestState(DepthTestState.EQUAL_DEPTH_TEST)
            .blender(BlendPrograms.EQUIPMENT_GLINT)
            .format(VertexFormats.POSITION_TEXTURE, VertexFormat.DrawMode.QUADS)
            .buildPipeline()
    );
    public static final ShaderPipeline RENDERTYPE_CRUMBLING = register(
        ShaderPipeline.builder(MATRICES_COLOR)
            .id("pipeline/crumbling")
            .vertexShader("core/rendertype_crumbling")
            .fragmentShader("core/rendertype_crumbling")
            .samples("Sampler0")
            .blender(new BlendPrograms(SourceFactor.DST_COLOR, DestFactor.SRC_COLOR, SourceFactor.ONE, DestFactor.ZERO))
            .depth(false)
            .format(VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS)
            .polygonOffset(-1.0F, -10.0F)
            .buildPipeline()
    );
    public static final ShaderPipeline RENDERTYPE_TEXT = register(
        ShaderPipeline.builder(TEXT, FOG)
            .id("pipeline/text")
            .vertexShader("core/rendertype_text")
            .fragmentShader("core/rendertype_text")
            .samples("Sampler0")
            .samples("Sampler2")
            .buildPipeline()
    );
    public static final ShaderPipeline RENDERTYPE_TEXT_BG = register(
        ShaderPipeline.builder(TEXT, FOG)
            .id("pipeline/text_background")
            .vertexShader("core/rendertype_text_background")
            .fragmentShader("core/rendertype_text_background")
            .samples("Sampler2")
            .format(VertexFormats.POSITION_COLOR_LIGHT, VertexFormat.DrawMode.QUADS)
            .buildPipeline()
    );
    public static final ShaderPipeline RENDERTYPE_TEXT_INTENSITY = register(
        ShaderPipeline.builder(TEXT, FOG)
            .id("pipeline/text_intensity")
            .vertexShader("core/rendertype_text_intensity")
            .fragmentShader("core/rendertype_text_intensity")
            .samples("Sampler0")
            .samples("Sampler2")
            .polygonOffset(-1.0F, -10.0F)
            .buildPipeline()
    );
    public static final ShaderPipeline RENDERTYPE_TEXT_POLYGON_OFFSET = register(
        ShaderPipeline.builder(TEXT, FOG)
            .id("pipeline/text_polygon_offset")
            .vertexShader("core/rendertype_text")
            .fragmentShader("core/rendertype_text")
            .samples("Sampler0")
            .samples("Sampler2")
            .polygonOffset(-1.0F, -10.0F)
            .buildPipeline()
    );
    public static final ShaderPipeline RENDERTYPE_TEXT_SEETHROUGH = register(
        ShaderPipeline.builder(TEXT)
            .id("pipeline/text_see_through")
            .vertexShader("core/rendertype_text_see_through")
            .fragmentShader("core/rendertype_text_see_through")
            .samples("Sampler0")
            .depth(false)
            .depthTestState(DepthTestState.NO_DEPTH_TEST)
            .buildPipeline()
    );
    public static final ShaderPipeline RENDERTYPE_TEXT_BG_SEETHROUGH = register(
        ShaderPipeline.builder(TEXT)
            .id("pipeline/text_background_see_through")
            .vertexShader("core/rendertype_text_background_see_through")
            .fragmentShader("core/rendertype_text_background_see_through")
            .depth(false)
            .depthTestState(DepthTestState.NO_DEPTH_TEST)
            .format(VertexFormats.POSITION_COLOR_LIGHT, VertexFormat.DrawMode.QUADS)
            .buildPipeline()
    );
    public static final ShaderPipeline RENDERTYPE_TEXT_INTENSITY_SEETHROUGH = register(
        ShaderPipeline.builder(TEXT)
            .id("pipeline/text_intensity_see_through")
            .vertexShader("core/rendertype_text_intensity_see_through")
            .fragmentShader("core/rendertype_text_intensity_see_through")
            .samples("Sampler0")
            .depth(false)
            .depthTestState(DepthTestState.NO_DEPTH_TEST)
            .buildPipeline()
    );
    public static final ShaderPipeline RENDERTYPE_LIGHTNING = register(
        ShaderPipeline.builder(FOG_COLOR)
            .id("pipeline/lightning")
            .vertexShader("core/rendertype_lightning")
            .fragmentShader("core/rendertype_lightning")
            .blender(BlendPrograms.SKY_LIGHTNING)
            .format(VertexFormats.POSITION_COLOR, VertexFormat.DrawMode.QUADS)
            .buildPipeline()
    );
    public static final ShaderPipeline RENDERTYPE_LIGHTNING_DRAGON_RAYS = register(
        ShaderPipeline.builder(FOG_COLOR)
            .id("pipeline/dragon_rays")
            .vertexShader("core/rendertype_lightning")
            .fragmentShader("core/rendertype_lightning")
            .depth(false)
            .blender(BlendPrograms.SKY_LIGHTNING)
            .format(VertexFormats.POSITION_COLOR, VertexFormat.DrawMode.TRIANGLES)
            .buildPipeline()
    );
    public static final ShaderPipeline POSITION_DRAGON_RAYS_DEPTH = register(
        ShaderPipeline.builder(FOG_COLOR)
            .id("pipeline/dragon_rays_depth")
            .vertexShader("core/position")
            .fragmentShader("core/position")
            .color(false)
            .format(VertexFormats.POSITION, VertexFormat.DrawMode.TRIANGLES)
            .buildPipeline()
    );
    public static final ShaderPipeline END_PORTAL = register(
        ShaderPipeline.builder(RENDERTYPE_END_PORTAL).id("pipeline/end_portal").defines("PORTAL_LAYERS", 15).buildPipeline()
    );
    public static final ShaderPipeline END_GATEWAY = register(
        ShaderPipeline.builder(RENDERTYPE_END_PORTAL).id("pipeline/end_gateway").defines("PORTAL_LAYERS", 16).buildPipeline()
    );
    public static final ShaderPipeline FLAT_CLOUDS = register(
        ShaderPipeline.builder(RENDERTYPE_CLOUDS).id("pipeline/flat_clouds").culling(false).buildPipeline()
    );
    public static final ShaderPipeline CLOUDS = register(ShaderPipeline.builder(RENDERTYPE_CLOUDS).id("pipeline/clouds").buildPipeline());
    public static final ShaderPipeline CLOUDS_DEPTH_ONLY = register(
        ShaderPipeline.builder(RENDERTYPE_CLOUDS).id("pipeline/clouds_depth_only").color(false).buildPipeline()
    );
    public static final ShaderPipeline LINES = register(ShaderPipeline.builder(RENDERTYPE_LINES).id("pipeline/lines").buildPipeline());
    public static final ShaderPipeline SECOND_BLOCK_OUTLINE = register(
        ShaderPipeline.builder(RENDERTYPE_LINES).id("pipeline/secondary_block_outline").depth(false).buildPipeline()
    );
    public static final ShaderPipeline LINE_STRIP = register(
        ShaderPipeline.builder(RENDERTYPE_LINES).id("pipeline/line_strip").format(VertexFormats.LINES, VertexFormat.DrawMode.LINE_STRIP).buildPipeline()
    );
    public static final ShaderPipeline DEBUG_LINE_STRIP = register(
        ShaderPipeline.builder(MATRICES_COLOR)
            .id("pipeline/debug_line_strip")
            .vertexShader("core/position_color")
            .fragmentShader("core/position_color")
            .culling(false)
            .format(VertexFormats.POSITION_COLOR, VertexFormat.DrawMode.DEBUG_LINE_STRIP)
            .buildPipeline()
    );
    public static final ShaderPipeline DEBUG_FILLED_BOX = register(
        ShaderPipeline.builder(POSITION_COLOR)
            .id("pipeline/debug_filled_box")
            .format(VertexFormats.POSITION_COLOR, VertexFormat.DrawMode.TRIANGLE_STRIP)
            .buildPipeline()
    );
    public static final ShaderPipeline DEBUG_QUADS = register(ShaderPipeline.builder(POSITION_COLOR).id("pipeline/debug_quads").culling(false).buildPipeline());
    public static final ShaderPipeline DEBUG_TRIANGLE_FAN = register(
        ShaderPipeline.builder(POSITION_COLOR)
            .id("pipeline/debug_triangle_fan")
            .culling(false)
            .format(VertexFormats.POSITION_COLOR, VertexFormat.DrawMode.TRIANGLE_FAN)
            .buildPipeline()
    );
    public static final ShaderPipeline DEBUG_STRUCTURE_QUADS = register(
        ShaderPipeline.builder(POSITION_COLOR).id("pipeline/debug_structure_quads").culling(false).depth(false).buildPipeline()
    );
    public static final ShaderPipeline DEBUG_SECTION_QUADS = register(ShaderPipeline.builder(POSITION_COLOR).id("pipeline/debug_section_quads").buildPipeline());
    public static final ShaderPipeline RENDERTYPE_WORLD_BORDER = register(
        ShaderPipeline.builder(MATRICES_COLOR)
            .id("pipeline/world_border")
            .vertexShader("core/rendertype_world_border")
            .fragmentShader("core/rendertype_world_border")
            .samples("Sampler0")
            .uniform("TextureMat", UniformType.MATRIX4X4)
            .uniform("ModelOffset", UniformType.VEC3)
            .blender(BlendPrograms.POSITION_OVERLAY)
            .culling(false)
            .format(VertexFormats.POSITION_TEXTURE, VertexFormat.DrawMode.QUADS)
            .polygonOffset(-3.0F, -3.0F)
            .buildPipeline()
    );
    public static final ShaderPipeline OPAQUE_PARTICLE = register(ShaderPipeline.builder(PARTICLE_TEX).id("pipeline/opaque_particle").buildPipeline());
    public static final ShaderPipeline TRANSLUCENT_PARTICLE = register(
        ShaderPipeline.builder(PARTICLE_TEX).id("pipeline/translucent_particle").blender(BlendPrograms.TRANSLUCENT).buildPipeline()
    );
    public static final ShaderPipeline WEATHER_DEPTH = register(ShaderPipeline.builder(WEATHER).id("pipeline/weather_depth_write").buildPipeline());
    public static final ShaderPipeline WEATHER_NO_DEPTH = register(
        ShaderPipeline.builder(WEATHER).id("pipeline/weather_no_depth_write").depth(false).buildPipeline()
    );
    public static final ShaderPipeline POSITION_SKY = register(
        ShaderPipeline.builder(FOG_COLOR)
            .id("pipeline/sky")
            .vertexShader("core/position")
            .fragmentShader("core/position")
            .depth(false)
            .format(VertexFormats.POSITION, VertexFormat.DrawMode.TRIANGLE_FAN)
            .buildPipeline()
    );
    public static final ShaderPipeline POSITION_TEXT_COLOR_END_SKY = register(
        ShaderPipeline.builder(MATRICES_COLOR)
            .id("pipeline/end_sky")
            .vertexShader("core/position_tex_color")
            .fragmentShader("core/position_tex_color")
            .samples("Sampler0")
            .blender(BlendPrograms.TRANSLUCENT)
            .depth(false)
            .format(VertexFormats.POSITION_TEXTURE_COLOR, VertexFormat.DrawMode.QUADS)
            .buildPipeline()
    );
    public static final ShaderPipeline POSITION_COLOR_SUNRISE_SUNSET = register(
        ShaderPipeline.builder(MATRICES_COLOR)
            .id("pipeline/sunrise_sunset")
            .vertexShader("core/position_color")
            .fragmentShader("core/position_color")
            .blender(BlendPrograms.TRANSLUCENT)
            .depth(false)
            .format(VertexFormats.POSITION_COLOR, VertexFormat.DrawMode.TRIANGLE_FAN)
            .buildPipeline()
    );
    public static final ShaderPipeline POSITION_STARS = register(
        ShaderPipeline.builder(FOG_COLOR)
            .id("pipeline/stars")
            .vertexShader("core/position")
            .fragmentShader("core/position")
            .blender(BlendPrograms.POSITION_OVERLAY)
            .depth(false)
            .format(VertexFormats.POSITION, VertexFormat.DrawMode.QUADS)
            .buildPipeline()
    );
    public static final ShaderPipeline POSITION_TEX_COLOR_CELESTIAL = register(
        ShaderPipeline.builder(MATRICES_COLOR)
            .id("pipeline/celestial")
            .vertexShader("core/position_tex_color")
            .fragmentShader("core/position_tex_color")
            .samples("Sampler0")
            .blender(BlendPrograms.POSITION_OVERLAY)
            .depth(false)
            .format(VertexFormats.POSITION_TEXTURE_COLOR, VertexFormat.DrawMode.QUADS)
            .buildPipeline()
    );
    public static final ShaderPipeline GUI = register(ShaderPipeline.builder(CORE_GUI).id("pipeline/gui").buildPipeline());
    public static final ShaderPipeline GUI_OVERLAY = register(
        ShaderPipeline.builder(CORE_GUI).id("pipeline/gui_overlay").depthTestState(DepthTestState.NO_DEPTH_TEST).depth(false).buildPipeline()
    );
    public static final ShaderPipeline GUI_TEXT_HIGHLIGHT = register(
        ShaderPipeline.builder(CORE_GUI)
            .id("pipeline/gui_text_highlight")
            .depthTestState(DepthTestState.NO_DEPTH_TEST)
            .colorLogic(ColorLogic.OR_REVERSE)
            .buildPipeline()
    );
    public static final ShaderPipeline GUI_GHOST_RECIPE_OVERLAY = register(
        ShaderPipeline.builder(CORE_GUI).id("pipeline/gui_ghost_recipe_overlay").depthTestState(DepthTestState.GREATER_DEPTH_TEST).depth(false).buildPipeline()
    );
    public static final ShaderPipeline GUI_TEXTURED = register(ShaderPipeline.builder(POSITION_TEX_COLOR).id("pipeline/gui_textured").buildPipeline());
    public static final ShaderPipeline GUI_TEXTURED_OVERLAY = register(
        ShaderPipeline.builder(POSITION_TEX_COLOR)
            .id("pipeline/gui_textured_overlay")
            .depthTestState(DepthTestState.NO_DEPTH_TEST)
            .depth(false)
            .buildPipeline()
    );
    public static final ShaderPipeline BLOCK_SCREEN_EFFECT = register(
        ShaderPipeline.builder(POSITION_TEX_COLOR).id("pipeline/block_screen_effect").depthTestState(DepthTestState.NO_DEPTH_TEST).depth(false).buildPipeline()
    );
    public static final ShaderPipeline FIRE_SCREEN_EFFECT = register(
        ShaderPipeline.builder(POSITION_TEX_COLOR).id("pipeline/fire_screen_effect").depthTestState(DepthTestState.NO_DEPTH_TEST).depth(false).buildPipeline()
    );
    public static final ShaderPipeline GUI_OPAQUE_TEX_BG = register(
        ShaderPipeline.builder(POSITION_TEX_COLOR).id("pipeline/gui_opaque_textured_background").noBlender().buildPipeline()
    );
    public static final ShaderPipeline GUI_NAUSEA_OVERLAY = register(
        ShaderPipeline.builder(POSITION_TEX_COLOR)
            .id("pipeline/gui_nausea_overlay")
            .blender(BlendPrograms.ADD_PROGRAM)
            .depthTestState(DepthTestState.NO_DEPTH_TEST)
            .depth(false)
            .buildPipeline()
    );
    public static final ShaderPipeline VIGNETTE = register(
        ShaderPipeline.builder(POSITION_TEX_COLOR)
            .id("pipeline/vignette")
            .blender(new BlendPrograms(SourceFactor.ZERO, DestFactor.ONE_MINUS_SRC_COLOR))
            .depthTestState(DepthTestState.NO_DEPTH_TEST)
            .depth(false)
            .buildPipeline()
    );
    public static final ShaderPipeline CROSSHAIR = register(
        ShaderPipeline.builder(POSITION_TEX_COLOR)
            .id("pipeline/crosshair")
            .blender(new BlendPrograms(SourceFactor.ONE_MINUS_DST_COLOR, DestFactor.ONE_MINUS_SRC_COLOR, SourceFactor.ONE, DestFactor.ZERO))
            .buildPipeline()
    );
    public static final ShaderPipeline MOJANG_LOGO = register(
        ShaderPipeline.builder(POSITION_TEX_COLOR)
            .id("pipeline/mojang_logo")
            .blender(new BlendPrograms(SourceFactor.SRC_ALPHA, DestFactor.ONE))
            .depthTestState(DepthTestState.NO_DEPTH_TEST)
            .depth(false)
            .buildPipeline()
    );
    public static final ShaderPipeline ENTITY_OUTLINE_BLIT = register(
        ShaderPipeline.builder()
            .id("pipeline/entity_outline_blit")
            .vertexShader("core/blit_screen")
            .fragmentShader("core/blit_screen")
            .samples("InSampler")
            .blender(BlendPrograms.OUTLINES)
            .depth(false)
            .depthTestState(DepthTestState.NO_DEPTH_TEST)
            .color(true, false)
            .format(VertexFormats.POSITION, VertexFormat.DrawMode.QUADS)
            .buildPipeline()
    );
    public static final ShaderPipeline TRACY_BLIT = register(
        ShaderPipeline.builder()
            .id("pipeline/tracy_blit")
            .vertexShader("core/blit_screen")
            .fragmentShader("core/blit_screen")
            .samples("InSampler")
            .depth(false)
            .depthTestState(DepthTestState.NO_DEPTH_TEST)
            .format(VertexFormats.POSITION, VertexFormat.DrawMode.QUADS)
            .buildPipeline()
    );
    public static final ShaderPipeline POSITION_TEX_PANORAMA = register(
        ShaderPipeline.builder(MATRICES_COLOR)
            .id("pipeline/panorama")
            .vertexShader("core/position_tex")
            .fragmentShader("core/position_tex")
            .samples("Sampler0")
            .depth(false)
            .color(true, false)
            .blender(BlendPrograms.PANORAMIC)
            .format(VertexFormats.POSITION_TEXTURE, VertexFormat.DrawMode.QUADS)
            .buildPipeline()
    );
    public static final ShaderPipeline OUTLINE_CULL = register(ShaderPipeline.builder(RENDERTYPE_OUTLINE).id("pipeline/outline_cull").buildPipeline());
    public static final ShaderPipeline OUTLINE_NO_CULL = register(
        ShaderPipeline.builder(RENDERTYPE_OUTLINE).id("pipeline/outline_no_cull").culling(false).buildPipeline()
    );
    public static final ShaderPipeline BILT_SCREEN_LIGHTMAP = register(
        ShaderPipeline.builder()
            .id("pipeline/lightmap")
            .vertexShader("core/blit_screen")
            .fragmentShader("core/lightmap")
            .uniform("AmbientLightFactor", UniformType.FLOAT)
            .uniform("SkyFactor", UniformType.FLOAT)
            .uniform("BlockFactor", UniformType.FLOAT)
            .uniform("UseBrightLightmap", UniformType.INT)
            .uniform("SkyLightColor", UniformType.VEC3)
            .uniform("NightVisionFactor", UniformType.FLOAT)
            .uniform("DarknessScale", UniformType.FLOAT)
            .uniform("DarkenWorldFactor", UniformType.FLOAT)
            .uniform("BrightnessFactor", UniformType.FLOAT)
            .format(VertexFormats.POSITION, VertexFormat.DrawMode.QUADS)
            .depth(false)
            .depthTestState(DepthTestState.NO_DEPTH_TEST)
            .buildPipeline()
    );

    private static ShaderPipeline register(ShaderPipeline pipeline) {
        PIPELINES.put(pipeline.getId(), pipeline);
        return pipeline;
    }

    public static List<ShaderPipeline> getAll() {
        return PIPELINES.values().stream().toList();
    }
}

