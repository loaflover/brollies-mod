package io.github.loaflover.brollies;

import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Things every loader needs: the mod id and a logger. */
public final class Brollies {
    public static final String ID = "brollies";
    public static final Logger LOG = LoggerFactory.getLogger("Brollies");

    private Brollies() {}

    public static ResourceLocation id(String path) {
        // tryBuild is the one factory that exists in both 1.20.1 and 1.21.1.
        return ResourceLocation.tryBuild(ID, path);
    }
}
