package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.client.class_1556;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class DoorBlock extends Block {
    private static final String[] field_5543 = new String[]{"doorWood_lower", "doorWood_upper", "doorIron_lower", "doorIron_upper"};
    private final int field_5544;
    @Environment(EnvType.CLIENT)
    private Texture[] field_5545;

    protected DoorBlock(int var1, Material var2) {
        super(var1, var2);
        if (var2 == Material.IRON) {
            this.field_5544 = 2;
        } else {
            this.field_5544 = 0;
        }

        float var3 = 0.5F;
        float var4 = 1.0F;
        this.setBoundingBox(0.5F - var3, 0.0F, 0.5F - var3, 0.5F + var3, var4, 0.5F + var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        return this.field_5545[this.field_5544];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture method_4794(BlockView var1, int var2, int var3, int var4, int var5) {
        if (var5 != 1 && var5 != 0) {
            int var6 = this.method_304(var1, var2, var3, var4);
            int var7 = var6 & 3;
            boolean var8 = (var6 & 4) != 0;
            boolean var9 = false;
            boolean var10 = (var6 & 8) != 0;
            if (var8) {
                if (var7 == 0 && var5 == 2) {
                    var9 = !var9;
                } else if (var7 == 1 && var5 == 5) {
                    var9 = !var9;
                } else if (var7 == 2 && var5 == 3) {
                    var9 = !var9;
                } else if (var7 == 3 && var5 == 4) {
                    var9 = !var9;
                }
            } else {
                if (var7 == 0 && var5 == 5) {
                    var9 = !var9;
                } else if (var7 == 1 && var5 == 3) {
                    var9 = !var9;
                } else if (var7 == 2 && var5 == 4) {
                    var9 = !var9;
                } else if (var7 == 3 && var5 == 2) {
                    var9 = !var9;
                }

                if ((var6 & 16) != 0) {
                    var9 = !var9;
                }
            }

            return this.field_5545[this.field_5544 + (var9 ? field_5543.length : 0) + (var10 ? 1 : 0)];
        } else {
            return this.field_5545[this.field_5544];
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_5545 = new Texture[field_5543.length * 2];

        for (int var2 = 0; var2 < field_5543.length; var2++) {
            this.field_5545[var2] = var1.registerTexture(field_5543[var2]);
            this.field_5545[var2 + field_5543.length] = new class_1556(this.field_5545[var2], true, false);
        }
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean method_446(BlockView var1, int var2, int var3, int var4) {
        int var5 = this.method_304(var1, var2, var3, var4);
        return (var5 & 4) != 0;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getBlockType() {
        return 7;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getRenderBoundingBox(World var1, int var2, int var3, int var4) {
        this.onRender(var1, var2, var3, var4);
        return super.getRenderBoundingBox(var1, var2, var3, var4);
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        this.onRender(var1, var2, var3, var4);
        return super.getBoundingBox(var1, var2, var3, var4);
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        this.setBoundingBoxWithData(this.method_304(var1, var2, var3, var4));
    }

    public int method_305(BlockView var1, int var2, int var3, int var4) {
        return this.method_304(var1, var2, var3, var4) & 3;
    }

    public boolean method_303(BlockView var1, int var2, int var3, int var4) {
        return (this.method_304(var1, var2, var3, var4) & 4) != 0;
    }

    private void setBoundingBoxWithData(int var1) {
        float var2 = 0.1875F;
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F);
        int var3 = var1 & 3;
        boolean var4 = (var1 & 4) != 0;
        boolean var5 = (var1 & 16) != 0;
        if (var3 == 0) {
            if (var4) {
                if (!var5) {
                    this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var2);
                } else {
                    this.setBoundingBox(0.0F, 0.0F, 1.0F - var2, 1.0F, 1.0F, 1.0F);
                }
            } else {
                this.setBoundingBox(0.0F, 0.0F, 0.0F, var2, 1.0F, 1.0F);
            }
        } else if (var3 == 1) {
            if (var4) {
                if (!var5) {
                    this.setBoundingBox(1.0F - var2, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                } else {
                    this.setBoundingBox(0.0F, 0.0F, 0.0F, var2, 1.0F, 1.0F);
                }
            } else {
                this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var2);
            }
        } else if (var3 == 2) {
            if (var4) {
                if (!var5) {
                    this.setBoundingBox(0.0F, 0.0F, 1.0F - var2, 1.0F, 1.0F, 1.0F);
                } else {
                    this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var2);
                }
            } else {
                this.setBoundingBox(1.0F - var2, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
            }
        } else if (var3 == 3) {
            if (var4) {
                if (!var5) {
                    this.setBoundingBox(0.0F, 0.0F, 0.0F, var2, 1.0F, 1.0F);
                } else {
                    this.setBoundingBox(1.0F - var2, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                }
            } else {
                this.setBoundingBox(0.0F, 0.0F, 1.0F - var2, 1.0F, 1.0F, 1.0F);
            }
        }
    }

    @Override
    public void onBlockBreakStart(World var1, int var2, int var3, int var4, PlayerEntity var5) {
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (this.material == Material.IRON) {
            return true;
        }

        int var10 = this.method_304(var1, var2, var3, var4);
        int var11 = var10 & 7;
        var11 ^= 4;
        if ((var10 & 8) == 0) {
            var1.method_4718(var2, var3, var4, var11, 2);
            var1.onRenderRegionUpdate(var2, var3, var4, var2, var3, var4);
        } else {
            var1.method_4718(var2, var3 - 1, var4, var11, 2);
            var1.onRenderRegionUpdate(var2, var3 - 1, var4, var2, var3, var4);
        }

        var1.dispatchEvent(var5, 1003, var2, var3, var4, 0);
        return true;
    }

    public void method_302(World var1, int var2, int var3, int var4, boolean var5) {
        int var6 = this.method_304(var1, var2, var3, var4);
        boolean var7 = (var6 & 4) != 0;
        if (var7 != var5) {
            int var8 = var6 & 7;
            var8 ^= 4;
            if ((var6 & 8) == 0) {
                var1.method_4718(var2, var3, var4, var8, 2);
                var1.onRenderRegionUpdate(var2, var3, var4, var2, var3, var4);
            } else {
                var1.method_4718(var2, var3 - 1, var4, var8, 2);
                var1.onRenderRegionUpdate(var2, var3 - 1, var4, var2, var3, var4);
            }

            var1.dispatchEvent(null, 1003, var2, var3, var4, 0);
        }
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        int var6 = var1.getBlockData(var2, var3, var4);
        if ((var6 & 8) == 0) {
            boolean var7 = false;
            if (var1.getBlock(var2, var3 + 1, var4) != this.id) {
                var1.method_4722(var2, var3, var4);
                var7 = true;
            }

            if (!var1.isTopSolid(var2, var3 - 1, var4)) {
                var1.method_4722(var2, var3, var4);
                var7 = true;
                if (var1.getBlock(var2, var3 + 1, var4) == this.id) {
                    var1.method_4722(var2, var3 + 1, var4);
                }
            }

            if (var7) {
                if (!var1.isClient) {
                    this.canStayPlaced(var1, var2, var3, var4, var6, 0);
                }
            } else {
                boolean var8 = var1.isAnyFacePowered(var2, var3, var4) || var1.isAnyFacePowered(var2, var3 + 1, var4);
                if ((var8 || var5 > 0 && Block.BLOCKS[var5].emitsRedstonePower()) && var5 != this.id) {
                    this.method_302(var1, var2, var3, var4, var8);
                }
            }
        } else {
            if (var1.getBlock(var2, var3 - 1, var4) != this.id) {
                var1.method_4722(var2, var3, var4);
            }

            if (var5 > 0 && var5 != this.id) {
                this.onNeighborUpdate(var1, var2, var3 - 1, var4, var5);
            }
        }
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        if ((var1 & 8) != 0) {
            return 0;
        } else {
            return this.material == Material.IRON ? Item.IRON_DOOR.id : Item.WOODEN_DOOR.id;
        }
    }

    @Override
    public BlockHitResult method_414(World var1, int var2, int var3, int var4, Vec3d var5, Vec3d var6) {
        this.onRender(var1, var2, var3, var4);
        return super.method_414(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        return var3 >= 255
            ? false
            : var1.isTopSolid(var2, var3 - 1, var4) && super.canPlaceBlockAt(var1, var2, var3, var4) && super.canPlaceBlockAt(var1, var2, var3 + 1, var4);
    }

    @Override
    public int getPistonInteractionType() {
        return 1;
    }

    public int method_304(BlockView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        boolean var6 = (var5 & 8) != 0;
        int var7;
        int var8;
        if (var6) {
            var7 = var1.getBlockData(var2, var3 - 1, var4);
            var8 = var5;
        } else {
            var7 = var5;
            var8 = var1.getBlockData(var2, var3 + 1, var4);
        }

        boolean var9 = (var8 & 1) != 0;
        return var7 & 7 | (var6 ? 8 : 0) | (var9 ? 16 : 0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_407(World var1, int var2, int var3, int var4) {
        return this.material == Material.IRON ? Item.IRON_DOOR.id : Item.WOODEN_DOOR.id;
    }

    @Override
    public void method_412(World var1, int var2, int var3, int var4, int var5, PlayerEntity var6) {
        if (var6.abilities.creativeMode && (var5 & 8) != 0 && var1.getBlock(var2, var3 - 1, var4) == this.id) {
            var1.method_4722(var2, var3 - 1, var4);
        }
    }
}

