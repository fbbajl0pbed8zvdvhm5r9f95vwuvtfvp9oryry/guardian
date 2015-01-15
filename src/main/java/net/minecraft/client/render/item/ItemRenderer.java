package net.minecraft.client.render.item;

import com.mojang.blaze3d.platform.GlStateManager;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2180;
import net.minecraft.class_2184;
import net.minecraft.class_2185;
import net.minecraft.class_2195;
import net.minecraft.class_2198;
import net.minecraft.class_2201;
import net.minecraft.class_2202;
import net.minecraft.class_2204;
import net.minecraft.class_2205;
import net.minecraft.class_2208;
import net.minecraft.class_2210;
import net.minecraft.class_2211;
import net.minecraft.class_2217;
import net.minecraft.class_2218;
import net.minecraft.class_2219;
import net.minecraft.class_2220;
import net.minecraft.class_2222;
import net.minecraft.class_2464;
import net.minecraft.class_4814;
import net.minecraft.class_4816;
import net.minecraft.class_4817;
import net.minecraft.class_4818;
import net.minecraft.class_4819;
import net.minecraft.class_4820;
import net.minecraft.class_4821;
import net.minecraft.class_4822;
import net.minecraft.class_4823;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.block.entity.BlockEntityItemStackRenderHelper;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedModelManager;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.json.Transformation;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.texture.TextureUtil;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceReloadListener;
import net.minecraft.util.DyeColor;
import net.minecraft.util.FishType;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3i;

@Environment(EnvType.CLIENT)
public class ItemRenderer implements ResourceReloadListener {
    private static final Identifier ITEM_GLINT_TEXTURE = new Identifier("textures/misc/enchanted_item_glint.png");
    private boolean renderingAchievement = true;
    public float zOffset;
    private final ItemModels models;
    private final TextureManager textureManager;
    public static float field_22377 = 0.0F;
    public static float field_22378 = 0.0F;
    public static float field_22379 = 0.0F;
    public static float field_22380 = 0.0F;
    public static float field_22381 = 0.0F;
    public static float field_22382 = 0.0F;
    public static float field_22383 = 0.0F;
    public static float field_22384 = 0.0F;
    public static float field_22385 = 0.0F;

    public ItemRenderer(TextureManager var1, BakedModelManager var2) {
        this.textureManager = var1;
        this.models = new ItemModels(var2);
        this.initModels();
    }

    public void setRenderingAchievement(boolean var1) {
        this.renderingAchievement = var1;
    }

    public ItemModels getModels() {
        return this.models;
    }

    protected void addModel(Item var1, int var2, String var3) {
        this.models.putModel(var1, var2, new ModelIdentifier(var3, "inventory"));
    }

    protected void addModel(Block var1, int var2, String var3) {
        this.addModel(Item.fromBlock(var1), var2, var3);
    }

    private void addModel(Block var1, String var2) {
        this.addModel(var1, 0, var2);
    }

    private void addModel(Item var1, String var2) {
        this.addModel(var1, 0, var2);
    }

    private void renderBakedItemModel(BakedModel var1, ItemStack var2) {
        this.renderBakedItemModel(var1, -1, var2);
    }

    private void renderBakedItemModel(BakedModel var1, int var2) {
        this.renderBakedItemModel(var1, var2, null);
    }

    private void renderBakedItemModel(BakedModel var1, int var2, ItemStack var3) {
        Tessellator var4 = Tessellator.getInstance();
        BufferBuilder var5 = var4.getBuffer();
        var5.method_21806();
        var5.method_21802(VertexFormats.BLOCK_NORMALS);

        for (Direction var9 : Direction.values()) {
            this.renderBakedItemQuads(var5, var1.getByDirection(var9), var2, var3);
        }

        this.renderBakedItemQuads(var5, var1.getQuads(), var2, var3);
        var4.draw();
    }

    public void renderItem(ItemStack var1, BakedModel var2) {
        if (var1 != null) {
            GlStateManager.pushMatrix();
            GlStateManager.scale(0.5F, 0.5F, 0.5F);
            if (var2.isBuiltin()) {
                GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
                GlStateManager.translate(-0.5F, -0.5F, -0.5F);
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                GlStateManager.enableRescaleNormal();
                BlockEntityItemStackRenderHelper.INSTANCE.renderItem(var1);
            } else {
                GlStateManager.translate(-0.5F, -0.5F, -0.5F);
                this.renderBakedItemModel(var2, var1);
                if (var1.hasEnchantmentGlint()) {
                    this.renderGlint(var2);
                }
            }

            GlStateManager.popMatrix();
        }
    }

    private void renderGlint(BakedModel var1) {
        GlStateManager.depthMask(false);
        GlStateManager.depthFunc(514);
        GlStateManager.disableLighting();
        GlStateManager.blendFunc(768, 1);
        this.textureManager.bindTexture(ITEM_GLINT_TEXTURE);
        GlStateManager.matrixMode(5890);
        GlStateManager.pushMatrix();
        GlStateManager.scale(8.0F, 8.0F, 8.0F);
        float var2 = (float)(MinecraftClient.getTime() % 3000L) / 3000.0F / 8.0F;
        GlStateManager.translate(var2, 0.0F, 0.0F);
        GlStateManager.rotate(-50.0F, 0.0F, 0.0F, 1.0F);
        this.renderBakedItemModel(var1, -8372020);
        GlStateManager.popMatrix();
        GlStateManager.pushMatrix();
        GlStateManager.scale(8.0F, 8.0F, 8.0F);
        float var3 = (float)(MinecraftClient.getTime() % 4873L) / 4873.0F / 8.0F;
        GlStateManager.translate(-var3, 0.0F, 0.0F);
        GlStateManager.rotate(10.0F, 0.0F, 0.0F, 1.0F);
        this.renderBakedItemModel(var1, -8372020);
        GlStateManager.popMatrix();
        GlStateManager.matrixMode(5888);
        GlStateManager.blendFunc(770, 771);
        GlStateManager.enableLighting();
        GlStateManager.depthFunc(515);
        GlStateManager.depthMask(true);
        this.textureManager.bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
    }

    private void renderQuad(BufferBuilder var1, BakedQuad var2) {
        Vec3i var3 = var2.getFace().getVector();
        var1.putNormal(var3.getX(), var3.getY(), var3.getZ());
    }

    private void renderQuad(BufferBuilder var1, BakedQuad var2, int var3) {
        var1.putArray(var2.getVertexData());
        var1.putQuadColor(var3);
        this.renderQuad(var1, var2);
    }

    private void renderBakedItemQuads(BufferBuilder var1, List var2, int var3, ItemStack var4) {
        boolean var5 = var3 == -1 && var4 != null;
        int var6 = 0;

        for (int var7 = var2.size(); var6 < var7; var6++) {
            BakedQuad var8 = (BakedQuad)var2.get(var6);
            int var9 = var3;
            if (var5 && var8.hasColor()) {
                var9 = var4.getItem().getDisplayColor(var4, var8.getColorIndex());
                if (GameRenderer.anaglyphEnabled) {
                    var9 = TextureUtil.getAnaglyphColor(var9);
                }

                var9 |= -16777216;
            }

            this.renderQuad(var1, var8, var9);
        }
    }

    public boolean hasDepth(ItemStack var1) {
        BakedModel var2 = this.models.getModel(var1);
        return var2 == null ? false : var2.hasDepth();
    }

    private void preRenderGuiItemModel(ItemStack var1) {
        BakedModel var2 = this.models.getModel(var1);
        Item var3 = var1.getItem();
        if (var3 != null) {
            boolean var4 = var2.hasDepth();
            if (!var4) {
                GlStateManager.scale(2.0F, 2.0F, 2.0F);
            }

            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    public void method_10242(ItemStack var1) {
        if (var1 != null) {
            BakedModel var2 = this.models.getModel(var1);
            this.method_10244(var1, var2, class_2464.NONE);
        }
    }

    public void method_10245(ItemStack var1, LivingEntity var2, class_2464 var3) {
        if (var1 != null && var2 != null) {
            BakedModel var4 = this.models.getModel(var1);
            if (var2 instanceof PlayerEntity) {
                PlayerEntity var5 = (PlayerEntity)var2;
                Item var6 = var1.getItem();
                ModelIdentifier var7 = null;
                if (var6 == Items.FISHING_ROD && var5.fishHook != null) {
                    var7 = new ModelIdentifier("fishing_rod_cast", "inventory");
                } else if (var6 == Items.BOW && var5.getUsedItem() != null) {
                    int var8 = var1.getMaxUseTime() - var5.getItemUseTicks();
                    if (var8 >= 18) {
                        var7 = new ModelIdentifier("bow_pulling_2", "inventory");
                    } else if (var8 > 13) {
                        var7 = new ModelIdentifier("bow_pulling_1", "inventory");
                    } else if (var8 > 0) {
                        var7 = new ModelIdentifier("bow_pulling_0", "inventory");
                    }
                }

                if (var7 != null) {
                    var4 = this.models.getModelManager().getByIdentifier(var7);
                }
            }

            this.method_10244(var1, var4, var3);
        }
    }

    protected void method_21814(Transformation var1) {
        if (var1 != Transformation.DEFAULT) {
            GlStateManager.translate(var1.translation.x + field_22377, var1.translation.y + field_22378, var1.translation.z + field_22379);
            GlStateManager.rotate(var1.rotation.y + field_22381, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(var1.rotation.x + field_22380, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(var1.rotation.z + field_22382, 0.0F, 0.0F, 1.0F);
            GlStateManager.scale(var1.scale.x + field_22383, var1.scale.y + field_22384, var1.scale.z + field_22385);
        }
    }

    protected void method_10244(ItemStack var1, BakedModel var2, class_2464 var3) {
        this.textureManager.bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
        this.textureManager.getTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX).pushFilter(false, false);
        this.preRenderGuiItemModel(var1);
        GlStateManager.enableRescaleNormal();
        GlStateManager.alphaFunc(516, 0.1F);
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        GlStateManager.pushMatrix();
        switch (var3) {
            case NONE:
            default:
                break;
            case THIRD_PERSON:
                this.method_21814(var2.method_10377().field_22373);
                break;
            case FIRST_PERSON:
                this.method_21814(var2.method_10377().field_22374);
                break;
            case HEAD:
                this.method_21814(var2.method_10377().field_22375);
                break;
            case GUI:
                this.method_21814(var2.method_10377().field_22376);
        }

        this.renderItem(var1, var2);
        GlStateManager.popMatrix();
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableBlend();
        this.textureManager.bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
        this.textureManager.getTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX).pop();
    }

    public void renderGuiItemModel(ItemStack var1, int var2, int var3) {
        BakedModel var4 = this.models.getModel(var1);
        GlStateManager.pushMatrix();
        this.textureManager.bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
        this.textureManager.getTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX).pushFilter(false, false);
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableAlphaTest();
        GlStateManager.alphaFunc(516, 0.1F);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.renderGuiItemModelTransformations(var2, var3, var4.hasDepth());
        this.method_21814(var4.method_10377().field_22376);
        this.renderItem(var1, var4);
        GlStateManager.disableAlphaTest();
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableLighting();
        GlStateManager.popMatrix();
        this.textureManager.bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
        this.textureManager.getTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX).pop();
    }

    private void renderGuiItemModelTransformations(int var1, int var2, boolean var3) {
        GlStateManager.translate(var1, var2, 100.0F + this.zOffset);
        GlStateManager.translate(8.0F, 8.0F, 0.0F);
        GlStateManager.scale(1.0F, 1.0F, -1.0F);
        GlStateManager.scale(0.5F, 0.5F, 0.5F);
        if (var3) {
            GlStateManager.scale(40.0F, 40.0F, 40.0F);
            GlStateManager.rotate(210.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(-135.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.enableLighting();
        } else {
            GlStateManager.scale(64.0F, 64.0F, 64.0F);
            GlStateManager.rotate(180.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.disableLighting();
        }
    }

    public void renderInGuiWithOverrides(ItemStack var1, int var2, int var3) {
        if (var1 != null && var1.getItem() != null) {
            this.zOffset += 50.0F;

            try {
                this.renderGuiItemModel(var1, var2, var3);
            } catch (Throwable var7) {
                CrashReport var5 = CrashReport.create(var7, "Rendering item");
                CrashReportSection var6 = var5.addElement("Item being rendered");
                var6.add("Item Type", new class_4814(this, var1));
                var6.add("Item Aux", new class_4816(this, var1));
                var6.add("Item NBT", new class_4817(this, var1));
                var6.add("Item Foil", new class_4818(this, var1));
                throw new CrashException(var5);
            }

            this.zOffset -= 50.0F;
        }
    }

    public void renderGuiItemOverlay(TextRenderer var1, ItemStack var2, int var3, int var4) {
        this.renderGuiItemOverlay(var1, var2, var3, var4, null);
    }

    public void renderGuiItemOverlay(TextRenderer var1, ItemStack var2, int var3, int var4, String var5) {
        if (var2 != null) {
            if (var2.count != 1 || var5 != null) {
                String var6 = var5 == null ? String.valueOf(var2.count) : var5;
                if (var5 == null && var2.count < 1) {
                    var6 = Formatting.RED + String.valueOf(var2.count);
                }

                GlStateManager.disableLighting();
                GlStateManager.disableDepthTest();
                GlStateManager.disableBlend();
                var1.drawWithShadow(var6, var3 + 19 - 2 - var1.getStringWidth(var6), var4 + 6 + 3, 16777215);
                GlStateManager.enableLighting();
                GlStateManager.enableDepthTest();
            }

            if (var2.isDamaged()) {
                int var12 = (int)Math.round(13.0 - var2.getDamage() * 13.0 / var2.getMaxDamage());
                int var7 = (int)Math.round(255.0 - var2.getDamage() * 255.0 / var2.getMaxDamage());
                GlStateManager.disableLighting();
                GlStateManager.disableDepthTest();
                GlStateManager.disableTexture();
                GlStateManager.disableAlphaTest();
                GlStateManager.disableBlend();
                Tessellator var8 = Tessellator.getInstance();
                BufferBuilder var9 = var8.getBuffer();
                int var10 = 255 - var7 << 16 | var7 << 8;
                int var11 = (255 - var7) / 4 << 16 | 16128;
                this.method_10229(var9, var3 + 2, var4 + 13, 13, 2, 0);
                this.method_10229(var9, var3 + 2, var4 + 13, 12, 1, var11);
                this.method_10229(var9, var3 + 2, var4 + 13, var12, 1, var10);
                GlStateManager.enableBlend();
                GlStateManager.enableAlphaTest();
                GlStateManager.enableTexture();
                GlStateManager.enableLighting();
                GlStateManager.enableDepthTest();
            }
        }
    }

    private void method_10229(BufferBuilder var1, int var2, int var3, int var4, int var5, int var6) {
        var1.method_21806();
        var1.method_21807(var6);
        var1.method_9742(var2 + 0, var3 + 0, 0.0);
        var1.method_9742(var2 + 0, var3 + var5, 0.0);
        var1.method_9742(var2 + var4, var3 + var5, 0.0);
        var1.method_9742(var2 + var4, var3 + 0, 0.0);
        Tessellator.getInstance().draw();
    }

    private void initModels() {
        this.addModel(Blocks.ANVIL, "anvil_intact");
        this.addModel(Blocks.ANVIL, 1, "anvil_slightly_damaged");
        this.addModel(Blocks.ANVIL, 2, "anvil_very_damaged");
        this.addModel(Blocks.CARPET, DyeColor.BLACK.getId(), "black_carpet");
        this.addModel(Blocks.CARPET, DyeColor.BLUE.getId(), "blue_carpet");
        this.addModel(Blocks.CARPET, DyeColor.BROWN.getId(), "brown_carpet");
        this.addModel(Blocks.CARPET, DyeColor.CYAN.getId(), "cyan_carpet");
        this.addModel(Blocks.CARPET, DyeColor.GRAY.getId(), "gray_carpet");
        this.addModel(Blocks.CARPET, DyeColor.GREEN.getId(), "green_carpet");
        this.addModel(Blocks.CARPET, DyeColor.LIGHT_BLUE.getId(), "light_blue_carpet");
        this.addModel(Blocks.CARPET, DyeColor.LIME.getId(), "lime_carpet");
        this.addModel(Blocks.CARPET, DyeColor.MAGENTA.getId(), "magenta_carpet");
        this.addModel(Blocks.CARPET, DyeColor.ORANGE.getId(), "orange_carpet");
        this.addModel(Blocks.CARPET, DyeColor.PINK.getId(), "pink_carpet");
        this.addModel(Blocks.CARPET, DyeColor.PURPLE.getId(), "purple_carpet");
        this.addModel(Blocks.CARPET, DyeColor.RED.getId(), "red_carpet");
        this.addModel(Blocks.CARPET, DyeColor.SILVER.getId(), "silver_carpet");
        this.addModel(Blocks.CARPET, DyeColor.WHITE.getId(), "white_carpet");
        this.addModel(Blocks.CARPET, DyeColor.YELLOW.getId(), "yellow_carpet");
        this.addModel(Blocks.COBBLESTONE_WALL, class_2222.MOSSY.method_8952(), "mossy_cobblestone_wall");
        this.addModel(Blocks.COBBLESTONE_WALL, class_2222.NORMAL.method_8952(), "cobblestone_wall");
        this.addModel(Blocks.DIRT, class_2180.COARSE_DIRT.method_8736(), "coarse_dirt");
        this.addModel(Blocks.DIRT, class_2180.DIRT.method_8736(), "dirt");
        this.addModel(Blocks.DIRT, class_2180.PODZOL.method_8736(), "podzol");
        this.addModel(Blocks.DOUBLE_PLANT, class_2184.FERN.method_8755(), "double_fern");
        this.addModel(Blocks.DOUBLE_PLANT, class_2184.GRASS.method_8755(), "double_grass");
        this.addModel(Blocks.DOUBLE_PLANT, class_2184.PAEONIA.method_8755(), "paeonia");
        this.addModel(Blocks.DOUBLE_PLANT, class_2184.ROSE.method_8755(), "double_rose");
        this.addModel(Blocks.DOUBLE_PLANT, class_2184.SUNFLOWER.method_8755(), "sunflower");
        this.addModel(Blocks.DOUBLE_PLANT, class_2184.SYRINGA.method_8755(), "syringa");
        this.addModel(Blocks.LEAVES, class_2202.BIRCH.method_8842(), "birch_leaves");
        this.addModel(Blocks.LEAVES, class_2202.JUNGLE.method_8842(), "jungle_leaves");
        this.addModel(Blocks.LEAVES, class_2202.OAK.method_8842(), "oak_leaves");
        this.addModel(Blocks.LEAVES, class_2202.SPRUCE.method_8842(), "spruce_leaves");
        this.addModel(Blocks.LEAVES2, class_2202.ACACIA.method_8842() - 4, "acacia_leaves");
        this.addModel(Blocks.LEAVES2, class_2202.DARK_OAK.method_8842() - 4, "dark_oak_leaves");
        this.addModel(Blocks.LOG, class_2202.BIRCH.method_8842(), "birch_log");
        this.addModel(Blocks.LOG, class_2202.JUNGLE.method_8842(), "jungle_log");
        this.addModel(Blocks.LOG, class_2202.OAK.method_8842(), "oak_log");
        this.addModel(Blocks.LOG, class_2202.SPRUCE.method_8842(), "spruce_log");
        this.addModel(Blocks.LOG2, class_2202.ACACIA.method_8842() - 4, "acacia_log");
        this.addModel(Blocks.LOG2, class_2202.DARK_OAK.method_8842() - 4, "dark_oak_log");
        this.addModel(Blocks.MONSTER_EGG, class_2198.CHISELED_STONEBRICK.method_8826(), "chiseled_brick_monster_egg");
        this.addModel(Blocks.MONSTER_EGG, class_2198.COBBLESTONE.method_8826(), "cobblestone_monster_egg");
        this.addModel(Blocks.MONSTER_EGG, class_2198.CRACKED_STONEBRICK.method_8826(), "cracked_brick_monster_egg");
        this.addModel(Blocks.MONSTER_EGG, class_2198.MOSSY_STONEBRICK.method_8826(), "mossy_brick_monster_egg");
        this.addModel(Blocks.MONSTER_EGG, class_2198.STONE.method_8826(), "stone_monster_egg");
        this.addModel(Blocks.MONSTER_EGG, class_2198.STONEBRICK.method_8826(), "stone_brick_monster_egg");
        this.addModel(Blocks.PLANKS, class_2202.ACACIA.method_8842(), "acacia_planks");
        this.addModel(Blocks.PLANKS, class_2202.BIRCH.method_8842(), "birch_planks");
        this.addModel(Blocks.PLANKS, class_2202.DARK_OAK.method_8842(), "dark_oak_planks");
        this.addModel(Blocks.PLANKS, class_2202.JUNGLE.method_8842(), "jungle_planks");
        this.addModel(Blocks.PLANKS, class_2202.OAK.method_8842(), "oak_planks");
        this.addModel(Blocks.PLANKS, class_2202.SPRUCE.method_8842(), "spruce_planks");
        this.addModel(Blocks.PRISMARINE, class_2204.BRICKS.method_8857(), "prismarine_bricks");
        this.addModel(Blocks.PRISMARINE, class_2204.DARK.method_8857(), "dark_prismarine");
        this.addModel(Blocks.PRISMARINE, class_2204.ROUGH.method_8857(), "prismarine");
        this.addModel(Blocks.QUARTZ_BLOCK, class_2205.CHISELED.method_8867(), "chiseled_quartz_block");
        this.addModel(Blocks.QUARTZ_BLOCK, class_2205.DEFAULT.method_8867(), "quartz_block");
        this.addModel(Blocks.QUARTZ_BLOCK, class_2205.LINES_Y.method_8867(), "quartz_column");
        this.addModel(Blocks.RED_FLOWER, class_2185.ALLIUM.method_8786(), "allium");
        this.addModel(Blocks.RED_FLOWER, class_2185.BLUE_ORCHID.method_8786(), "blue_orchid");
        this.addModel(Blocks.RED_FLOWER, class_2185.HOUSTONIA.method_8786(), "houstonia");
        this.addModel(Blocks.RED_FLOWER, class_2185.ORANGE_TULIP.method_8786(), "orange_tulip");
        this.addModel(Blocks.RED_FLOWER, class_2185.OXEYE_DAISY.method_8786(), "oxeye_daisy");
        this.addModel(Blocks.RED_FLOWER, class_2185.PINK_TULIP.method_8786(), "pink_tulip");
        this.addModel(Blocks.RED_FLOWER, class_2185.POPPY.method_8786(), "poppy");
        this.addModel(Blocks.RED_FLOWER, class_2185.RED_TULIP.method_8786(), "red_tulip");
        this.addModel(Blocks.RED_FLOWER, class_2185.WHITE_TULIP.method_8786(), "white_tulip");
        this.addModel(Blocks.SAND, class_2210.RED_SAND.method_8888(), "red_sand");
        this.addModel(Blocks.SAND, class_2210.SAND.method_8888(), "sand");
        this.addModel(Blocks.SANDSTONE, class_2211.CHISELED.method_8892(), "chiseled_sandstone");
        this.addModel(Blocks.SANDSTONE, class_2211.DEFAULT.method_8892(), "sandstone");
        this.addModel(Blocks.SANDSTONE, class_2211.SMOOTH.method_8892(), "smooth_sandstone");
        this.addModel(Blocks.RED_SANDSTONE, class_2208.CHISELED.method_8869(), "chiseled_red_sandstone");
        this.addModel(Blocks.RED_SANDSTONE, class_2208.DEFAULT.method_8869(), "red_sandstone");
        this.addModel(Blocks.RED_SANDSTONE, class_2208.SMOOTH.method_8869(), "smooth_red_sandstone");
        this.addModel(Blocks.SAPLING, class_2202.ACACIA.method_8842(), "acacia_sapling");
        this.addModel(Blocks.SAPLING, class_2202.BIRCH.method_8842(), "birch_sapling");
        this.addModel(Blocks.SAPLING, class_2202.DARK_OAK.method_8842(), "dark_oak_sapling");
        this.addModel(Blocks.SAPLING, class_2202.JUNGLE.method_8842(), "jungle_sapling");
        this.addModel(Blocks.SAPLING, class_2202.OAK.method_8842(), "oak_sapling");
        this.addModel(Blocks.SAPLING, class_2202.SPRUCE.method_8842(), "spruce_sapling");
        this.addModel(Blocks.SPONGE, 0, "sponge");
        this.addModel(Blocks.SPONGE, 1, "sponge_wet");
        this.addModel(Blocks.STAINED_GLASS, DyeColor.BLACK.getId(), "black_stained_glass");
        this.addModel(Blocks.STAINED_GLASS, DyeColor.BLUE.getId(), "blue_stained_glass");
        this.addModel(Blocks.STAINED_GLASS, DyeColor.BROWN.getId(), "brown_stained_glass");
        this.addModel(Blocks.STAINED_GLASS, DyeColor.CYAN.getId(), "cyan_stained_glass");
        this.addModel(Blocks.STAINED_GLASS, DyeColor.GRAY.getId(), "gray_stained_glass");
        this.addModel(Blocks.STAINED_GLASS, DyeColor.GREEN.getId(), "green_stained_glass");
        this.addModel(Blocks.STAINED_GLASS, DyeColor.LIGHT_BLUE.getId(), "light_blue_stained_glass");
        this.addModel(Blocks.STAINED_GLASS, DyeColor.LIME.getId(), "lime_stained_glass");
        this.addModel(Blocks.STAINED_GLASS, DyeColor.MAGENTA.getId(), "magenta_stained_glass");
        this.addModel(Blocks.STAINED_GLASS, DyeColor.ORANGE.getId(), "orange_stained_glass");
        this.addModel(Blocks.STAINED_GLASS, DyeColor.PINK.getId(), "pink_stained_glass");
        this.addModel(Blocks.STAINED_GLASS, DyeColor.PURPLE.getId(), "purple_stained_glass");
        this.addModel(Blocks.STAINED_GLASS, DyeColor.RED.getId(), "red_stained_glass");
        this.addModel(Blocks.STAINED_GLASS, DyeColor.SILVER.getId(), "silver_stained_glass");
        this.addModel(Blocks.STAINED_GLASS, DyeColor.WHITE.getId(), "white_stained_glass");
        this.addModel(Blocks.STAINED_GLASS, DyeColor.YELLOW.getId(), "yellow_stained_glass");
        this.addModel(Blocks.STAINED_GLASS_PANE, DyeColor.BLACK.getId(), "black_stained_glass_pane");
        this.addModel(Blocks.STAINED_GLASS_PANE, DyeColor.BLUE.getId(), "blue_stained_glass_pane");
        this.addModel(Blocks.STAINED_GLASS_PANE, DyeColor.BROWN.getId(), "brown_stained_glass_pane");
        this.addModel(Blocks.STAINED_GLASS_PANE, DyeColor.CYAN.getId(), "cyan_stained_glass_pane");
        this.addModel(Blocks.STAINED_GLASS_PANE, DyeColor.GRAY.getId(), "gray_stained_glass_pane");
        this.addModel(Blocks.STAINED_GLASS_PANE, DyeColor.GREEN.getId(), "green_stained_glass_pane");
        this.addModel(Blocks.STAINED_GLASS_PANE, DyeColor.LIGHT_BLUE.getId(), "light_blue_stained_glass_pane");
        this.addModel(Blocks.STAINED_GLASS_PANE, DyeColor.LIME.getId(), "lime_stained_glass_pane");
        this.addModel(Blocks.STAINED_GLASS_PANE, DyeColor.MAGENTA.getId(), "magenta_stained_glass_pane");
        this.addModel(Blocks.STAINED_GLASS_PANE, DyeColor.ORANGE.getId(), "orange_stained_glass_pane");
        this.addModel(Blocks.STAINED_GLASS_PANE, DyeColor.PINK.getId(), "pink_stained_glass_pane");
        this.addModel(Blocks.STAINED_GLASS_PANE, DyeColor.PURPLE.getId(), "purple_stained_glass_pane");
        this.addModel(Blocks.STAINED_GLASS_PANE, DyeColor.RED.getId(), "red_stained_glass_pane");
        this.addModel(Blocks.STAINED_GLASS_PANE, DyeColor.SILVER.getId(), "silver_stained_glass_pane");
        this.addModel(Blocks.STAINED_GLASS_PANE, DyeColor.WHITE.getId(), "white_stained_glass_pane");
        this.addModel(Blocks.STAINED_GLASS_PANE, DyeColor.YELLOW.getId(), "yellow_stained_glass_pane");
        this.addModel(Blocks.STAINED_TERRACOTTA, DyeColor.BLACK.getId(), "black_stained_hardened_clay");
        this.addModel(Blocks.STAINED_TERRACOTTA, DyeColor.BLUE.getId(), "blue_stained_hardened_clay");
        this.addModel(Blocks.STAINED_TERRACOTTA, DyeColor.BROWN.getId(), "brown_stained_hardened_clay");
        this.addModel(Blocks.STAINED_TERRACOTTA, DyeColor.CYAN.getId(), "cyan_stained_hardened_clay");
        this.addModel(Blocks.STAINED_TERRACOTTA, DyeColor.GRAY.getId(), "gray_stained_hardened_clay");
        this.addModel(Blocks.STAINED_TERRACOTTA, DyeColor.GREEN.getId(), "green_stained_hardened_clay");
        this.addModel(Blocks.STAINED_TERRACOTTA, DyeColor.LIGHT_BLUE.getId(), "light_blue_stained_hardened_clay");
        this.addModel(Blocks.STAINED_TERRACOTTA, DyeColor.LIME.getId(), "lime_stained_hardened_clay");
        this.addModel(Blocks.STAINED_TERRACOTTA, DyeColor.MAGENTA.getId(), "magenta_stained_hardened_clay");
        this.addModel(Blocks.STAINED_TERRACOTTA, DyeColor.ORANGE.getId(), "orange_stained_hardened_clay");
        this.addModel(Blocks.STAINED_TERRACOTTA, DyeColor.PINK.getId(), "pink_stained_hardened_clay");
        this.addModel(Blocks.STAINED_TERRACOTTA, DyeColor.PURPLE.getId(), "purple_stained_hardened_clay");
        this.addModel(Blocks.STAINED_TERRACOTTA, DyeColor.RED.getId(), "red_stained_hardened_clay");
        this.addModel(Blocks.STAINED_TERRACOTTA, DyeColor.SILVER.getId(), "silver_stained_hardened_clay");
        this.addModel(Blocks.STAINED_TERRACOTTA, DyeColor.WHITE.getId(), "white_stained_hardened_clay");
        this.addModel(Blocks.STAINED_TERRACOTTA, DyeColor.YELLOW.getId(), "yellow_stained_hardened_clay");
        this.addModel(Blocks.STONE, class_2217.ANDESITE.method_8919(), "andesite");
        this.addModel(Blocks.STONE, class_2217.ANDESITE_SMOOTH.method_8919(), "andesite_smooth");
        this.addModel(Blocks.STONE, class_2217.DIORITE.method_8919(), "diorite");
        this.addModel(Blocks.STONE, class_2217.DIORITE_SMOOTH.method_8919(), "diorite_smooth");
        this.addModel(Blocks.STONE, class_2217.GRANITE.method_8919(), "granite");
        this.addModel(Blocks.STONE, class_2217.GRANITE_SMOOTH.method_8919(), "granite_smooth");
        this.addModel(Blocks.STONE, class_2217.STONE.method_8919(), "stone");
        this.addModel(Blocks.STONE_BRICKS, class_2218.CRACKED.method_8923(), "cracked_stonebrick");
        this.addModel(Blocks.STONE_BRICKS, class_2218.DEFAULT.method_8923(), "stonebrick");
        this.addModel(Blocks.STONE_BRICKS, class_2218.CHISELED.method_8923(), "chiseled_stonebrick");
        this.addModel(Blocks.STONE_BRICKS, class_2218.MOSSY.method_8923(), "mossy_stonebrick");
        this.addModel(Blocks.STONE_SLAB, class_2219.BRICK.method_8926(), "brick_slab");
        this.addModel(Blocks.STONE_SLAB, class_2219.COBBLESTONE.method_8926(), "cobblestone_slab");
        this.addModel(Blocks.STONE_SLAB, class_2219.WOOD.method_8926(), "old_wood_slab");
        this.addModel(Blocks.STONE_SLAB, class_2219.NETHERBRICK.method_8926(), "nether_brick_slab");
        this.addModel(Blocks.STONE_SLAB, class_2219.QUARTZ.method_8926(), "quartz_slab");
        this.addModel(Blocks.STONE_SLAB, class_2219.SAND.method_8926(), "sandstone_slab");
        this.addModel(Blocks.STONE_SLAB, class_2219.SMOOTHBRICK.method_8926(), "stone_brick_slab");
        this.addModel(Blocks.STONE_SLAB, class_2219.STONE.method_8926(), "stone_slab");
        this.addModel(Blocks.STONE_SLAB2, class_2201.RED_SANDSTONE.method_8835(), "red_sandstone_slab");
        this.addModel(Blocks.TALLGRASS, class_2220.DEAD_BUSH.method_8930(), "dead_bush");
        this.addModel(Blocks.TALLGRASS, class_2220.FERN.method_8930(), "fern");
        this.addModel(Blocks.TALLGRASS, class_2220.GRASS.method_8930(), "tall_grass");
        this.addModel(Blocks.WOODEN_SLAB, class_2202.ACACIA.method_8842(), "acacia_slab");
        this.addModel(Blocks.WOODEN_SLAB, class_2202.BIRCH.method_8842(), "birch_slab");
        this.addModel(Blocks.WOODEN_SLAB, class_2202.DARK_OAK.method_8842(), "dark_oak_slab");
        this.addModel(Blocks.WOODEN_SLAB, class_2202.JUNGLE.method_8842(), "jungle_slab");
        this.addModel(Blocks.WOODEN_SLAB, class_2202.OAK.method_8842(), "oak_slab");
        this.addModel(Blocks.WOODEN_SLAB, class_2202.SPRUCE.method_8842(), "spruce_slab");
        this.addModel(Blocks.WOOL, DyeColor.BLACK.getId(), "black_wool");
        this.addModel(Blocks.WOOL, DyeColor.BLUE.getId(), "blue_wool");
        this.addModel(Blocks.WOOL, DyeColor.BROWN.getId(), "brown_wool");
        this.addModel(Blocks.WOOL, DyeColor.CYAN.getId(), "cyan_wool");
        this.addModel(Blocks.WOOL, DyeColor.GRAY.getId(), "gray_wool");
        this.addModel(Blocks.WOOL, DyeColor.GREEN.getId(), "green_wool");
        this.addModel(Blocks.WOOL, DyeColor.LIGHT_BLUE.getId(), "light_blue_wool");
        this.addModel(Blocks.WOOL, DyeColor.LIME.getId(), "lime_wool");
        this.addModel(Blocks.WOOL, DyeColor.MAGENTA.getId(), "magenta_wool");
        this.addModel(Blocks.WOOL, DyeColor.ORANGE.getId(), "orange_wool");
        this.addModel(Blocks.WOOL, DyeColor.PINK.getId(), "pink_wool");
        this.addModel(Blocks.WOOL, DyeColor.PURPLE.getId(), "purple_wool");
        this.addModel(Blocks.WOOL, DyeColor.RED.getId(), "red_wool");
        this.addModel(Blocks.WOOL, DyeColor.SILVER.getId(), "silver_wool");
        this.addModel(Blocks.WOOL, DyeColor.WHITE.getId(), "white_wool");
        this.addModel(Blocks.WOOL, DyeColor.YELLOW.getId(), "yellow_wool");
        this.addModel(Blocks.ACACIA_STAIRS, "acacia_stairs");
        this.addModel(Blocks.ACTIVATOR_RAIL, "activator_rail");
        this.addModel(Blocks.BEACON, "beacon");
        this.addModel(Blocks.BEDROCK, "bedrock");
        this.addModel(Blocks.BIRCH_STAIRS, "birch_stairs");
        this.addModel(Blocks.BOOKSHELF, "bookshelf");
        this.addModel(Blocks.BRICKS, "brick_block");
        this.addModel(Blocks.BRICKS, "brick_block");
        this.addModel(Blocks.BRICK_STAIRS, "brick_stairs");
        this.addModel(Blocks.BROWN_MUSHROOM, "brown_mushroom");
        this.addModel(Blocks.CACTUS, "cactus");
        this.addModel(Blocks.CLAY, "clay");
        this.addModel(Blocks.COAL_BLOCK, "coal_block");
        this.addModel(Blocks.COAL_ORE, "coal_ore");
        this.addModel(Blocks.COBBLESTONE, "cobblestone");
        this.addModel(Blocks.CRAFTING_TABLE, "crafting_table");
        this.addModel(Blocks.DARK_OAK_STAIRS, "dark_oak_stairs");
        this.addModel(Blocks.DAYLIGHT_DETECTOR, "daylight_detector");
        this.addModel(Blocks.DEADBUSH, "dead_bush");
        this.addModel(Blocks.DETECTOR_RAIL, "detector_rail");
        this.addModel(Blocks.DIAMOND_BLOCK, "diamond_block");
        this.addModel(Blocks.DIAMOND_ORE, "diamond_ore");
        this.addModel(Blocks.DISPENSER, "dispenser");
        this.addModel(Blocks.DROPPER, "dropper");
        this.addModel(Blocks.EMERALD_BLOCK, "emerald_block");
        this.addModel(Blocks.EMERALD_ORE, "emerald_ore");
        this.addModel(Blocks.ENCHANTING_TABLE, "enchanting_table");
        this.addModel(Blocks.END_PORTAL_FRAME, "end_portal_frame");
        this.addModel(Blocks.END_STONE, "end_stone");
        this.addModel(Blocks.OAK_FENCE, "oak_fence");
        this.addModel(Blocks.SPRUCE_FENCE, "spruce_fence");
        this.addModel(Blocks.BIRCH_FENCE, "birch_fence");
        this.addModel(Blocks.JUNGLE_FENCE, "jungle_fence");
        this.addModel(Blocks.DARK_OAK_FENCE, "dark_oak_fence");
        this.addModel(Blocks.ACACIA_FENCE, "acacia_fence");
        this.addModel(Blocks.OAK_FENCE_GATE, "oak_fence_gate");
        this.addModel(Blocks.SPRUCE_FENCE_GATE, "spruce_fence_gate");
        this.addModel(Blocks.BIRCH_FENCE_GATE, "birch_fence_gate");
        this.addModel(Blocks.JUNGLE_FENCE_GATE, "jungle_fence_gate");
        this.addModel(Blocks.DARK_OAK_FENCE_GATE, "dark_oak_fence_gate");
        this.addModel(Blocks.ACACIA_FENCE_GATE, "acacia_fence_gate");
        this.addModel(Blocks.FURNACE, "furnace");
        this.addModel(Blocks.GLASS, "glass");
        this.addModel(Blocks.GLASS_PANE, "glass_pane");
        this.addModel(Blocks.GLOWSTONE, "glowstone");
        this.addModel(Blocks.POWERED_RAIL, "golden_rail");
        this.addModel(Blocks.GOLD_BLOCK, "gold_block");
        this.addModel(Blocks.GOLD_ORE, "gold_ore");
        this.addModel(Blocks.GRASS, "grass");
        this.addModel(Blocks.GRAVEL, "gravel");
        this.addModel(Blocks.TERRACOTTA, "hardened_clay");
        this.addModel(Blocks.HAY_BALE, "hay_block");
        this.addModel(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE, "heavy_weighted_pressure_plate");
        this.addModel(Blocks.HOPPER, "hopper");
        this.addModel(Blocks.ICE, "ice");
        this.addModel(Blocks.IRON_BARS, "iron_bars");
        this.addModel(Blocks.IRON_BLOCK, "iron_block");
        this.addModel(Blocks.IRON_ORE, "iron_ore");
        this.addModel(Blocks.IRON_TRAPDOOR, "iron_trapdoor");
        this.addModel(Blocks.JUKEBOX, "jukebox");
        this.addModel(Blocks.JUNGLE_STAIRS, "jungle_stairs");
        this.addModel(Blocks.LADDER, "ladder");
        this.addModel(Blocks.LAPIS_LAZULI_BLOCK, "lapis_block");
        this.addModel(Blocks.LAPIS_LAZULI_ORE, "lapis_ore");
        this.addModel(Blocks.LEVER, "lever");
        this.addModel(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE, "light_weighted_pressure_plate");
        this.addModel(Blocks.JACK_O_LANTERN, "lit_pumpkin");
        this.addModel(Blocks.MELON_BLOCK, "melon_block");
        this.addModel(Blocks.MOSSY_COBBLESTONE, "mossy_cobblestone");
        this.addModel(Blocks.MYCELIUM, "mycelium");
        this.addModel(Blocks.NETHERRACK, "netherrack");
        this.addModel(Blocks.NETHER_BRICKS, "nether_brick");
        this.addModel(Blocks.NETHER_BRICK_FENCE, "nether_brick_fence");
        this.addModel(Blocks.NETHER_BRICK_STAIRS, "nether_brick_stairs");
        this.addModel(Blocks.NOTEBLOCK, "noteblock");
        this.addModel(Blocks.WOODEN_STAIRS, "oak_stairs");
        this.addModel(Blocks.OBSIDIAN, "obsidian");
        this.addModel(Blocks.PACKED_ICE, "packed_ice");
        this.addModel(Blocks.PISTON, "piston");
        this.addModel(Blocks.PUMPKIN, "pumpkin");
        this.addModel(Blocks.NETHER_QUARTZ_ORE, "quartz_ore");
        this.addModel(Blocks.QUARTZ_STAIRS, "quartz_stairs");
        this.addModel(Blocks.RAIL, "rail");
        this.addModel(Blocks.REDSTONE_BLOCK, "redstone_block");
        this.addModel(Blocks.REDSTONE_LAMP, "redstone_lamp");
        this.addModel(Blocks.REDSTONE_ORE, "redstone_ore");
        this.addModel(Blocks.REDSTONE_TORCH, "redstone_torch");
        this.addModel(Blocks.RED_MUSHROOM, "red_mushroom");
        this.addModel(Blocks.SANDSTONE_STAIRS, "sandstone_stairs");
        this.addModel(Blocks.RED_SANDSTONE_STAIRS, "red_sandstone_stairs");
        this.addModel(Blocks.SEA_LANTERN, "sea_lantern");
        this.addModel(Blocks.SLIME_BLOCK, "slime");
        this.addModel(Blocks.SNOW, "snow");
        this.addModel(Blocks.SNOW_LAYER, "snow_layer");
        this.addModel(Blocks.SOULSAND, "soul_sand");
        this.addModel(Blocks.SPRUCE_STAIRS, "spruce_stairs");
        this.addModel(Blocks.STICKY_PISTON, "sticky_piston");
        this.addModel(Blocks.STONE_BRICK_STAIRS, "stone_brick_stairs");
        this.addModel(Blocks.STONE_BUTTON, "stone_button");
        this.addModel(Blocks.STONE_PRESSURE_PLATE, "stone_pressure_plate");
        this.addModel(Blocks.STONE_STAIRS, "stone_stairs");
        this.addModel(Blocks.TNT, "tnt");
        this.addModel(Blocks.TORCH, "torch");
        this.addModel(Blocks.TRAPDOOR, "trapdoor");
        this.addModel(Blocks.TRIPWIRE_HOOK, "tripwire_hook");
        this.addModel(Blocks.VINE, "vine");
        this.addModel(Blocks.LILY_PAD, "waterlily");
        this.addModel(Blocks.COBWEB, "web");
        this.addModel(Blocks.WOODEN_BUTTON, "wooden_button");
        this.addModel(Blocks.WOODEN_PRESSURE_PLATE, "wooden_pressure_plate");
        this.addModel(Blocks.YELLOW_FLOWER, class_2185.DANDELION.method_8786(), "dandelion");
        this.addModel(Blocks.CHEST, "chest");
        this.addModel(Blocks.TRAPPED_CHEST, "trapped_chest");
        this.addModel(Blocks.ENDERCHEST, "ender_chest");
        this.addModel(Items.IRON_SHOVEL, "iron_shovel");
        this.addModel(Items.IRON_PICKAXE, "iron_pickaxe");
        this.addModel(Items.IRON_AXE, "iron_axe");
        this.addModel(Items.FLINT_AND_STEEL, "flint_and_steel");
        this.addModel(Items.APPLE, "apple");
        this.addModel(Items.BOW, 0, "bow");
        this.addModel(Items.BOW, 1, "bow_pulling_0");
        this.addModel(Items.BOW, 2, "bow_pulling_1");
        this.addModel(Items.BOW, 3, "bow_pulling_2");
        this.addModel(Items.ARROW, "arrow");
        this.addModel(Items.COAL, 0, "coal");
        this.addModel(Items.COAL, 1, "charcoal");
        this.addModel(Items.DIAMOND, "diamond");
        this.addModel(Items.IRON_INGOT, "iron_ingot");
        this.addModel(Items.GOLD_INGOT, "gold_ingot");
        this.addModel(Items.IRON_SWORD, "iron_sword");
        this.addModel(Items.WOODEN_SWORD, "wooden_sword");
        this.addModel(Items.WOODEN_SHOVEL, "wooden_shovel");
        this.addModel(Items.WOODEN_PICKAXE, "wooden_pickaxe");
        this.addModel(Items.WOODEN_AXE, "wooden_axe");
        this.addModel(Items.STONE_SWORD, "stone_sword");
        this.addModel(Items.STONE_SHOVEL, "stone_shovel");
        this.addModel(Items.STONE_PICKAXE, "stone_pickaxe");
        this.addModel(Items.STONE_AXE, "stone_axe");
        this.addModel(Items.DIAMOND_SWORD, "diamond_sword");
        this.addModel(Items.DIAMOND_SHOVEL, "diamond_shovel");
        this.addModel(Items.DIAMOND_PICKAXE, "diamond_pickaxe");
        this.addModel(Items.DIAMOND_AXE, "diamond_axe");
        this.addModel(Items.STICK, "stick");
        this.addModel(Items.BOWL, "bowl");
        this.addModel(Items.MUSHROOM_STEW, "mushroom_stew");
        this.addModel(Items.GOLDEN_SWORD, "golden_sword");
        this.addModel(Items.GOLDEN_SHOVEL, "golden_shovel");
        this.addModel(Items.GOLDEN_PICKAXE, "golden_pickaxe");
        this.addModel(Items.GOLDEN_AXE, "golden_axe");
        this.addModel(Items.STRING, "string");
        this.addModel(Items.FEATHER, "feather");
        this.addModel(Items.GUNPOWDER, "gunpowder");
        this.addModel(Items.WOODEN_HOE, "wooden_hoe");
        this.addModel(Items.STONE_HOE, "stone_hoe");
        this.addModel(Items.IRON_HOE, "iron_hoe");
        this.addModel(Items.DIAMOND_HOE, "diamond_hoe");
        this.addModel(Items.GOLDEN_HOE, "golden_hoe");
        this.addModel(Items.WHEAT_SEEDS, "wheat_seeds");
        this.addModel(Items.WHEAT, "wheat");
        this.addModel(Items.BREAD, "bread");
        this.addModel(Items.LEATHER_HELMET, "leather_helmet");
        this.addModel(Items.LEATHER_CHESTPLATE, "leather_chestplate");
        this.addModel(Items.LEATHER_LEGGINGS, "leather_leggings");
        this.addModel(Items.LEATHER_BOOTS, "leather_boots");
        this.addModel(Items.CHAINMAIL_HELMET, "chainmail_helmet");
        this.addModel(Items.CHAINMAIL_CHESTPLATE, "chainmail_chestplate");
        this.addModel(Items.CHAINMAIL_LEGGINGS, "chainmail_leggings");
        this.addModel(Items.CHAINMAIL_BOOTS, "chainmail_boots");
        this.addModel(Items.IRON_HELMET, "iron_helmet");
        this.addModel(Items.IRON_CHESTPLATE, "iron_chestplate");
        this.addModel(Items.IRON_LEGGINGS, "iron_leggings");
        this.addModel(Items.IRON_BOOTS, "iron_boots");
        this.addModel(Items.DIAMOND_HELMET, "diamond_helmet");
        this.addModel(Items.DIAMOND_CHESTPLATE, "diamond_chestplate");
        this.addModel(Items.DIAMOND_LEGGINGS, "diamond_leggings");
        this.addModel(Items.DIAMOND_BOOTS, "diamond_boots");
        this.addModel(Items.GOLDEN_HELMET, "golden_helmet");
        this.addModel(Items.GOLDEN_CHESTPLATE, "golden_chestplate");
        this.addModel(Items.GOLDEN_LEGGINGS, "golden_leggings");
        this.addModel(Items.GOLDEN_BOOTS, "golden_boots");
        this.addModel(Items.FLINT, "flint");
        this.addModel(Items.RAW_PORKCHOP, "porkchop");
        this.addModel(Items.COOKED_PORKCHOP, "cooked_porkchop");
        this.addModel(Items.PAINTING, "painting");
        this.addModel(Items.GOLDEN_APPLE, "golden_apple");
        this.addModel(Items.GOLDEN_APPLE, 1, "golden_apple");
        this.addModel(Items.SIGN, "sign");
        this.addModel(Items.OAK_DOOR, "oak_door");
        this.addModel(Items.SPRUCE_DOOR, "spruce_door");
        this.addModel(Items.BIRCH_DOOR, "birch_door");
        this.addModel(Items.JUNGLE_DOOR, "jungle_door");
        this.addModel(Items.ACACIA_DOOR, "acacia_door");
        this.addModel(Items.DARK_OAK_DOOR, "dark_oak_door");
        this.addModel(Items.BUCKET, "bucket");
        this.addModel(Items.WATER_BUCKET, "water_bucket");
        this.addModel(Items.LAVA_BUCKET, "lava_bucket");
        this.addModel(Items.MINECART, "minecart");
        this.addModel(Items.SADDLE, "saddle");
        this.addModel(Items.IRON_DOOR, "iron_door");
        this.addModel(Items.REDSTONE, "redstone");
        this.addModel(Items.SNOWBALL, "snowball");
        this.addModel(Items.BOAT, "boat");
        this.addModel(Items.LEATHER, "leather");
        this.addModel(Items.MILK_BUCKET, "milk_bucket");
        this.addModel(Items.BRICK, "brick");
        this.addModel(Items.CLAY_BALL, "clay_ball");
        this.addModel(Items.SUGARCANE, "reeds");
        this.addModel(Items.PAPER, "paper");
        this.addModel(Items.BOOK, "book");
        this.addModel(Items.SLIME_BALL, "slime_ball");
        this.addModel(Items.MINECART_WITH_CHEST, "chest_minecart");
        this.addModel(Items.MINECART_WITH_FURNACE, "furnace_minecart");
        this.addModel(Items.EGG, "egg");
        this.addModel(Items.COMPASS, "compass");
        this.addModel(Items.FISHING_ROD, "fishing_rod");
        this.addModel(Items.FISHING_ROD, 1, "fishing_rod_cast");
        this.addModel(Items.CLOCK, "clock");
        this.addModel(Items.GLOWSTONE_DUST, "glowstone_dust");
        this.addModel(Items.RAW_FISH, FishType.COD.getMeta(), "cod");
        this.addModel(Items.RAW_FISH, FishType.SALMON.getMeta(), "salmon");
        this.addModel(Items.RAW_FISH, FishType.CLOWNFISH.getMeta(), "clownfish");
        this.addModel(Items.RAW_FISH, FishType.PUFFERFISH.getMeta(), "pufferfish");
        this.addModel(Items.COOKED_FISH, FishType.COD.getMeta(), "cooked_cod");
        this.addModel(Items.COOKED_FISH, FishType.SALMON.getMeta(), "cooked_salmon");
        this.addModel(Items.DYE, DyeColor.BLACK.getSwappedId(), "dye_black");
        this.addModel(Items.DYE, DyeColor.RED.getSwappedId(), "dye_red");
        this.addModel(Items.DYE, DyeColor.GREEN.getSwappedId(), "dye_green");
        this.addModel(Items.DYE, DyeColor.BROWN.getSwappedId(), "dye_brown");
        this.addModel(Items.DYE, DyeColor.BLUE.getSwappedId(), "dye_blue");
        this.addModel(Items.DYE, DyeColor.PURPLE.getSwappedId(), "dye_purple");
        this.addModel(Items.DYE, DyeColor.CYAN.getSwappedId(), "dye_cyan");
        this.addModel(Items.DYE, DyeColor.SILVER.getSwappedId(), "dye_silver");
        this.addModel(Items.DYE, DyeColor.GRAY.getSwappedId(), "dye_gray");
        this.addModel(Items.DYE, DyeColor.PINK.getSwappedId(), "dye_pink");
        this.addModel(Items.DYE, DyeColor.LIME.getSwappedId(), "dye_lime");
        this.addModel(Items.DYE, DyeColor.YELLOW.getSwappedId(), "dye_yellow");
        this.addModel(Items.DYE, DyeColor.LIGHT_BLUE.getSwappedId(), "dye_light_blue");
        this.addModel(Items.DYE, DyeColor.MAGENTA.getSwappedId(), "dye_magenta");
        this.addModel(Items.DYE, DyeColor.ORANGE.getSwappedId(), "dye_orange");
        this.addModel(Items.DYE, DyeColor.WHITE.getSwappedId(), "dye_white");
        this.addModel(Items.BONE, "bone");
        this.addModel(Items.SUGAR, "sugar");
        this.addModel(Items.CAKE, "cake");
        this.addModel(Items.BED, "bed");
        this.addModel(Items.REPEATER, "repeater");
        this.addModel(Items.COOKIE, "cookie");
        this.addModel(Items.SHEARS, "shears");
        this.addModel(Items.MELON, "melon");
        this.addModel(Items.PUMPKIN_SEEDS, "pumpkin_seeds");
        this.addModel(Items.MELON_SEEDS, "melon_seeds");
        this.addModel(Items.BEEF, "beef");
        this.addModel(Items.COOKED_BEEF, "cooked_beef");
        this.addModel(Items.CHICKEN, "chicken");
        this.addModel(Items.COOKED_CHICKEN, "cooked_chicken");
        this.addModel(Items.RAW_RABBIT, "rabbit");
        this.addModel(Items.COOKED_RABBIT, "cooked_rabbit");
        this.addModel(Items.MUTTON, "mutton");
        this.addModel(Items.COOKED_MUTTON, "cooked_mutton");
        this.addModel(Items.RABBIT_FOOT, "rabbit_foot");
        this.addModel(Items.RABBIT_HIDE, "rabbit_hide");
        this.addModel(Items.RABBIT_STEW, "rabbit_stew");
        this.addModel(Items.ROTTEN_FLESH, "rotten_flesh");
        this.addModel(Items.ENDER_PEARL, "ender_pearl");
        this.addModel(Items.BLAZE_ROD, "blaze_rod");
        this.addModel(Items.GHAST_TEAR, "ghast_tear");
        this.addModel(Items.GOLD_NUGGET, "gold_nugget");
        this.addModel(Items.NETHER_WART, "nether_wart");
        this.models.putMesh(Items.POTION, new class_4819(this));
        this.addModel(Items.GLASS_BOTTLE, "glass_bottle");
        this.addModel(Items.SPIDER_EYE, "spider_eye");
        this.addModel(Items.FERMENTED_SPIDER_EYE, "fermented_spider_eye");
        this.addModel(Items.BLAZE_POWDER, "blaze_powder");
        this.addModel(Items.MAGMA_CREAM, "magma_cream");
        this.addModel(Items.BREWING_STAND, "brewing_stand");
        this.addModel(Items.CAULDRON, "cauldron");
        this.addModel(Items.EYE_OF_ENDER, "ender_eye");
        this.addModel(Items.GLISTERING_MELON, "speckled_melon");
        this.models.putMesh(Items.SPAWN_EGG, new class_4820(this));
        this.addModel(Items.EXPERIENCE_BOTTLE, "experience_bottle");
        this.addModel(Items.FIRE_CHARGE, "fire_charge");
        this.addModel(Items.WRITABLE_BOOK, "writable_book");
        this.addModel(Items.EMERALD, "emerald");
        this.addModel(Items.ITEM_FRAME, "item_frame");
        this.addModel(Items.FLOWER_POT, "flower_pot");
        this.addModel(Items.CARROT, "carrot");
        this.addModel(Items.POTATO, "potato");
        this.addModel(Items.BAKED_POTATO, "baked_potato");
        this.addModel(Items.POISONOUS_POTATO, "poisonous_potato");
        this.addModel(Items.MAP, "map");
        this.addModel(Items.GOLDEN_CARROT, "golden_carrot");
        this.addModel(Items.SKULL, 0, "skull_skeleton");
        this.addModel(Items.SKULL, 1, "skull_wither");
        this.addModel(Items.SKULL, 2, "skull_zombie");
        this.addModel(Items.SKULL, 3, "skull_char");
        this.addModel(Items.SKULL, 4, "skull_creeper");
        this.addModel(Items.CARROT_ON_A_STICK, "carrot_on_a_stick");
        this.addModel(Items.NETHER_STAR, "nether_star");
        this.addModel(Items.PUMPKIN_PIE, "pumpkin_pie");
        this.addModel(Items.FIREWORK_CHARGE, "firework_charge");
        this.addModel(Items.COMPARATOR, "comparator");
        this.addModel(Items.NETHERBRICK, "netherbrick");
        this.addModel(Items.QUARTZ, "quartz");
        this.addModel(Items.MINECART_WITH_TNT, "tnt_minecart");
        this.addModel(Items.MINECART_WITH_HOPPER, "hopper_minecart");
        this.addModel(Items.ARMOR_STAND, "armor_stand");
        this.addModel(Items.IRON_HORSE_ARMOR, "iron_horse_armor");
        this.addModel(Items.GOLDEN_HORSE_ARMOR, "golden_horse_armor");
        this.addModel(Items.DIAMOND_HORSE_ARMOR, "diamond_horse_armor");
        this.addModel(Items.LEAD, "lead");
        this.addModel(Items.NAME_TAG, "name_tag");
        this.models.putMesh(Items.BANNER, new class_4821(this));
        this.addModel(Items.RECORD_13, "record_13");
        this.addModel(Items.RECORD_CAT, "record_cat");
        this.addModel(Items.RECORD_BLOCKS, "record_blocks");
        this.addModel(Items.RECORD_CHIRP, "record_chirp");
        this.addModel(Items.RECORD_FAR, "record_far");
        this.addModel(Items.RECORD_MALL, "record_mall");
        this.addModel(Items.RECORD_MELLOHI, "record_mellohi");
        this.addModel(Items.RECORD_STAL, "record_stal");
        this.addModel(Items.RECORD_STRAD, "record_strad");
        this.addModel(Items.RECORD_WARD, "record_ward");
        this.addModel(Items.RECORD_11, "record_11");
        this.addModel(Items.RECORD_WAIT, "record_wait");
        this.addModel(Items.PRISMARINE_SHARD, "prismarine_shard");
        this.addModel(Items.PRISMARINE_CRYSTALS, "prismarine_crystals");
        this.models.putMesh(Items.ENCHANTED_BOOK, new class_4822(this));
        this.models.putMesh(Items.FILLED_MAP, new class_4823(this));
        this.addModel(Blocks.COMMAND_BLOCK, "command_block");
        this.addModel(Items.FIREWORKS, "fireworks");
        this.addModel(Items.MINECART_WITH_COMMAND_BLOCK, "command_block_minecart");
        this.addModel(Blocks.BARRIER, "barrier");
        this.addModel(Blocks.SPAWNER, "mob_spawner");
        this.addModel(Items.WRITTEN_BOOK, "written_book");
        this.addModel(Blocks.BROWN_MUSHROOM_BLOCK, class_2195.ALL_INSIDE.method_8799(), "brown_mushroom_block");
        this.addModel(Blocks.RED_MUSHROOM_BLOCK, class_2195.ALL_INSIDE.method_8799(), "red_mushroom_block");
        this.addModel(Blocks.DRAGON_EGG, "dragon_egg");
    }

    @Override
    public void reload(ResourceManager var1) {
        this.models.reloadModels();
    }
}

