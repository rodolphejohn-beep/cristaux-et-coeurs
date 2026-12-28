package com.monmod.cristaux;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;

public class CoeurRenderer implements BlockEntityRenderer<CoeurBlockEntity> {
    private static final float P = 1.618F;
    private static final float[][] V = {
            {-1, P, 0}, {1, P, 0}, {-1, -P, 0}, {1, -P, 0}, {0, -1, P}, {0, 1, P},
            {0, -1, -P}, {0, 1, -P}, {P, 0, -1}, {P, 0, 1}, {-P, 0, -1}, {-P, 0, 1}};
    private static final int[][] ORB = {
            {0, 11, 5}, {0, 5, 1}, {0, 1, 7}, {0, 7, 10}, {0, 10, 11}, {1, 5, 9}, {5, 11, 4},
            {11, 10, 2}, {10, 7, 6}, {7, 1, 8}, {3, 9, 4}, {3, 4, 2}, {3, 2, 6}, {3, 6, 8},
            {3, 8, 9}, {4, 9, 5}, {2, 4, 11}, {6, 2, 10}, {8, 6, 7}, {9, 8, 1}};
    private static final float[][] O = {{1, 0, 0}, {0, 1, 0}, {0, 0, 1}, {-1, 0, 0}, {0, -1, 0}, {0, 0, -1}};
    private static final int[][] SHARD = {
            {0, 1, 2}, {2, 1, 3}, {3, 1, 5}, {5, 1, 0}, {2, 4, 0}, {3, 4, 2}, {5, 4, 3}, {0, 4, 5}};

    public CoeurRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(CoeurBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay) {
        if (be.getLevel() == null) return;
        float time = (be.getLevel().getGameTime() % 24000L) + partialTick;
        // decalage selon la position : les coeurs voisins ne bougent pas tous ensemble
        float phase = (be.getBlockPos().getX() * 7 + be.getBlockPos().getZ() * 13) % 20;
        String name = BuiltInRegistries.BLOCK.getKey(be.getBlockState().getBlock()).getPath();
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(
                ResourceLocation.fromNamespaceAndPath(Cristaux.MODID, "textures/block/" + name + ".png")));

        pose.pushPose();
        pose.translate(0.5, 0.52 + Math.sin((time + phase) * 0.08) * 0.08, 0.5);

        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(time * 1.5F));
        mesh(pose, vc, V, ORB, 0.12F, 0.12F, overlay);
        pose.popPose();

        for (int i = 0; i < 3; i++) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(-time * 3.0F + i * 120));
            pose.translate(0.36, Math.sin(time * 0.1 + i * 2.1) * 0.08, 0);
            mesh(pose, vc, O, SHARD, 0.045F, 0.1F, overlay);
            pose.popPose();
        }
        pose.popPose();
    }

    private static void mesh(PoseStack pose, VertexConsumer vc, float[][] points, int[][] faces,
                             float width, float height, int overlay) {
        Vector3f sun = new Vector3f(0.4F, 0.8F, 0.45F).normalize();
        for (int[] f : faces) {
            Vector3f n = new Vector3f();
            for (int i : f) n.add(points[i][0], points[i][1], points[i][2]);
            int shade = (int) (255 * (0.75F + 0.25F * n.normalize().dot(sun)));
            // le 3e sommet est repete pour former un quadrilatere
            for (int k = 0; k < 4; k++) {
                float[] p = points[f[Math.min(k, 2)]];
                vc.addVertex(pose.last().pose(), p[0] * width, p[1] * height, p[2] * width)
                        .setColor(shade, shade, shade, 255)
                        .setUv(k == 1 ? 1 : 0, k >= 2 ? 1 : 0)
                        .setOverlay(overlay)
                        .setLight(LightTexture.FULL_BRIGHT)
                        .setNormal(pose.last(), 0, 1, 0);
            }
        }
    }
}
