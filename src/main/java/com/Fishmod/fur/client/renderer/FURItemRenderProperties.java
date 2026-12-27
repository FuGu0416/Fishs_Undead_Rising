package com.Fishmod.fur.client.renderer;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public class FURItemRenderProperties implements IClientItemExtensions {
    /** Built on first use: items are set up before the client has models to bake. */
    private static FURItemstackRenderer renderer;

    @Override
    public BlockEntityWithoutLevelRenderer getCustomRenderer() {
        if (renderer == null) {
            renderer = new FURItemstackRenderer();
        }

        return renderer;
    }
}
