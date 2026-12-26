package io.github.loaflover.brollies.client;

import com.mojang.math.Transformation;
import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4fc;
import org.joml.Vector3fc;

/**
 * "brollies:glow_model" in the item files. Works like the game's own "minecraft:model", but draws the pattern of a
 * glowing umbrella as if it were in full light, and the rest of it as always.
 */
public final class GlowModel implements ItemModel {
    private final ItemModel plain;
    private final CuboidItemModelWrapper.Unbaked file;
    private final ItemQuads quads;
    private final Supplier<Vector3fc[]> extents;
    private final ModelRenderProperties properties;
    private final Matrix4fc transformation;

    private GlowModel(ItemModel plain, CuboidItemModelWrapper.Unbaked file, List<BakedQuad> quads, ModelRenderProperties properties, Matrix4fc transformation) {
        this.plain = plain;
        this.file = file;
        this.quads = ItemQuads.split(quads);
        Vector3fc[] corners = CuboidItemModelWrapper.computeExtents(quads);
        this.extents = () -> corners;
        this.properties = properties;
        this.transformation = transformation;
    }

    @Override
    public void update(ItemStackRenderState out, ItemStack stack, ItemModelResolver resolver, ItemDisplayContext context, ClientLevel level, ItemOwner owner, int seed) {
        if (!UmbrellaModels.glows(stack)) {
            plain.update(out, stack, resolver, context, level, owner, seed);
            return;
        }
        out.appendModelIdentityElement(this);
        ItemStackRenderState.LayerRenderState layer = out.newLayer();
        if (stack.hasFoil()) {
            layer.setFoilType(ItemStackRenderState.FoilType.STANDARD);
            out.setAnimated();
            out.appendModelIdentityElement(ItemStackRenderState.FoilType.STANDARD);
        }
        for (var source : file.tints()) {
            int tint = source.calculate(stack, level, owner == null ? null : owner.asLivingEntity());
            layer.tintLayers().add(tint);
            out.appendModelIdentityElement(tint);
        }
        layer.setExtents(extents);
        layer.setLocalTransform(transformation);
        properties.applyToLayer(layer, context);
        layer.setQuads(quads);
    }

    /** The game darkens what faces away from its two lamps. Those hang above, so every side of the pattern claims to face up. */
    private static BakedQuad lit(BakedQuad quad) {
        BakedQuad.MaterialInfo m = quad.materialInfo();
        if (m.tintIndex() != UmbrellaModels.PATTERN_TINT) return quad;
        return new BakedQuad(quad.position0(), quad.position1(), quad.position2(), quad.position3(), quad.packedUV0(), quad.packedUV1(), quad.packedUV2(),
                quad.packedUV3(), Direction.UP, new BakedQuad.MaterialInfo(m.sprite(), m.layer(), m.itemRenderType(), m.itemGlintRenderType(),
                m.itemGlintSpecialRenderType(), m.tintIndex(), m.shadeDirectionOverride(), 15));
    }

    public record Unbaked(CuboidItemModelWrapper.Unbaked file) implements ItemModel.Unbaked {
        public static final MapCodec<Unbaked> CODEC = CuboidItemModelWrapper.Unbaked.MAP_CODEC.xmap(Unbaked::new, Unbaked::file);

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }

        @Override
        public void resolveDependencies(Resolver resolver) {
            file.resolveDependencies(resolver);
        }

        @Override
        public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
            ModelBaker baker = context.blockModelBaker();
            ResolvedModel model = baker.getModel(file.model());
            TextureSlots textures = model.getTopTextureSlots();
            List<BakedQuad> quads = new ArrayList<>();
            for (BakedQuad quad : model.bakeTopGeometry(textures, baker, BlockModelRotation.IDENTITY).getAll()) quads.add(lit(quad));
            return new GlowModel(file.bake(context, transformation), file, quads, ModelRenderProperties.fromResolvedModel(baker, model, textures),
                    Transformation.compose(transformation, file.transformation()));
        }
    }
}
