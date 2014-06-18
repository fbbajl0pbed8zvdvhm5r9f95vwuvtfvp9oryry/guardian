package net.minecraft.world.gen.structure;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class OceanMonumentPieces__OceanMonument extends OceanMonumentPieces__OceanMonumentPiece {
    private OceanMonumentPieces__PieceDefinition source;
    private OceanMonumentPieces__PieceDefinition core;
    private ArrayList children = new ArrayList();

    public OceanMonumentPieces__OceanMonument() {
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public OceanMonumentPieces__OceanMonument(Random var1, int var2, int var3, Direction var4) {
        super(0);
        this.facing = var4;
        switch (this.facing) {
            case NORTH:
            case SOUTH:
                this.bounds = new StructureBox(var2, 39, var3, var2 + 58 - 1, 61, var3 + 58 - 1);
                break;
            default:
                this.bounds = new StructureBox(var2, 39, var3, var2 + 58 - 1, 61, var3 + 58 - 1);
        }

        ArrayList var5 = this.createPieceLayout(var1);
        this.source.claimed = true;
        this.children.add(new OceanMonumentPieces__MonumentEntry(this.facing, this.source));
        this.children.add(new OceanMonumentPieces__CoreRoom(this.facing, this.core, var1));
        ArrayList var6 = new ArrayList();
        var6.add(new OceanMonumentPieces__DoubleHeightWidthXRoomFitter(null));
        var6.add(new OceanMonumentPieces__DoubleHeightWidthZRoomFitter(null));
        var6.add(new OceanMonumentPieces__DoubleWidthZRoomFitter(null));
        var6.add(new OceanMonumentPieces__DoubleWidthXRoomFitter(null));
        var6.add(new OceanMonumentPieces__DoubleHeightRoomFitter(null));
        var6.add(new OceanMonumentPieces__SimpleTopRoomFitter(null));
        var6.add(new OceanMonumentPieces__SimpleRoomFitter(null));

        for (OceanMonumentPieces__PieceDefinition var8 : var5) {
            if (!var8.claimed && !var8.isSpecial()) {
                for (OceanMonumentPieces__RoomFitter var10 : var6) {
                    if (var10.fits(var8)) {
                        this.children.add(var10.create(this.facing, var8, var1));
                        break;
                    }
                }
            }
        }

        int var14 = this.bounds.minY;
        int var15 = this.transformX(9, 22);
        int var16 = this.transformZ(9, 22);

        for (OceanMonumentPieces__OceanMonumentPiece var11 : this.children) {
            var11.getBounds().move(var15, var14, var16);
        }

        StructureBox var18 = StructureBox.of(
            this.transformX(1, 1), this.transformY(1), this.transformZ(1, 1), this.transformX(23, 21), this.transformY(8), this.transformZ(23, 21)
        );
        StructureBox var19 = StructureBox.of(
            this.transformX(34, 1), this.transformY(1), this.transformZ(34, 1), this.transformX(56, 21), this.transformY(8), this.transformZ(56, 21)
        );
        StructureBox var12 = StructureBox.of(
            this.transformX(22, 22), this.transformY(13), this.transformZ(22, 22), this.transformX(35, 35), this.transformY(17), this.transformZ(35, 35)
        );
        int var13 = var1.nextInt();
        this.children.add(new OceanMonumentPieces__WingRoom(this.facing, var18, var13++));
        this.children.add(new OceanMonumentPieces__WingRoom(this.facing, var19, var13++));
        this.children.add(new OceanMonumentPieces__Penthouse(this.facing, var12));
    }

    private ArrayList createPieceLayout(Random var1) {
        OceanMonumentPieces__PieceDefinition[] var2 = new OceanMonumentPieces__PieceDefinition[75];

        for (int var3 = 0; var3 < 5; var3++) {
            for (int var4 = 0; var4 < 4; var4++) {
                byte var5 = 0;
                int var6 = getPieceIndex(var3, var5, var4);
                var2[var6] = new OceanMonumentPieces__PieceDefinition(var6);
            }
        }

        for (int var15 = 0; var15 < 5; var15++) {
            for (int var19 = 0; var19 < 4; var19++) {
                byte var23 = 1;
                int var27 = getPieceIndex(var15, var23, var19);
                var2[var27] = new OceanMonumentPieces__PieceDefinition(var27);
            }
        }

        for (int var16 = 1; var16 < 4; var16++) {
            for (int var20 = 0; var20 < 2; var20++) {
                byte var24 = 2;
                int var28 = getPieceIndex(var16, var24, var20);
                var2[var28] = new OceanMonumentPieces__PieceDefinition(var28);
            }
        }

        this.source = var2[SOURCE_INDEX];

        for (int var17 = 0; var17 < 5; var17++) {
            for (int var21 = 0; var21 < 5; var21++) {
                for (int var25 = 0; var25 < 3; var25++) {
                    int var29 = getPieceIndex(var17, var25, var21);
                    if (var2[var29] != null) {
                        for (Direction var10 : Direction.values()) {
                            int var11 = var17 + var10.getOffsetX();
                            int var12 = var25 + var10.getOffsetY();
                            int var13 = var21 + var10.getOffsetZ();
                            if (var11 >= 0 && var11 < 5 && var13 >= 0 && var13 < 5 && var12 >= 0 && var12 < 3) {
                                int var14 = getPieceIndex(var11, var12, var13);
                                if (var2[var14] != null) {
                                    if (var13 != var21) {
                                        var2[var29].updateConnection(var10.getOpposite(), var2[var14]);
                                    } else {
                                        var2[var29].updateConnection(var10, var2[var14]);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        OceanMonumentPieces__PieceDefinition var18;
        var2[TOP_CONNECT_INDEX].updateConnection(Direction.UP, var18 = new OceanMonumentPieces__PieceDefinition(1003));
        OceanMonumentPieces__PieceDefinition var22;
        var2[LEFT_CONNECT_INDEX].updateConnection(Direction.SOUTH, var22 = new OceanMonumentPieces__PieceDefinition(1001));
        OceanMonumentPieces__PieceDefinition var26;
        var2[RIGHT_CONNECT_INDEX].updateConnection(Direction.SOUTH, var26 = new OceanMonumentPieces__PieceDefinition(1002));
        var18.claimed = true;
        var22.claimed = true;
        var26.claimed = true;
        this.source.source = true;
        this.core = var2[getPieceIndex(var1.nextInt(4), 0, 2)];
        this.core.claimed = true;
        this.core.connections[Direction.EAST.getId()].claimed = true;
        this.core.connections[Direction.NORTH.getId()].claimed = true;
        this.core.connections[Direction.EAST.getId()].connections[Direction.NORTH.getId()].claimed = true;
        this.core.connections[Direction.UP.getId()].claimed = true;
        this.core.connections[Direction.EAST.getId()].connections[Direction.UP.getId()].claimed = true;
        this.core.connections[Direction.NORTH.getId()].connections[Direction.UP.getId()].claimed = true;
        this.core.connections[Direction.EAST.getId()].connections[Direction.NORTH.getId()].connections[Direction.UP.getId()].claimed = true;
        ArrayList var30 = new ArrayList();

        for (OceanMonumentPieces__PieceDefinition var37 : var2) {
            if (var37 != null) {
                var37.updateEntrances();
                var30.add(var37);
            }
        }

        var18.updateEntrances();
        Collections.shuffle(var30, var1);
        int var32 = 1;

        for (OceanMonumentPieces__PieceDefinition var36 : var30) {
            int var38 = 0;
            int var39 = 0;

            while (var38 < 2 && var39 < 5) {
                var39++;
                int var40 = var1.nextInt(6);
                if (var36.hasEntrance[var40]) {
                    int var41 = Direction.byId(var40).getOpposite().getId();
                    var36.hasEntrance[var40] = false;
                    var36.connections[var40].hasEntrance[var41] = false;
                    if (var36.findSource(var32++) && var36.connections[var40].findSource(var32++)) {
                        var38++;
                    } else {
                        var36.hasEntrance[var40] = true;
                        var36.connections[var40].hasEntrance[var41] = true;
                    }
                }
            }
        }

        var30.add(var18);
        var30.add(var22);
        var30.add(var26);
        return var30;
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        this.generateWing(false, 0, var1, var2, var3);
        this.generateWing(true, 33, var1, var2, var3);
        this.generateEntranceArch(var1, var2, var3);
        this.generateEntranceWall(var1, var2, var3);
        this.generateRoof(var1, var2, var3);
        this.generateLowerWall(var1, var2, var3);
        this.generateMiddleWall(var1, var2, var3);
        this.generateUpperWall(var1, var2, var3);

        for (int var4 = 0; var4 < 7; var4++) {
            int var5 = 0;

            while (var5 < 7) {
                if (var5 == 0 && var4 == 3) {
                    var5 = 6;
                }

                int var6 = var4 * 9;
                int var7 = var5 * 9;

                for (int var8 = 0; var8 < 4; var8++) {
                    for (int var9 = 0; var9 < 4; var9++) {
                        this.setBlockWithMetadata(var1, PRISMARINE, BASE_LIGHT, var6 + var8, 0, var7 + var9, var3);
                        this.fillColumnDown(var1, PRISMARINE, BASE_LIGHT, var6 + var8, -1, var7 + var9, var3);
                    }
                }

                if (var4 != 0 && var4 != 6) {
                    var5 += 6;
                } else {
                    var5++;
                }
            }
        }

        for (int var10 = 0; var10 < 5; var10++) {
            this.fillWithOutline(var1, var3, -1 - var10, 0 + var10 * 2, -1 - var10, -1 - var10, 23, 58 + var10, FILLER, 0, FILLER, 0, false);
            this.fillWithOutline(var1, var3, 58 + var10, 0 + var10 * 2, -1 - var10, 58 + var10, 23, 58 + var10, FILLER, 0, FILLER, 0, false);
            this.fillWithOutline(var1, var3, 0 - var10, 0 + var10 * 2, -1 - var10, 57 + var10, 23, -1 - var10, FILLER, 0, FILLER, 0, false);
            this.fillWithOutline(var1, var3, 0 - var10, 0 + var10 * 2, 58 + var10, 57 + var10, 23, 58 + var10, FILLER, 0, FILLER, 0, false);
        }

        for (OceanMonumentPieces__OceanMonumentPiece var12 : this.children) {
            if (var12.getBounds().intersects(var3)) {
                var12.postProcess(var1, var2, var3);
            }
        }

        return true;
    }

    private void generateWing(boolean var1, int var2, World var3, Random var4, StructureBox var5) {
        byte var6 = 24;
        if (this.intersects(var5, var2, 0, var2 + 23, 20)) {
            this.fillWithOutline(var3, var5, var2 + 0, 0, 0, var2 + 24, 0, 20, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var3, var5, var2 + 0, 1, 0, var2 + 24, 10, 20, FILLER, 0, FILLER, 0, false);

            for (int var7 = 0; var7 < 4; var7++) {
                this.fillWithOutline(var3, var5, var2 + var7, var7 + 1, var7, var2 + var7, var7 + 1, 20, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
                this.fillWithOutline(
                    var3, var5, var2 + var7 + 7, var7 + 5, var7 + 7, var2 + var7 + 7, var7 + 5, 20, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false
                );
                this.fillWithOutline(
                    var3, var5, var2 + 17 - var7, var7 + 5, var7 + 7, var2 + 17 - var7, var7 + 5, 20, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false
                );
                this.fillWithOutline(
                    var3, var5, var2 + 24 - var7, var7 + 1, var7, var2 + 24 - var7, var7 + 1, 20, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false
                );
                this.fillWithOutline(
                    var3, var5, var2 + var7 + 1, var7 + 1, var7, var2 + 23 - var7, var7 + 1, var7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false
                );
                this.fillWithOutline(
                    var3,
                    var5,
                    var2 + var7 + 8,
                    var7 + 5,
                    var7 + 7,
                    var2 + 16 - var7,
                    var7 + 5,
                    var7 + 7,
                    PRISMARINE,
                    BASE_LIGHT,
                    PRISMARINE,
                    BASE_LIGHT,
                    false
                );
            }

            this.fillWithOutline(var3, var5, var2 + 4, 4, 4, var2 + 6, 4, 20, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var3, var5, var2 + 7, 4, 4, var2 + 17, 4, 6, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var3, var5, var2 + 18, 4, 4, var2 + 20, 4, 20, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var3, var5, var2 + 11, 8, 11, var2 + 13, 8, 20, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.setBlockWithMetadata(var3, PRISMARINE, DOT_DECO_DATA, var2 + 12, 9, 12, var5);
            this.setBlockWithMetadata(var3, PRISMARINE, DOT_DECO_DATA, var2 + 12, 9, 15, var5);
            this.setBlockWithMetadata(var3, PRISMARINE, DOT_DECO_DATA, var2 + 12, 9, 18, var5);
            int var11 = var1 ? var2 + 19 : var2 + 5;
            int var8 = var1 ? var2 + 5 : var2 + 19;

            for (byte var9 = 20; var9 >= 5; var9 -= 3) {
                this.setBlockWithMetadata(var3, PRISMARINE, DOT_DECO_DATA, var11, 5, var9, var5);
            }

            for (byte var12 = 19; var12 >= 7; var12 -= 3) {
                this.setBlockWithMetadata(var3, PRISMARINE, DOT_DECO_DATA, var8, 5, var12, var5);
            }

            for (int var13 = 0; var13 < 4; var13++) {
                int var10 = var1 ? var2 + (24 - (17 - var13 * 3)) : var2 + 17 - var13 * 3;
                this.setBlockWithMetadata(var3, PRISMARINE, DOT_DECO_DATA, var10, 5, 5, var5);
            }

            this.setBlockWithMetadata(var3, PRISMARINE, DOT_DECO_DATA, var8, 5, 5, var5);
            this.fillWithOutline(var3, var5, var2 + 11, 1, 12, var2 + 13, 7, 12, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var3, var5, var2 + 12, 1, 11, var2 + 12, 7, 13, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
        }
    }

    private void generateEntranceArch(World var1, Random var2, StructureBox var3) {
        if (this.intersects(var3, 22, 5, 35, 17)) {
            this.fillWithOutline(var1, var3, 25, 0, 0, 32, 8, 20, FILLER, 0, FILLER, 0, false);

            for (int var4 = 0; var4 < 4; var4++) {
                this.fillWithOutline(var1, var3, 24, 2, 5 + var4 * 4, 24, 4, 5 + var4 * 4, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
                this.fillWithOutline(var1, var3, 22, 4, 5 + var4 * 4, 23, 4, 5 + var4 * 4, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
                this.setBlockWithMetadata(var1, PRISMARINE, BASE_LIGHT, 25, 5, 5 + var4 * 4, var3);
                this.setBlockWithMetadata(var1, PRISMARINE, BASE_LIGHT, 26, 6, 5 + var4 * 4, var3);
                this.setBlockWithMetadata(var1, LAMP, 0, 26, 5, 5 + var4 * 4, var3);
                this.fillWithOutline(var1, var3, 33, 2, 5 + var4 * 4, 33, 4, 5 + var4 * 4, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
                this.fillWithOutline(var1, var3, 34, 4, 5 + var4 * 4, 35, 4, 5 + var4 * 4, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
                this.setBlockWithMetadata(var1, PRISMARINE, BASE_LIGHT, 32, 5, 5 + var4 * 4, var3);
                this.setBlockWithMetadata(var1, PRISMARINE, BASE_LIGHT, 31, 6, 5 + var4 * 4, var3);
                this.setBlockWithMetadata(var1, LAMP, 0, 31, 5, 5 + var4 * 4, var3);
                this.fillWithOutline(var1, var3, 27, 6, 5 + var4 * 4, 30, 6, 5 + var4 * 4, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            }
        }
    }

    private void generateEntranceWall(World var1, Random var2, StructureBox var3) {
        if (this.intersects(var3, 15, 20, 42, 21)) {
            this.fillWithOutline(var1, var3, 15, 0, 21, 42, 0, 21, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 26, 1, 21, 31, 3, 21, FILLER, 0, FILLER, 0, false);
            this.fillWithOutline(var1, var3, 21, 12, 21, 36, 12, 21, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 17, 11, 21, 40, 11, 21, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 16, 10, 21, 41, 10, 21, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 15, 7, 21, 42, 9, 21, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 16, 6, 21, 41, 6, 21, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 17, 5, 21, 40, 5, 21, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 21, 4, 21, 36, 4, 21, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 22, 3, 21, 26, 3, 21, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 31, 3, 21, 35, 3, 21, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 23, 2, 21, 25, 2, 21, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 32, 2, 21, 34, 2, 21, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 28, 4, 20, 29, 4, 21, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
            this.setBlockWithMetadata(var1, PRISMARINE, BASE_LIGHT, 27, 3, 21, var3);
            this.setBlockWithMetadata(var1, PRISMARINE, BASE_LIGHT, 30, 3, 21, var3);
            this.setBlockWithMetadata(var1, PRISMARINE, BASE_LIGHT, 26, 2, 21, var3);
            this.setBlockWithMetadata(var1, PRISMARINE, BASE_LIGHT, 31, 2, 21, var3);
            this.setBlockWithMetadata(var1, PRISMARINE, BASE_LIGHT, 25, 1, 21, var3);
            this.setBlockWithMetadata(var1, PRISMARINE, BASE_LIGHT, 32, 1, 21, var3);

            for (int var4 = 0; var4 < 7; var4++) {
                this.setBlockWithMetadata(var1, PRISMARINE, BASE_BLACK, 28 - var4, 6 + var4, 21, var3);
                this.setBlockWithMetadata(var1, PRISMARINE, BASE_BLACK, 29 + var4, 6 + var4, 21, var3);
            }

            for (int var5 = 0; var5 < 4; var5++) {
                this.setBlockWithMetadata(var1, PRISMARINE, BASE_BLACK, 28 - var5, 9 + var5, 21, var3);
                this.setBlockWithMetadata(var1, PRISMARINE, BASE_BLACK, 29 + var5, 9 + var5, 21, var3);
            }

            this.setBlockWithMetadata(var1, PRISMARINE, BASE_BLACK, 28, 12, 21, var3);
            this.setBlockWithMetadata(var1, PRISMARINE, BASE_BLACK, 29, 12, 21, var3);

            for (int var6 = 0; var6 < 3; var6++) {
                this.setBlockWithMetadata(var1, PRISMARINE, BASE_BLACK, 22 - var6 * 2, 8, 21, var3);
                this.setBlockWithMetadata(var1, PRISMARINE, BASE_BLACK, 22 - var6 * 2, 9, 21, var3);
                this.setBlockWithMetadata(var1, PRISMARINE, BASE_BLACK, 35 + var6 * 2, 8, 21, var3);
                this.setBlockWithMetadata(var1, PRISMARINE, BASE_BLACK, 35 + var6 * 2, 9, 21, var3);
            }

            this.fillWithOutline(var1, var3, 15, 13, 21, 42, 15, 21, FILLER, 0, FILLER, 0, false);
            this.fillWithOutline(var1, var3, 15, 1, 21, 15, 6, 21, FILLER, 0, FILLER, 0, false);
            this.fillWithOutline(var1, var3, 16, 1, 21, 16, 5, 21, FILLER, 0, FILLER, 0, false);
            this.fillWithOutline(var1, var3, 17, 1, 21, 20, 4, 21, FILLER, 0, FILLER, 0, false);
            this.fillWithOutline(var1, var3, 21, 1, 21, 21, 3, 21, FILLER, 0, FILLER, 0, false);
            this.fillWithOutline(var1, var3, 22, 1, 21, 22, 2, 21, FILLER, 0, FILLER, 0, false);
            this.fillWithOutline(var1, var3, 23, 1, 21, 24, 1, 21, FILLER, 0, FILLER, 0, false);
            this.fillWithOutline(var1, var3, 42, 1, 21, 42, 6, 21, FILLER, 0, FILLER, 0, false);
            this.fillWithOutline(var1, var3, 41, 1, 21, 41, 5, 21, FILLER, 0, FILLER, 0, false);
            this.fillWithOutline(var1, var3, 37, 1, 21, 40, 4, 21, FILLER, 0, FILLER, 0, false);
            this.fillWithOutline(var1, var3, 36, 1, 21, 36, 3, 21, FILLER, 0, FILLER, 0, false);
            this.fillWithOutline(var1, var3, 35, 1, 21, 35, 2, 21, FILLER, 0, FILLER, 0, false);
            this.fillWithOutline(var1, var3, 33, 1, 21, 34, 1, 21, FILLER, 0, FILLER, 0, false);
        }
    }

    private void generateRoof(World var1, Random var2, StructureBox var3) {
        if (this.intersects(var3, 21, 21, 36, 36)) {
            this.fillWithOutline(var1, var3, 21, 0, 22, 36, 0, 36, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 21, 1, 22, 36, 23, 36, FILLER, 0, FILLER, 0, false);

            for (int var4 = 0; var4 < 4; var4++) {
                this.fillWithOutline(
                    var1, var3, 21 + var4, 13 + var4, 21 + var4, 36 - var4, 13 + var4, 21 + var4, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false
                );
                this.fillWithOutline(
                    var1, var3, 21 + var4, 13 + var4, 36 - var4, 36 - var4, 13 + var4, 36 - var4, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false
                );
                this.fillWithOutline(
                    var1, var3, 21 + var4, 13 + var4, 22 + var4, 21 + var4, 13 + var4, 35 - var4, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false
                );
                this.fillWithOutline(
                    var1, var3, 36 - var4, 13 + var4, 22 + var4, 36 - var4, 13 + var4, 35 - var4, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false
                );
            }

            this.fillWithOutline(var1, var3, 25, 16, 25, 32, 16, 32, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 25, 17, 25, 25, 19, 25, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 32, 17, 25, 32, 19, 25, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 25, 17, 32, 25, 19, 32, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 32, 17, 32, 32, 19, 32, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
            this.setBlockWithMetadata(var1, PRISMARINE, BASE_LIGHT, 26, 20, 26, var3);
            this.setBlockWithMetadata(var1, PRISMARINE, BASE_LIGHT, 27, 21, 27, var3);
            this.setBlockWithMetadata(var1, LAMP, 0, 27, 20, 27, var3);
            this.setBlockWithMetadata(var1, PRISMARINE, BASE_LIGHT, 26, 20, 31, var3);
            this.setBlockWithMetadata(var1, PRISMARINE, BASE_LIGHT, 27, 21, 30, var3);
            this.setBlockWithMetadata(var1, LAMP, 0, 27, 20, 30, var3);
            this.setBlockWithMetadata(var1, PRISMARINE, BASE_LIGHT, 31, 20, 31, var3);
            this.setBlockWithMetadata(var1, PRISMARINE, BASE_LIGHT, 30, 21, 30, var3);
            this.setBlockWithMetadata(var1, LAMP, 0, 30, 20, 30, var3);
            this.setBlockWithMetadata(var1, PRISMARINE, BASE_LIGHT, 31, 20, 26, var3);
            this.setBlockWithMetadata(var1, PRISMARINE, BASE_LIGHT, 30, 21, 27, var3);
            this.setBlockWithMetadata(var1, LAMP, 0, 30, 20, 27, var3);
            this.fillWithOutline(var1, var3, 28, 21, 27, 29, 21, 27, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 27, 21, 28, 27, 21, 29, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 28, 21, 30, 29, 21, 30, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 30, 21, 28, 30, 21, 29, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
        }
    }

    private void generateLowerWall(World var1, Random var2, StructureBox var3) {
        if (this.intersects(var3, 0, 21, 6, 58)) {
            this.fillWithOutline(var1, var3, 0, 0, 21, 6, 0, 57, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 0, 1, 21, 6, 7, 57, FILLER, 0, FILLER, 0, false);
            this.fillWithOutline(var1, var3, 4, 4, 21, 6, 4, 53, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);

            for (int var4 = 0; var4 < 4; var4++) {
                this.fillWithOutline(var1, var3, var4, var4 + 1, 21, var4, var4 + 1, 57 - var4, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
            }

            for (byte var5 = 23; var5 < 53; var5 += 3) {
                this.setBlockWithMetadata(var1, PRISMARINE, DOT_DECO_DATA, 5, 5, var5, var3);
            }

            this.setBlockWithMetadata(var1, PRISMARINE, DOT_DECO_DATA, 5, 5, 52, var3);

            for (int var6 = 0; var6 < 4; var6++) {
                this.fillWithOutline(var1, var3, var6, var6 + 1, 21, var6, var6 + 1, 57 - var6, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
            }

            this.fillWithOutline(var1, var3, 4, 1, 52, 6, 3, 52, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 5, 1, 51, 5, 3, 53, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
        }

        if (this.intersects(var3, 51, 21, 58, 58)) {
            this.fillWithOutline(var1, var3, 51, 0, 21, 57, 0, 57, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 51, 1, 21, 57, 7, 57, FILLER, 0, FILLER, 0, false);
            this.fillWithOutline(var1, var3, 51, 4, 21, 53, 4, 53, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);

            for (int var7 = 0; var7 < 4; var7++) {
                this.fillWithOutline(var1, var3, 57 - var7, var7 + 1, 21, 57 - var7, var7 + 1, 57 - var7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
            }

            for (byte var8 = 23; var8 < 53; var8 += 3) {
                this.setBlockWithMetadata(var1, PRISMARINE, DOT_DECO_DATA, 52, 5, var8, var3);
            }

            this.setBlockWithMetadata(var1, PRISMARINE, DOT_DECO_DATA, 52, 5, 52, var3);
            this.fillWithOutline(var1, var3, 51, 1, 52, 53, 3, 52, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 52, 1, 51, 52, 3, 53, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
        }

        if (this.intersects(var3, 0, 51, 57, 57)) {
            this.fillWithOutline(var1, var3, 7, 0, 51, 50, 0, 57, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 7, 1, 51, 50, 10, 57, FILLER, 0, FILLER, 0, false);

            for (int var9 = 0; var9 < 4; var9++) {
                this.fillWithOutline(
                    var1, var3, var9 + 1, var9 + 1, 57 - var9, 56 - var9, var9 + 1, 57 - var9, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false
                );
            }
        }
    }

    private void generateMiddleWall(World var1, Random var2, StructureBox var3) {
        if (this.intersects(var3, 7, 21, 13, 50)) {
            this.fillWithOutline(var1, var3, 7, 0, 21, 13, 0, 50, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 7, 1, 21, 13, 10, 50, FILLER, 0, FILLER, 0, false);
            this.fillWithOutline(var1, var3, 11, 8, 21, 13, 8, 53, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);

            for (int var4 = 0; var4 < 4; var4++) {
                this.fillWithOutline(var1, var3, var4 + 7, var4 + 5, 21, var4 + 7, var4 + 5, 54, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
            }

            for (byte var5 = 21; var5 <= 45; var5 += 3) {
                this.setBlockWithMetadata(var1, PRISMARINE, DOT_DECO_DATA, 12, 9, var5, var3);
            }
        }

        if (this.intersects(var3, 44, 21, 50, 54)) {
            this.fillWithOutline(var1, var3, 44, 0, 21, 50, 0, 50, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 44, 1, 21, 50, 10, 50, FILLER, 0, FILLER, 0, false);
            this.fillWithOutline(var1, var3, 44, 8, 21, 46, 8, 53, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);

            for (int var6 = 0; var6 < 4; var6++) {
                this.fillWithOutline(var1, var3, 50 - var6, var6 + 5, 21, 50 - var6, var6 + 5, 54, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
            }

            for (byte var7 = 21; var7 <= 45; var7 += 3) {
                this.setBlockWithMetadata(var1, PRISMARINE, DOT_DECO_DATA, 45, 9, var7, var3);
            }
        }

        if (this.intersects(var3, 8, 44, 49, 54)) {
            this.fillWithOutline(var1, var3, 14, 0, 44, 43, 0, 50, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 14, 1, 44, 43, 10, 50, FILLER, 0, FILLER, 0, false);

            for (byte var8 = 12; var8 <= 45; var8 += 3) {
                this.setBlockWithMetadata(var1, PRISMARINE, DOT_DECO_DATA, var8, 9, 45, var3);
                this.setBlockWithMetadata(var1, PRISMARINE, DOT_DECO_DATA, var8, 9, 52, var3);
                if (var8 == 12 || var8 == 18 || var8 == 24 || var8 == 33 || var8 == 39 || var8 == 45) {
                    this.setBlockWithMetadata(var1, PRISMARINE, DOT_DECO_DATA, var8, 9, 47, var3);
                    this.setBlockWithMetadata(var1, PRISMARINE, DOT_DECO_DATA, var8, 9, 50, var3);
                    this.setBlockWithMetadata(var1, PRISMARINE, DOT_DECO_DATA, var8, 10, 45, var3);
                    this.setBlockWithMetadata(var1, PRISMARINE, DOT_DECO_DATA, var8, 10, 46, var3);
                    this.setBlockWithMetadata(var1, PRISMARINE, DOT_DECO_DATA, var8, 10, 51, var3);
                    this.setBlockWithMetadata(var1, PRISMARINE, DOT_DECO_DATA, var8, 10, 52, var3);
                    this.setBlockWithMetadata(var1, PRISMARINE, DOT_DECO_DATA, var8, 11, 47, var3);
                    this.setBlockWithMetadata(var1, PRISMARINE, DOT_DECO_DATA, var8, 11, 50, var3);
                    this.setBlockWithMetadata(var1, PRISMARINE, DOT_DECO_DATA, var8, 12, 48, var3);
                    this.setBlockWithMetadata(var1, PRISMARINE, DOT_DECO_DATA, var8, 12, 49, var3);
                }
            }

            for (int var9 = 0; var9 < 3; var9++) {
                this.fillWithOutline(var1, var3, 8 + var9, 5 + var9, 54, 49 - var9, 5 + var9, 54, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            }

            this.fillWithOutline(var1, var3, 11, 8, 54, 46, 8, 54, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 14, 8, 44, 43, 8, 53, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
        }
    }

    private void generateUpperWall(World var1, Random var2, StructureBox var3) {
        if (this.intersects(var3, 14, 21, 20, 43)) {
            this.fillWithOutline(var1, var3, 14, 0, 21, 20, 0, 43, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 14, 1, 22, 20, 14, 43, FILLER, 0, FILLER, 0, false);
            this.fillWithOutline(var1, var3, 18, 12, 22, 20, 12, 39, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 18, 12, 21, 20, 12, 21, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);

            for (int var4 = 0; var4 < 4; var4++) {
                this.fillWithOutline(var1, var3, var4 + 14, var4 + 9, 21, var4 + 14, var4 + 9, 43 - var4, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
            }

            for (byte var5 = 23; var5 <= 39; var5 += 3) {
                this.setBlockWithMetadata(var1, PRISMARINE, DOT_DECO_DATA, 19, 13, var5, var3);
            }
        }

        if (this.intersects(var3, 37, 21, 43, 43)) {
            this.fillWithOutline(var1, var3, 37, 0, 21, 43, 0, 43, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 37, 1, 22, 43, 14, 43, FILLER, 0, FILLER, 0, false);
            this.fillWithOutline(var1, var3, 37, 12, 22, 39, 12, 39, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 37, 12, 21, 39, 12, 21, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);

            for (int var6 = 0; var6 < 4; var6++) {
                this.fillWithOutline(var1, var3, 43 - var6, var6 + 9, 21, 43 - var6, var6 + 9, 43 - var6, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
            }

            for (byte var7 = 23; var7 <= 39; var7 += 3) {
                this.setBlockWithMetadata(var1, PRISMARINE, DOT_DECO_DATA, 38, 13, var7, var3);
            }
        }

        if (this.intersects(var3, 15, 37, 42, 43)) {
            this.fillWithOutline(var1, var3, 21, 0, 37, 36, 0, 43, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            this.fillWithOutline(var1, var3, 21, 1, 37, 36, 14, 43, FILLER, 0, FILLER, 0, false);
            this.fillWithOutline(var1, var3, 21, 12, 37, 36, 12, 39, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);

            for (int var8 = 0; var8 < 4; var8++) {
                this.fillWithOutline(
                    var1, var3, 15 + var8, var8 + 9, 43 - var8, 42 - var8, var8 + 9, 43 - var8, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false
                );
            }

            for (byte var9 = 21; var9 <= 36; var9 += 3) {
                this.setBlockWithMetadata(var1, PRISMARINE, DOT_DECO_DATA, var9, 13, 38, var3);
            }
        }
    }
}

