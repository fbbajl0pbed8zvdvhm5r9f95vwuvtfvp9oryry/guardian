package net.minecraft.client.gl;

import com.mojang.blaze3d.platform.GlStateManager;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.DepthTestState;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class ShaderProgramLayers {
    private static final Map<Identifier, ShaderProgramLayer> programs = new HashMap<>();
    private static final ShaderProgramLayer.Stage MATRICES = ShaderProgramLayer.create()
        .uniform("ModelViewMat", GlUniform.UniformType.MATRIX4X4)
        .uniform("ProjMat", GlUniform.UniformType.MATRIX4X4)
        .build();
    private static final ShaderProgramLayer.Stage FOG_NO_COLOR = ShaderProgramLayer.create()
        .uniform("FogStart", GlUniform.UniformType.FLOAT)
        .uniform("FogEnd", GlUniform.UniformType.FLOAT)
        .uniform("FogShape", GlUniform.UniformType.INT)
        .build();
    private static final ShaderProgramLayer.Stage FOG = ShaderProgramLayer.create(FOG_NO_COLOR).uniform("FogColor", GlUniform.UniformType.VEC4).build();
    private static final ShaderProgramLayer.Stage MATRICES_COLOR = ShaderProgramLayer.create(MATRICES)
        .uniform("ColorModulator", GlUniform.UniformType.VEC4)
        .build();
    private static final ShaderProgramLayer.Stage FOG_COLOR = ShaderProgramLayer.create(MATRICES_COLOR, FOG).build();
    private static final ShaderProgramLayer.Stage OFFSET_FOG_COLOR = ShaderProgramLayer.create(FOG_COLOR)
        .uniform("ModelOffset", GlUniform.UniformType.VEC3)
        .build();
    private static final ShaderProgramLayer.Stage FOG_COLOR_UV = ShaderProgramLayer.create(MATRICES_COLOR, FOG)
        .uniform("Light0_Direction", GlUniform.UniformType.VEC3)
        .uniform("Light1_Direction", GlUniform.UniformType.VEC3)
        .build();
    private static final ShaderProgramLayer.Stage TERRAIN = ShaderProgramLayer.create(OFFSET_FOG_COLOR)
        .vertices("core/terrain")
        .pass("core/terrain")
        .samples("Sampler0")
        .samples("Sampler2")
        .format(VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS)
        .build();
    private static final ShaderProgramLayer.Stage ENTITY = ShaderProgramLayer.create(FOG_COLOR_UV)
        .vertices("core/entity")
        .pass("core/entity")
        .samples("Sampler0")
        .samples("Sampler2")
        .format(VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS)
        .build();
    private static final ShaderProgramLayer.Stage RENDERTYPE_BEACON_BEAM = ShaderProgramLayer.create(FOG_COLOR)
        .vertices("core/rendertype_beacon_beam")
        .pass("core/rendertype_beacon_beam")
        .samples("Sampler0")
        .format(VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS)
        .build();
    private static final ShaderProgramLayer.Stage TEXT = ShaderProgramLayer.create(MATRICES_COLOR)
        .blender(BlendPrograms.TRANSLUCENT)
        .format(VertexFormats.POSITION_COLOR_TEXTURE_LIGHT, VertexFormat.DrawMode.QUADS)
        .build();
    private static final ShaderProgramLayer.Stage RENDERTYPE_END_PORTAL = ShaderProgramLayer.create(MATRICES, FOG)
        .vertices("core/rendertype_end_portal")
        .pass("core/rendertype_end_portal")
        .samples("Sampler0")
        .samples("Sampler1")
        .uniform("GameTime", GlUniform.UniformType.FLOAT)
        .format(VertexFormats.POSITION, VertexFormat.DrawMode.QUADS)
        .build();
    private static final ShaderProgramLayer.Stage RENDERTYPE_CLOUDS = ShaderProgramLayer.create(OFFSET_FOG_COLOR)
        .vertices("core/rendertype_clouds")
        .pass("core/rendertype_clouds")
        .blender(BlendPrograms.TRANSLUCENT)
        .format(VertexFormats.POSITION_COLOR, VertexFormat.DrawMode.QUADS)
        .build();
    private static final ShaderProgramLayer.Stage RENDERTYPE_LINES = ShaderProgramLayer.create(FOG_COLOR)
        .vertices("core/rendertype_lines")
        .pass("core/rendertype_lines")
        .uniform("LineWidth", GlUniform.UniformType.FLOAT)
        .uniform("ScreenSize", GlUniform.UniformType.VEC2)
        .blender(BlendPrograms.TRANSLUCENT)
        .culling(false)
        .format(VertexFormats.LINES, VertexFormat.DrawMode.LINES)
        .build();
    private static final ShaderProgramLayer.Stage POSITION_COLOR = ShaderProgramLayer.create(MATRICES_COLOR)
        .vertices("core/position_color")
        .pass("core/position_color")
        .blender(BlendPrograms.TRANSLUCENT)
        .format(VertexFormats.POSITION_COLOR, VertexFormat.DrawMode.QUADS)
        .build();
    private static final ShaderProgramLayer.Stage PARTICLE_TEX = ShaderProgramLayer.create(FOG_COLOR)
        .vertices("core/particle")
        .pass("core/particle")
        .samples("Sampler0")
        .samples("Sampler2")
        .format(VertexFormats.POSITION_TEXTURE_COLOR_LIGHT, VertexFormat.DrawMode.QUADS)
        .build();
    private static final ShaderProgramLayer.Stage WEATHER = ShaderProgramLayer.create(PARTICLE_TEX).blender(BlendPrograms.TRANSLUCENT).culling(false).build();
    private static final ShaderProgramLayer.Stage CORE_GUI = ShaderProgramLayer.create(MATRICES_COLOR)
        .vertices("core/gui")
        .pass("core/gui")
        .blender(BlendPrograms.TRANSLUCENT)
        .format(VertexFormats.POSITION_COLOR, VertexFormat.DrawMode.QUADS)
        .build();
    private static final ShaderProgramLayer.Stage POSITION_TEX_COLOR = ShaderProgramLayer.create(MATRICES_COLOR)
        .vertices("core/position_tex_color")
        .pass("core/position_tex_color")
        .samples("Sampler0")
        .blender(BlendPrograms.TRANSLUCENT)
        .format(VertexFormats.POSITION_TEXTURE_COLOR, VertexFormat.DrawMode.QUADS)
        .build();
    private static final ShaderProgramLayer.Stage RENDERTYPE_OUTLINE = ShaderProgramLayer.create(MATRICES_COLOR)
        .vertices("core/rendertype_outline")
        .pass("core/rendertype_outline")
        .samples("Sampler0")
        .depthTest(DepthTestState.NO_DEPTH_TEST)
        .format(VertexFormats.POSITION_TEXTURE_COLOR, VertexFormat.DrawMode.QUADS)
        .build();
    public static final ShaderProgramLayer.Stage POST_PROCESSOR = ShaderProgramLayer.create()
        .depthTest(DepthTestState.NO_DEPTH_TEST)
        .format(VertexFormats.POSITION, VertexFormat.DrawMode.QUADS)
        .uniform("ProjMat", GlUniform.UniformType.MATRIX4X4)
        .uniform("OutSize", GlUniform.UniformType.VEC2)
        .build();
    public static final ShaderProgramLayer SOLID = addProgram(ShaderProgramLayer.create(TERRAIN).id("pipeline/solid").create());
    public static final ShaderProgramLayer CUTOUT_MIPPED = addProgram(
        ShaderProgramLayer.create(TERRAIN).id("pipeline/cutout_mipped").defs("ALPHA_CUTOUT", 0.5F).create()
    );
    public static final ShaderProgramLayer CUTOUT = addProgram(ShaderProgramLayer.create(TERRAIN).id("pipeline/cutout").defs("ALPHA_CUTOUT", 0.1F).create());
    public static final ShaderProgramLayer TRANSLUCENT = addProgram(
        ShaderProgramLayer.create(TERRAIN).id("pipeline/translucent").blender(BlendPrograms.TRANSLUCENT).create()
    );
    public static final ShaderProgramLayer TRIPWIRE = addProgram(
        ShaderProgramLayer.create(TERRAIN).id("pipeline/tripwire").defs("ALPHA_CUTOUT", 0.1F).blender(BlendPrograms.TRANSLUCENT).create()
    );
    public static final ShaderProgramLayer RENDERTYPE_TRANSLUCENT_MOVING_BLOCK = addProgram(
        ShaderProgramLayer.create(MATRICES_COLOR)
            .id("pipeline/translucent_moving_block")
            .vertices("core/rendertype_translucent_moving_block")
            .pass("core/rendertype_translucent_moving_block")
            .samples("Sampler0")
            .samples("Sampler2")
            .blender(BlendPrograms.TRANSLUCENT)
            .format(VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS)
            .create()
    );
    public static final ShaderProgramLayer ARMOR_CUTOUT_NO_CULL = addProgram(
        ShaderProgramLayer.create(ENTITY).id("pipeline/armor_cutout_no_cull").defs("ALPHA_CUTOUT", 0.1F).defs("NO_OVERLAY").culling(false).create()
    );
    public static final ShaderProgramLayer ARMOR_DECAL_CUTOUT_NO_CULL = addProgram(
        ShaderProgramLayer.create(ENTITY)
            .id("pipeline/armor_decal_cutout_no_cull")
            .defs("ALPHA_CUTOUT", 0.1F)
            .defs("NO_OVERLAY")
            .culling(false)
            .depthTest(DepthTestState.EQUAL_DEPTH_TEST)
            .create()
    );
    public static final ShaderProgramLayer ARMOR_TRANSLUCENT = addProgram(
        ShaderProgramLayer.create(ENTITY)
            .id("pipeline/armor_translucent")
            .defs("ALPHA_CUTOUT", 0.1F)
            .defs("NO_OVERLAY")
            .blender(BlendPrograms.TRANSLUCENT)
            .culling(false)
            .create()
    );
    public static final ShaderProgramLayer ENTITY_SOLID = addProgram(ShaderProgramLayer.create(ENTITY).id("pipeline/entity_solid").samples("Sampler1").create());
    public static final ShaderProgramLayer ENTITY_SOLID_OFFSET_FORWARD = addProgram(
        ShaderProgramLayer.create(ENTITY).id("pipeline/entity_solid_offset_forward").samples("Sampler1").create()
    );
    public static final ShaderProgramLayer ENTITY_CUTOUT = addProgram(
        ShaderProgramLayer.create(ENTITY).id("pipeline/entity_cutout").defs("ALPHA_CUTOUT", 0.1F).samples("Sampler1").create()
    );
    public static final ShaderProgramLayer ENTITY_CUTOUT_NO_CULL = addProgram(
        ShaderProgramLayer.create(ENTITY).id("pipeline/entity_cutout_no_cull").defs("ALPHA_CUTOUT", 0.1F).samples("Sampler1").culling(false).create()
    );
    public static final ShaderProgramLayer ENTITY_CUTOUT_NO_CULL_Z_OFFSET = addProgram(
        ShaderProgramLayer.create(ENTITY).id("pipeline/entity_cutout_no_cull_z_offset").defs("ALPHA_CUTOUT", 0.1F).samples("Sampler1").culling(false).create()
    );
    public static final ShaderProgramLayer ENTITY_TRANSLUCENT = addProgram(
        ShaderProgramLayer.create(ENTITY)
            .id("pipeline/entity_translucent")
            .defs("ALPHA_CUTOUT", 0.1F)
            .samples("Sampler1")
            .blender(BlendPrograms.TRANSLUCENT)
            .culling(false)
            .create()
    );
    public static final ShaderProgramLayer ENTITY_TRANSLUCENT_EMISSIVE = addProgram(
        ShaderProgramLayer.create(ENTITY)
            .id("pipeline/entity_translucent_emissive")
            .defs("ALPHA_CUTOUT", 0.1F)
            .defs("EMISSIVE")
            .samples("Sampler1")
            .blender(BlendPrograms.TRANSLUCENT)
            .culling(false)
            .depth(false)
            .create()
    );
    public static final ShaderProgramLayer ENTITY_SMOOTH_CUTOUT = addProgram(
        ShaderProgramLayer.create(ENTITY).id("pipeline/entity_smooth_cutout").defs("ALPHA_CUTOUT", 0.1F).samples("Sampler1").culling(false).create()
    );
    public static final ShaderProgramLayer ENTITY_NO_OUTLINE = addProgram(
        ShaderProgramLayer.create(ENTITY)
            .id("pipeline/entity_no_outline")
            .defs("NO_OVERLAY")
            .blender(BlendPrograms.TRANSLUCENT)
            .culling(false)
            .depth(false)
            .create()
    );
    public static final ShaderProgramLayer BREEZE_WIND = addProgram(
        ShaderProgramLayer.create(ENTITY)
            .id("pipeline/breeze_wind")
            .defs("ALPHA_CUTOUT", 0.1F)
            .defs("APPLY_TEXTURE_MATRIX")
            .defs("NO_OVERLAY")
            .defs("NO_CARDINAL_LIGHTING")
            .uniform("TextureMat", GlUniform.UniformType.MATRIX4X4)
            .blender(BlendPrograms.TRANSLUCENT)
            .culling(false)
            .create()
    );
    public static final ShaderProgramLayer ENTITY_ENERGY_SWIRL = addProgram(
        ShaderProgramLayer.create(FOG_COLOR)
            .id("pipeline/energy_swirl")
            .vertices("core/entity")
            .pass("core/entity")
            .defs("ALPHA_CUTOUT", 0.1F)
            .defs("EMISSIVE")
            .defs("NO_OVERLAY")
            .defs("NO_CARDINAL_LIGHTING")
            .defs("APPLY_TEXTURE_MATRIX")
            .samples("Sampler0")
            .uniform("TextureMat", GlUniform.UniformType.MATRIX4X4)
            .blender(BlendPrograms.ADD_PROGRAM)
            .culling(false)
            .format(VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS)
            .create()
    );
    public static final ShaderProgramLayer ENTITY_EYES = addProgram(
        ShaderProgramLayer.create(FOG_COLOR)
            .id("pipeline/eyes")
            .vertices("core/entity")
            .pass("core/entity")
            .defs("EMISSIVE")
            .defs("NO_OVERLAY")
            .defs("NO_CARDINAL_LIGHTING")
            .samples("Sampler0")
            .blender(BlendPrograms.TRANSLUCENT)
            .depth(false)
            .format(VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS)
            .create()
    );
    public static final ShaderProgramLayer RENDERTYPE_ENTITY_DECAL = addProgram(
        ShaderProgramLayer.create(FOG_COLOR_UV)
            .id("pipeline/entity_decal")
            .vertices("core/rendertype_entity_decal")
            .pass("core/rendertype_entity_decal")
            .samples("Sampler0")
            .samples("Sampler1")
            .samples("Sampler2")
            .depthTest(DepthTestState.EQUAL_DEPTH_TEST)
            .culling(false)
            .format(VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS)
            .create()
    );
    public static final ShaderProgramLayer RENDERTYPE_ENTITY_SHADOW = addProgram(
        ShaderProgramLayer.create(FOG_COLOR)
            .id("pipeline/entity_shadow")
            .vertices("core/rendertype_entity_shadow")
            .pass("core/rendertype_entity_shadow")
            .samples("Sampler0")
            .blender(BlendPrograms.TRANSLUCENT)
            .depth(false)
            .format(VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS)
            .create()
    );
    public static final ShaderProgramLayer RENDERTYPE_ITEM_ENTITY_TRANSLUCENT_CULL = addProgram(
        ShaderProgramLayer.create(FOG_COLOR_UV)
            .id("pipeline/item_entity_translucent_cull")
            .vertices("core/rendertype_item_entity_translucent_cull")
            .pass("core/rendertype_item_entity_translucent_cull")
            .samples("Sampler0")
            .samples("Sampler2")
            .blender(BlendPrograms.TRANSLUCENT)
            .format(VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS)
            .create()
    );
    public static final ShaderProgramLayer BEACON_BEAM_OPAQUE = addProgram(
        ShaderProgramLayer.create(RENDERTYPE_BEACON_BEAM).id("pipeline/beacon_beam_opaque").create()
    );
    public static final ShaderProgramLayer BEACON_BEAM_TRANSLUCENT = addProgram(
        ShaderProgramLayer.create(RENDERTYPE_BEACON_BEAM).id("pipeline/beacon_beam_translucent").depth(false).blender(BlendPrograms.TRANSLUCENT).create()
    );
    public static final ShaderProgramLayer RENDERTYPE_ENTITY_ALPHA = addProgram(
        ShaderProgramLayer.create(MATRICES)
            .id("pipeline/dragon_explosion_alpha")
            .vertices("core/rendertype_entity_alpha")
            .pass("core/rendertype_entity_alpha")
            .samples("Sampler0")
            .culling(false)
            .format(VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS)
            .create()
    );
    public static final ShaderProgramLayer RENDERTYPE_LEASH = addProgram(
        ShaderProgramLayer.create(FOG_COLOR)
            .id("pipeline/leash")
            .vertices("core/rendertype_leash")
            .pass("core/rendertype_leash")
            .samples("Sampler2")
            .culling(false)
            .format(VertexFormats.POSITION_COLOR_LIGHT, VertexFormat.DrawMode.TRIANGLE_STRIP)
            .create()
    );
    public static final ShaderProgramLayer RENDERTYPE_WATER_MASK = addProgram(
        ShaderProgramLayer.create(MATRICES_COLOR)
            .id("pipeline/water_mask")
            .vertices("core/rendertype_water_mask")
            .pass("core/rendertype_water_mask")
            .color(false)
            .format(VertexFormats.POSITION, VertexFormat.DrawMode.QUADS)
            .create()
    );
    public static final ShaderProgramLayer GLINT_TEX = addProgram(
        ShaderProgramLayer.create(MATRICES_COLOR, FOG_NO_COLOR)
            .id("pipeline/glint")
            .vertices("core/glint")
            .pass("core/glint")
            .samples("Sampler0")
            .uniform("TextureMat", GlUniform.UniformType.MATRIX4X4)
            .uniform("GlintAlpha", GlUniform.UniformType.FLOAT)
            .depth(false)
            .culling(false)
            .depthTest(DepthTestState.EQUAL_DEPTH_TEST)
            .blender(BlendPrograms.EQUIPMENT_GLINT)
            .format(VertexFormats.POSITION_TEXTURE, VertexFormat.DrawMode.QUADS)
            .create()
    );
    public static final ShaderProgramLayer RENDERTYPE_CRUMBLING = addProgram(
        ShaderProgramLayer.create(MATRICES_COLOR)
            .id("pipeline/crumbling")
            .vertices("core/rendertype_crumbling")
            .pass("core/rendertype_crumbling")
            .samples("Sampler0")
            .blender(
                new BlendPrograms(
                    GlStateManager.SrcFactor.DST_COLOR, GlStateManager.DstFactor.SRC_COLOR, GlStateManager.SrcFactor.ONE, GlStateManager.DstFactor.ZERO
                )
            )
            .depth(false)
            .format(VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS)
            .create()
    );
    public static final ShaderProgramLayer RENDERTYPE_TEXT = addProgram(
        ShaderProgramLayer.create(TEXT, FOG)
            .id("pipeline/text")
            .vertices("core/rendertype_text")
            .pass("core/rendertype_text")
            .samples("Sampler0")
            .samples("Sampler2")
            .create()
    );
    public static final ShaderProgramLayer RENDERTYPE_TEXT_BG = addProgram(
        ShaderProgramLayer.create(TEXT, FOG)
            .id("pipeline/text_background")
            .vertices("core/rendertype_text_background")
            .pass("core/rendertype_text_background")
            .samples("Sampler2")
            .format(VertexFormats.POSITION_COLOR_LIGHT, VertexFormat.DrawMode.QUADS)
            .create()
    );
    public static final ShaderProgramLayer RENDERTYPE_TEXT_INTENSITY = addProgram(
        ShaderProgramLayer.create(TEXT, FOG)
            .id("pipeline/text_intensity")
            .vertices("core/rendertype_text_intensity")
            .pass("core/rendertype_text_intensity")
            .samples("Sampler0")
            .samples("Sampler2")
            .create()
    );
    public static final ShaderProgramLayer RENDERTYPE_TEXT_POLYGON_OFFSET = addProgram(
        ShaderProgramLayer.create(TEXT, FOG)
            .id("pipeline/text_polygon_offset")
            .vertices("core/rendertype_text")
            .pass("core/rendertype_text")
            .samples("Sampler0")
            .samples("Sampler2")
            .create()
    );
    public static final ShaderProgramLayer RENDERTYPE_TEXT_SEETHROUGH = addProgram(
        ShaderProgramLayer.create(TEXT)
            .id("pipeline/text_see_through")
            .vertices("core/rendertype_text_see_through")
            .pass("core/rendertype_text_see_through")
            .samples("Sampler0")
            .depth(false)
            .depthTest(DepthTestState.NO_DEPTH_TEST)
            .create()
    );
    public static final ShaderProgramLayer RENDERTYPE_TEXT_BG_SEETHROUGH = addProgram(
        ShaderProgramLayer.create(TEXT)
            .id("pipeline/text_background_see_through")
            .vertices("core/rendertype_text_background_see_through")
            .pass("core/rendertype_text_background_see_through")
            .depth(false)
            .depthTest(DepthTestState.NO_DEPTH_TEST)
            .format(VertexFormats.POSITION_COLOR_LIGHT, VertexFormat.DrawMode.QUADS)
            .create()
    );
    public static final ShaderProgramLayer RENDERTYPE_TEXT_INTENSITY_SEETHROUGH = addProgram(
        ShaderProgramLayer.create(TEXT)
            .id("pipeline/text_intensity_see_through")
            .vertices("core/rendertype_text_intensity_see_through")
            .pass("core/rendertype_text_intensity_see_through")
            .samples("Sampler0")
            .depth(false)
            .depthTest(DepthTestState.NO_DEPTH_TEST)
            .create()
    );
    public static final ShaderProgramLayer RENDERTYPE_LIGHTNING = addProgram(
        ShaderProgramLayer.create(FOG_COLOR)
            .id("pipeline/lightning")
            .vertices("core/rendertype_lightning")
            .pass("core/rendertype_lightning")
            .blender(BlendPrograms.SKY_LIGHTNING)
            .format(VertexFormats.POSITION_COLOR, VertexFormat.DrawMode.QUADS)
            .create()
    );
    public static final ShaderProgramLayer RENDERTYPE_LIGHTNING_DRAGON_RAYS = addProgram(
        ShaderProgramLayer.create(FOG_COLOR)
            .id("pipeline/dragon_rays")
            .vertices("core/rendertype_lightning")
            .pass("core/rendertype_lightning")
            .depth(false)
            .blender(BlendPrograms.SKY_LIGHTNING)
            .format(VertexFormats.POSITION_COLOR, VertexFormat.DrawMode.TRIANGLES)
            .create()
    );
    public static final ShaderProgramLayer POSITION_DRAGON_RAYS_DEPTH = addProgram(
        ShaderProgramLayer.create(FOG_COLOR)
            .id("pipeline/dragon_rays_depth")
            .vertices("core/position")
            .pass("core/position")
            .color(false)
            .format(VertexFormats.POSITION, VertexFormat.DrawMode.TRIANGLES)
            .create()
    );
    public static final ShaderProgramLayer END_PORTAL = addProgram(
        ShaderProgramLayer.create(RENDERTYPE_END_PORTAL).id("pipeline/end_portal").defs("PORTAL_LAYERS", 15).create()
    );
    public static final ShaderProgramLayer END_GATEWAY = addProgram(
        ShaderProgramLayer.create(RENDERTYPE_END_PORTAL).id("pipeline/end_gateway").defs("PORTAL_LAYERS", 16).create()
    );
    public static final ShaderProgramLayer FLAT_CLOUDS = addProgram(
        ShaderProgramLayer.create(RENDERTYPE_CLOUDS).id("pipeline/flat_clouds").culling(false).create()
    );
    public static final ShaderProgramLayer CLOUDS = addProgram(ShaderProgramLayer.create(RENDERTYPE_CLOUDS).id("pipeline/clouds").create());
    public static final ShaderProgramLayer CLOUDS_DEPTH_ONLY = addProgram(
        ShaderProgramLayer.create(RENDERTYPE_CLOUDS).id("pipeline/clouds_depth_only").color(false).create()
    );
    public static final ShaderProgramLayer LINES = addProgram(ShaderProgramLayer.create(RENDERTYPE_LINES).id("pipeline/lines").create());
    public static final ShaderProgramLayer SECOND_BLOCK_OUTLINE = addProgram(
        ShaderProgramLayer.create(RENDERTYPE_LINES).id("pipeline/secondary_block_outline").depth(false).create()
    );
    public static final ShaderProgramLayer LINE_STRIP = addProgram(
        ShaderProgramLayer.create(RENDERTYPE_LINES).id("pipeline/line_strip").format(VertexFormats.LINES, VertexFormat.DrawMode.LINE_STRIP).create()
    );
    public static final ShaderProgramLayer DEBUG_LINE_STRIP = addProgram(
        ShaderProgramLayer.create(MATRICES_COLOR)
            .id("pipeline/debug_line_strip")
            .vertices("core/position_color")
            .pass("core/position_color")
            .culling(false)
            .format(VertexFormats.POSITION_COLOR, VertexFormat.DrawMode.DEBUG_LINE_STRIP)
            .create()
    );
    public static final ShaderProgramLayer DEBUG_FILLED_BOX = addProgram(
        ShaderProgramLayer.create(POSITION_COLOR)
            .id("pipeline/debug_filled_box")
            .format(VertexFormats.POSITION_COLOR, VertexFormat.DrawMode.TRIANGLE_STRIP)
            .create()
    );
    public static final ShaderProgramLayer DEBUG_QUADS = addProgram(
        ShaderProgramLayer.create(POSITION_COLOR).id("pipeline/debug_quads").culling(false).create()
    );
    public static final ShaderProgramLayer DEBUG_TRIANGLE_FAN = addProgram(
        ShaderProgramLayer.create(POSITION_COLOR)
            .id("pipeline/debug_triangle_fan")
            .culling(false)
            .format(VertexFormats.POSITION_COLOR, VertexFormat.DrawMode.TRIANGLE_FAN)
            .create()
    );
    public static final ShaderProgramLayer DEBUG_STRUCTURE_QUADS = addProgram(
        ShaderProgramLayer.create(POSITION_COLOR).id("pipeline/debug_structure_quads").culling(false).depth(false).create()
    );
    public static final ShaderProgramLayer DEBUG_SECTION_QUADS = addProgram(
        ShaderProgramLayer.create(POSITION_COLOR).id("pipeline/debug_section_quads").create()
    );
    public static final ShaderProgramLayer RENDERTYPE_WORLD_BORDER = addProgram(
        ShaderProgramLayer.create(MATRICES_COLOR)
            .id("pipeline/world_border")
            .vertices("core/rendertype_world_border")
            .pass("core/rendertype_world_border")
            .samples("Sampler0")
            .uniform("TextureMat", GlUniform.UniformType.MATRIX4X4)
            .uniform("ModelOffset", GlUniform.UniformType.VEC3)
            .blender(BlendPrograms.POSITION_OVERLAY)
            .culling(false)
            .format(VertexFormats.POSITION_TEXTURE, VertexFormat.DrawMode.QUADS)
            .create()
    );
    public static final ShaderProgramLayer OPAQUE_PARTICLE = addProgram(ShaderProgramLayer.create(PARTICLE_TEX).id("pipeline/opaque_particle").create());
    public static final ShaderProgramLayer TRANSLUCENT_PARTICLE = addProgram(
        ShaderProgramLayer.create(PARTICLE_TEX).id("pipeline/translucent_particle").blender(BlendPrograms.TRANSLUCENT).create()
    );
    public static final ShaderProgramLayer WEATHER_DEPTH = addProgram(ShaderProgramLayer.create(WEATHER).id("pipeline/weather_depth_write").create());
    public static final ShaderProgramLayer WEATHER_NO_DEPTH = addProgram(
        ShaderProgramLayer.create(WEATHER).id("pipeline/weather_no_depth_write").depth(false).create()
    );
    public static final ShaderProgramLayer POSITION_SKY = addProgram(
        ShaderProgramLayer.create(FOG_COLOR)
            .id("pipeline/sky")
            .vertices("core/position")
            .pass("core/position")
            .depth(false)
            .format(VertexFormats.POSITION, VertexFormat.DrawMode.QUADS)
            .create()
    );
    public static final ShaderProgramLayer POSITION_TEXT_COLOR_END_SKY = addProgram(
        ShaderProgramLayer.create(MATRICES_COLOR)
            .id("pipeline/end_sky")
            .vertices("core/position_tex_color")
            .pass("core/position_tex_color")
            .samples("Sampler0")
            .blender(BlendPrograms.TRANSLUCENT)
            .depth(false)
            .format(VertexFormats.POSITION_TEXTURE_COLOR, VertexFormat.DrawMode.QUADS)
            .create()
    );
    public static final ShaderProgramLayer POSITION_COLOR_SUNRISE_SUNSET = addProgram(
        ShaderProgramLayer.create(MATRICES_COLOR)
            .id("pipeline/sunrise_sunset")
            .vertices("core/position_color")
            .pass("core/position_color")
            .blender(BlendPrograms.TRANSLUCENT)
            .depth(false)
            .format(VertexFormats.POSITION_COLOR, VertexFormat.DrawMode.TRIANGLE_FAN)
            .create()
    );
    public static final ShaderProgramLayer POSITION_STARS = addProgram(
        ShaderProgramLayer.create(FOG_COLOR)
            .id("pipeline/stars")
            .vertices("core/position")
            .pass("core/position")
            .blender(BlendPrograms.POSITION_OVERLAY)
            .depth(false)
            .format(VertexFormats.POSITION, VertexFormat.DrawMode.QUADS)
            .create()
    );
    public static final ShaderProgramLayer POSITION_TEX_COLOR_CELESTIAL = addProgram(
        ShaderProgramLayer.create(MATRICES_COLOR)
            .id("pipeline/celestial")
            .vertices("core/position_tex_color")
            .pass("core/position_tex_color")
            .samples("Sampler0")
            .blender(BlendPrograms.POSITION_OVERLAY)
            .depth(false)
            .format(VertexFormats.POSITION_TEXTURE_COLOR, VertexFormat.DrawMode.QUADS)
            .create()
    );
    public static final ShaderProgramLayer GUI = addProgram(ShaderProgramLayer.create(CORE_GUI).id("pipeline/gui").create());
    public static final ShaderProgramLayer GUI_OVERLAY = addProgram(
        ShaderProgramLayer.create(CORE_GUI).id("pipeline/gui_overlay").depthTest(DepthTestState.NO_DEPTH_TEST).depth(false).create()
    );
    public static final ShaderProgramLayer GUI_TEXT_HIGHLIGHT = addProgram(
        ShaderProgramLayer.create(CORE_GUI)
            .id("pipeline/gui_text_highlight")
            .depthTest(DepthTestState.NO_DEPTH_TEST)
            .colorLogic(GlStateManager.LogicOp.OR_REVERSE)
            .create()
    );
    public static final ShaderProgramLayer GUI_GHOST_RECIPE_OVERLAY = addProgram(
        ShaderProgramLayer.create(CORE_GUI).id("pipeline/gui_ghost_recipe_overlay").depthTest(DepthTestState.GREATER_DEPTH_TEST).depth(false).create()
    );
    public static final ShaderProgramLayer GUI_TEXTURED = addProgram(ShaderProgramLayer.create(POSITION_TEX_COLOR).id("pipeline/gui_textured").create());
    public static final ShaderProgramLayer GUI_TEXTURED_OVERLAY = addProgram(
        ShaderProgramLayer.create(POSITION_TEX_COLOR).id("pipeline/gui_textured_overlay").depthTest(DepthTestState.NO_DEPTH_TEST).depth(false).create()
    );
    public static final ShaderProgramLayer BLOCK_SCREEN_EFFECT = addProgram(
        ShaderProgramLayer.create(POSITION_TEX_COLOR).id("pipeline/block_screen_effect").depthTest(DepthTestState.NO_DEPTH_TEST).depth(false).create()
    );
    public static final ShaderProgramLayer FIRE_SCREEN_EFFECT = addProgram(
        ShaderProgramLayer.create(POSITION_TEX_COLOR).id("pipeline/fire_screen_effect").depthTest(DepthTestState.NO_DEPTH_TEST).depth(false).create()
    );
    public static final ShaderProgramLayer GUI_OPAQUE_TEX_BG = addProgram(
        ShaderProgramLayer.create(POSITION_TEX_COLOR).id("pipeline/gui_opaque_textured_background").noBlender().create()
    );
    public static final ShaderProgramLayer GUI_NAUSEA_OVERLAY = addProgram(
        ShaderProgramLayer.create(POSITION_TEX_COLOR)
            .id("pipeline/gui_nausea_overlay")
            .blender(BlendPrograms.ADD_PROGRAM)
            .depthTest(DepthTestState.NO_DEPTH_TEST)
            .depth(false)
            .create()
    );
    public static final ShaderProgramLayer VIGNETTE = addProgram(
        ShaderProgramLayer.create(POSITION_TEX_COLOR)
            .id("pipeline/vignette")
            .blender(new BlendPrograms(GlStateManager.SrcFactor.ZERO, GlStateManager.DstFactor.ONE_MINUS_SRC_COLOR))
            .depthTest(DepthTestState.NO_DEPTH_TEST)
            .depth(false)
            .create()
    );
    public static final ShaderProgramLayer CROSSHAIR = addProgram(
        ShaderProgramLayer.create(POSITION_TEX_COLOR)
            .id("pipeline/crosshair")
            .blender(
                new BlendPrograms(
                    GlStateManager.SrcFactor.ONE_MINUS_DST_COLOR,
                    GlStateManager.DstFactor.ONE_MINUS_SRC_COLOR,
                    GlStateManager.SrcFactor.ONE,
                    GlStateManager.DstFactor.ZERO
                )
            )
            .create()
    );
    public static final ShaderProgramLayer MOJANG_LOGO = addProgram(
        ShaderProgramLayer.create(POSITION_TEX_COLOR)
            .id("pipeline/mojang_logo")
            .blender(new BlendPrograms(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE))
            .depthTest(DepthTestState.NO_DEPTH_TEST)
            .depth(false)
            .create()
    );
    public static final ShaderProgramLayer ENTITY_OUTLINE_BLIT = addProgram(
        ShaderProgramLayer.create()
            .id("pipeline/entity_outline_blit")
            .vertices("core/blit_screen")
            .pass("core/blit_screen")
            .samples("InSampler")
            .blender(BlendPrograms.OUTLINES)
            .depth(false)
            .depthTest(DepthTestState.NO_DEPTH_TEST)
            .color(true, false)
            .format(VertexFormats.POSITION, VertexFormat.DrawMode.QUADS)
            .create()
    );
    public static final ShaderProgramLayer POSITION_TEX_PANORAMA = addProgram(
        ShaderProgramLayer.create(MATRICES_COLOR)
            .id("pipeline/panorama")
            .vertices("core/position_tex")
            .pass("core/position_tex")
            .samples("Sampler0")
            .depth(false)
            .color(true, false)
            .blender(BlendPrograms.PANORAMIC)
            .format(VertexFormats.POSITION_TEXTURE, VertexFormat.DrawMode.QUADS)
            .create()
    );
    public static final ShaderProgramLayer OUTLINE_CULL = addProgram(ShaderProgramLayer.create(RENDERTYPE_OUTLINE).id("pipeline/outline_cull").create());
    public static final ShaderProgramLayer OUTLINE_NO_CULL = addProgram(
        ShaderProgramLayer.create(RENDERTYPE_OUTLINE).id("pipeline/outline_no_cull").culling(false).create()
    );
    public static final ShaderProgramLayer BILT_SCREEN_LIGHTMAP = addProgram(
        ShaderProgramLayer.create()
            .id("pipeline/lightmap")
            .vertices("core/blit_screen")
            .pass("core/lightmap")
            .uniform("AmbientLightFactor", GlUniform.UniformType.FLOAT)
            .uniform("SkyFactor", GlUniform.UniformType.FLOAT)
            .uniform("BlockFactor", GlUniform.UniformType.FLOAT)
            .uniform("UseBrightLightmap", GlUniform.UniformType.INT)
            .uniform("SkyLightColor", GlUniform.UniformType.VEC3)
            .uniform("NightVisionFactor", GlUniform.UniformType.FLOAT)
            .uniform("DarknessScale", GlUniform.UniformType.FLOAT)
            .uniform("DarkenWorldFactor", GlUniform.UniformType.FLOAT)
            .uniform("BrightnessFactor", GlUniform.UniformType.FLOAT)
            .format(VertexFormats.POSITION, VertexFormat.DrawMode.QUADS)
            .create()
    );

    private static ShaderProgramLayer addProgram(ShaderProgramLayer program) {
        programs.put(program.getId(), program);
        return program;
    }

    public static List<ShaderProgramLayer> getPrograms() {
        return programs.values().stream().toList();
    }
}

