package com.Fishmod.fur.mixin;

import com.Fishmod.fur.worldgen.biome.FURMultiNoiseBiomeSourceAccessor;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MultiNoiseBiomeSource.class, priority = -69420)
public class MultiNoiseBiomeSourceMixin implements FURMultiNoiseBiomeSourceAccessor {

    @Unique
    private long fur_worldSeed;
    @Unique
    private ResourceKey<Level> fur_dimension;
    @Unique
    private Holder<Biome> fur_luminousHolder;
    @Unique
    private Holder<Biome> fur_carrionHollowHolder;

    // Jittered-grid / Voronoi-cell patch placement.
    // Each cell is 32 biome quarts (128 blocks) per side.
    // ~1 in 4 cells hosts a patch center (jittered within the cell).
    // Radius = 8 biome quarts = 32 blocks → 64-block diameter.
    // The biome patch must fully enclose the carved grotto (primary up to ~30 blocks
    // radius, satellite lobes up to ~32 blocks from center) so that vanilla biome
    // features (e.g. lush cave vegetation) cannot generate inside the carved space.
    @Unique
    private static final int  CELL_SIZE = 32;           // biome quarts per cell side
    @Unique
    private static final long RARITY    = 4L;           // 1 in 4 cells has a patch
    @Unique
    private static final int  RADIUS_SQ = 64;           // 8-quart radius = 32-block radius
    // Luminous Undergrove patches are 3x wider so its underground river has room to run. The cell is
    // scaled by the same factor, which keeps the biome's share of the world unchanged.
    @Unique
    private static final int  LUMINOUS_CELL_SIZE = 96;
    @Unique
    private static final int  LUMINOUS_RADIUS_SQ = 24 * 24;     // 24-quart radius = 96-block radius

    // Deep enough that the biome still covers its river (y=-50) under terrain up to about y=100;
    // with the usual 0.9 it stopped above the river wherever the surface was higher than about y=65.
    @Unique
    private static final float LUMINOUS_MAX_DEPTH = 1.2F;

    // Per-biome salts decorrelate the two patch grids from each other — without this,
    // Luminous Undergrove and Carrion Hollow would always host their patches in the exact
    // same cells (harmless since their climate zones don't overlap, but pointless coupling).
    @Unique
    private static final long LUMINOUS_SALT      = 0L;
    @Unique
    private static final long CARRION_HOLLOW_SALT = 0x9E3779B97F4A7C15L;

    @Inject(
        at = @At("HEAD"),
        method = "getNoiseBiome(IIILnet/minecraft/world/level/biome/Climate$Sampler;)Lnet/minecraft/core/Holder;",
        cancellable = true
    )
    private void fur_getNoiseBiome(int x, int y, int z, Climate.Sampler sampler, CallbackInfoReturnable<Holder<Biome>> cir) {
        if (fur_dimension != Level.OVERWORLD) return;

        // Sampling the climate doubles the cost of every biome lookup, so only do it inside a patch.
        boolean inLuminousPatch = fur_luminousHolder != null && isInPatch(fur_worldSeed, x, z, LUMINOUS_SALT, LUMINOUS_CELL_SIZE, LUMINOUS_RADIUS_SQ);
        boolean inCarrionPatch = fur_carrionHollowHolder != null && isInPatch(fur_worldSeed, x, z, CARRION_HOLLOW_SALT, CELL_SIZE, RADIUS_SQ);
        if (!inLuminousPatch && !inCarrionPatch) return;

        Climate.TargetPoint target = sampler.sample(x, y, z);
        float depth           = Climate.unquantizeCoord(target.depth());
        float temperature     = Climate.unquantizeCoord(target.temperature());
        float humidity        = Climate.unquantizeCoord(target.humidity());
        float continentalness = Climate.unquantizeCoord(target.continentalness());

        // Both zones start at the same depth and share the continentalness band; temperature
        // is what keeps them mutually exclusive (Luminous Undergrove: warm/humid,
        // Carrion Hollow: cold/dry), so a cell can never satisfy both at once.
        if (depth < 0.4F || depth > LUMINOUS_MAX_DEPTH) return;
        if (continentalness < -0.19F) return;
        // Low erosion below 0.9 is where the Deep Dark (and its Ancient Cities) generates; stay out of it.
        boolean aboveDeepDark = depth <= 0.9F;
        boolean luminousDepth = aboveDeepDark || Climate.unquantizeCoord(target.erosion()) >= -0.375F;

        if (inLuminousPatch && luminousDepth
                && temperature >= 0.2F && temperature <= 0.9F
                && humidity >= 0.1F) {
            cir.setReturnValue(fur_luminousHolder);
            return;
        }

        if (inCarrionPatch && aboveDeepDark
                && temperature >= -1.0F && temperature < 0.2F
                && humidity >= -1.0F && humidity < 0.1F) {
            cir.setReturnValue(fur_carrionHollowHolder);
        }
    }

    // Returns true if (x, z) falls within a patch of this salt's grid.
    // Checks the owning cell and all 8 neighbors so patches whose centers sit
    // near a cell boundary are never clipped.
    @Unique
    private static boolean isInPatch(long seed, int x, int z, long salt, int cellSize, int radiusSq) {
        seed ^= salt;
        int cellX = Math.floorDiv(x, cellSize);
        int cellZ = Math.floorDiv(z, cellSize);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int cx = cellX + dx;
                int cz = cellZ + dz;
                long h = mixHash(seed, cx, cz);
                // Skip cells that don't host a patch this world seed
                if (Long.remainderUnsigned(h, RARITY) != 0L) continue;
                // Jitter the patch center within the cell
                long jh = mixHash(h ^ 0xDEADBEEFCAFEBABEL, cx, cz);
                int px = cx * cellSize + (int) Math.floorMod(jh & 0xFFFFFFFFL, (long) cellSize);
                int pz = cz * cellSize + (int) Math.floorMod(jh >>> 32, (long) cellSize);
                if ((x - px) * (x - px) + (z - pz) * (z - pz) <= radiusSq) return true;
            }
        }
        return false;
    }

    @Unique
    private static long mixHash(long seed, int x, int z) {
        long v = seed ^ ((long) x * 6364136223846793005L) ^ ((long) z * 1442695040888963407L);
        v ^= v >>> 33;
        v *= 0xff51afd7ed558ccdL;
        v ^= v >>> 33;
        return v;
    }

    @Override
    public void fur_setWorldSeed(long seed) { this.fur_worldSeed = seed; }

    @Override
    public void fur_setDimension(ResourceKey<Level> dimension) { this.fur_dimension = dimension; }

    @Override
    public void fur_setLuminousHolder(Holder<Biome> holder) { this.fur_luminousHolder = holder; }

    @Override
    public Holder<Biome> fur_getLuminousHolder() { return this.fur_luminousHolder; }

    @Override
    public void fur_setCarrionHollowHolder(Holder<Biome> holder) { this.fur_carrionHollowHolder = holder; }

    @Override
    public Holder<Biome> fur_getCarrionHollowHolder() { return this.fur_carrionHollowHolder; }
}
