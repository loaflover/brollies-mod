package io.github.loaflover.brollies.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;

/** The game takes the colour of a model in a different way in each version. Here it is one number: alpha, red, green, blue. */
final class Tinted {
    private Tinted() {}

    static void draw(Model model, PoseStack pose, VertexConsumer out, int light, int overlay, int argb) {
        model.renderToBuffer(pose, out, light, overlay, (argb >> 16 & 0xFF) / 255F, (argb >> 8 & 0xFF) / 255F, (argb & 0xFF) / 255F, (argb >>> 24) / 255F);
    }

    static void draw(ModelPart part, PoseStack pose, VertexConsumer out, int light, int overlay, int argb) {
        part.render(pose, out, light, overlay, (argb >> 16 & 0xFF) / 255F, (argb >> 8 & 0xFF) / 255F, (argb & 0xFF) / 255F, (argb >>> 24) / 255F);
    }
}
