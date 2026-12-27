package io.github.loaflover.brollies.mixin;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(StructureTemplatePool.class)
public interface TemplatePoolAccessor {
    @Accessor("templates")
    ObjectArrayList<StructurePoolElement> brollies$templates();

    @Accessor("rawTemplates")
    List<Pair<StructurePoolElement, Integer>> brollies$weights();

    @Mutable
    @Accessor("rawTemplates")
    void brollies$setWeights(List<Pair<StructurePoolElement, Integer>> weights);
}
