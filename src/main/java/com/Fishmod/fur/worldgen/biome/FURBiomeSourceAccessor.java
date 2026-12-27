package com.Fishmod.fur.worldgen.biome;

import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;

import java.util.Set;

public interface FURBiomeSourceAccessor {
    /** Takes effect once per biome source, so pass every added biome in a single call. */
    void fur_expandBiomesWith(Set<Holder<Biome>> biomes);
}
