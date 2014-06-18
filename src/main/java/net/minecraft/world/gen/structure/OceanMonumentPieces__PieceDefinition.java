package net.minecraft.world.gen.structure;

import net.minecraft.util.math.Direction;

class OceanMonumentPieces__PieceDefinition {
    int index;
    OceanMonumentPieces__PieceDefinition[] connections = new OceanMonumentPieces__PieceDefinition[6];
    boolean[] hasEntrance = new boolean[6];
    boolean claimed;
    boolean source;
    int scanIndex;

    public OceanMonumentPieces__PieceDefinition(int var1) {
        this.index = var1;
    }

    public void updateConnection(Direction var1, OceanMonumentPieces__PieceDefinition var2) {
        this.connections[var1.getId()] = var2;
        var2.connections[var1.getOpposite().getId()] = this;
    }

    public void updateEntrances() {
        for (int var1 = 0; var1 < 6; var1++) {
            this.hasEntrance[var1] = this.connections[var1] != null;
        }
    }

    public boolean findSource(int var1) {
        if (this.source) {
            return true;
        }

        this.scanIndex = var1;

        for (int var2 = 0; var2 < 6; var2++) {
            if (this.connections[var2] != null && this.hasEntrance[var2] && this.connections[var2].scanIndex != var1 && this.connections[var2].findSource(var1)
                )
             {
                return true;
            }
        }

        return false;
    }

    public boolean isSpecial() {
        return this.index >= 75;
    }

    public int countEntrances() {
        int var1 = 0;

        for (int var2 = 0; var2 < 6; var2++) {
            if (this.hasEntrance[var2]) {
                var1++;
            }
        }

        return var1;
    }
}

