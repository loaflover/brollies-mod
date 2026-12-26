//#if old: the new versions have no such class, and this file is left out there
package io.github.loaflover.brollies.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Where the two lamps are that the game shades items with. */
@Mixin(RenderSystem.class)
public interface RenderSystemAccessor {
    @Accessor("shaderLightDirections")
    static Vector3f[] brollies$lamps() {
        throw new AssertionError();
    }
}
