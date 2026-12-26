//#if old: the new versions have no such class, and this file is left out there
package io.github.loaflover.brollies.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.loaflover.brollies.UmbrellaItemBase;
import io.github.loaflover.brollies.client.UmbrellaModels;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Low priority number, so that this runs before the mods that draw items in a faster way of their own. */
@Mixin(value = ItemRenderer.class, priority = 900)
abstract class ItemRendererMixin {
    private static final int UMBRELLA_LIGHT = 12;

    /** Flat icon in menus, open umbrella in hands. */
    @ModifyVariable(
            method = "render(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/client/resources/model/BakedModel;)V",
            at = @At("HEAD"), argsOnly = true)
    private BakedModel brollies$openInHand(BakedModel model, ItemStack stack, ItemDisplayContext context) {
        return UmbrellaModels.forContext(model, stack, context);
    }

    /** The shroombrellas from the Nether give themselves as much light as the big ones on the ground do. */
    @ModifyVariable(
            method = "render(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/client/resources/model/BakedModel;)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int brollies$light(int light, ItemStack stack) {
        return stack.getItem() instanceof UmbrellaItemBase umbrella && umbrella.kind.isNether()
                ? LightTexture.pack(Math.max(UMBRELLA_LIGHT, LightTexture.block(light)), LightTexture.sky(light)) : light;
    }

    @Shadow
    public abstract void renderQuadList(PoseStack pose, VertexConsumer out, List<BakedQuad> quads, ItemStack stack, int light, int overlay);

    /** A glowing pattern is drawn as if it were in full light, and the rest of the umbrella as always. */
    @Inject(method = "renderQuadList", at = @At("HEAD"), cancellable = true, require = 0)
    private void brollies$glow(PoseStack pose, VertexConsumer out, List<BakedQuad> quads, ItemStack stack, int light, int overlay, CallbackInfo info) {
        if (light == LightTexture.FULL_BRIGHT || quads.isEmpty() || !UmbrellaModels.glows(stack)) return;
        List<BakedQuad> plain = new ArrayList<>();
        List<BakedQuad> front = new ArrayList<>();
        List<BakedQuad> back = new ArrayList<>();
        for (BakedQuad quad : quads) {
            (quad.getTintIndex() != UmbrellaModels.PATTERN_TINT ? plain : quad.getDirection().getAxisDirection() == Direction.AxisDirection.POSITIVE ? front : back).add(quad);
        }
        if (front.isEmpty() && back.isEmpty()) return;
        renderQuadList(pose, out, plain, stack, light, overlay);
        // The game darkens what faces away from its two lamps. So let every side of the pattern face right between them.
        Vector3f[] lamps = RenderSystemAccessor.brollies$lamps();
        Vector3f lit = lamps[0] == null || lamps[1] == null ? new Vector3f(0, 1, 0) : new Vector3f(lamps[0]).add(lamps[1]).normalize();
        pose.pushPose();
        pose.last().normal().set(lit, lit, lit);
        renderQuadList(pose, out, front, stack, LightTexture.FULL_BRIGHT, overlay);
        lit.negate();
        pose.last().normal().set(lit, lit, lit);
        renderQuadList(pose, out, back, stack, LightTexture.FULL_BRIGHT, overlay);
        pose.popPose();
        info.cancel();
    }
}
