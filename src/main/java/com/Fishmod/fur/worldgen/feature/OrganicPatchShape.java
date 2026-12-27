package com.Fishmod.fur.worldgen.feature;

import net.minecraft.util.RandomSource;

/** Irregular round outline shared by the mat patches and small pools: 8 angular sectors with perturbed radii. */
final class OrganicPatchShape {

    private OrganicPatchShape() {}

    /**
     * Effective patch radius in the direction of every cell of a {@code (2 * radius + 1)} square grid,
     * indexed {@code [dx + radius][dz + radius]}. A cell is inside the patch when its distance from the
     * centre does not exceed this value.
     *
     * @param spread total width of the random variation, so each sector is {@code radius +- spread / 2}
     */
    static float[][] effectiveRadii(RandomSource random, int radius, float spread) {
        float[] sectorR = new float[8];
        for (int i = 0; i < 8; i++) {
            sectorR[i] = radius + (random.nextFloat() - 0.5f) * spread;
        }

        int side = 2 * radius + 1;
        float[][] effR = new float[side][side];
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double normAngle = (Math.atan2(dz, dx) / Math.PI + 1.0) * 4.0;   // 0 .. 8
                int    s0        = (int) normAngle & 7;
                int    s1        = (s0 + 1) & 7;
                double t         = normAngle - Math.floor(normAngle);
                effR[dx + radius][dz + radius] = (float) (sectorR[s0] * (1.0 - t) + sectorR[s1] * t);
            }
        }
        return effR;
    }
}
