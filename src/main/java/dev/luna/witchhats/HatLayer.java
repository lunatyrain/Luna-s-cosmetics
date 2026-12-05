package dev.luna.witchhats;

import java.util.HashMap;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public final class HatLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final Identifier ATLAS = Identifier.fromNamespaceAndPath("witchhats", "textures/hat/atlas.png");
    private static final int FULL_BRIGHT = 0xF000F0;

    public HatLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, AvatarRenderState state, float yRot, float xRot) {
        HatData data = state.getData(WitchHatsClient.HAT);
        if (data == null || state.isInvisible) return;

        HatModel hat = data.hat();
        HatConfig.Look look = data.look();
        int overlay = LivingEntityRenderer.getOverlayCoords(state, 0.0F);
        Map<String, Matrix4f> bones = pose(hat, look, state.ageInTicks, state.walkAnimationSpeed);

        poseStack.pushPose();
        getParentModel().root().translateAndRotate(poseStack);
        getParentModel().head.translateAndRotate(poseStack);
        // from the neck pivot to the top of the head, then the player's adjustments
        // model space: -y is up, -x is your right, -z is forward
        poseStack.translate(-look.offsetX * 0.25F / 16.0F, -(8.0F + look.height * 0.25F) / 16.0F, -look.offsetZ * 0.25F / 16.0F);
        float scale = look.size / 100.0F;
        poseStack.scale(scale, scale, scale);

        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(ATLAS),
                (pose, buffer) -> draw(hat, look, bones, pose, buffer, light, overlay));
        poseStack.popPose();
    }

    /** Builds one matrix per bone, in hat space (pixels, y up, +z forward). */
    private static Map<String, Matrix4f> pose(HatModel hat, HatConfig.Look look, float age, float walk) {
        Map<String, Matrix4f> out = new HashMap<>();
        float move = Math.min(walk, 1.0F);
        // positive x rotation tips the top forwards, so tipping backwards is negative
        Matrix4f user = new Matrix4f()
                .rotateZ((float) Math.toRadians(look.lean))
                .rotateX((float) Math.toRadians(-look.tilt))
                .rotateY((float) Math.toRadians(look.turn));

        for (HatModel.Bone bone : hat.bones) { // parents are always listed before children
            float rx = bone.rot[0];
            float rz = bone.rot[2];
            if (look.sway && bone.sway > 0) {
                float t = age * (0.07F + 0.18F * move) + bone.phase;
                rx += (float) Math.sin(t) * bone.sway * (0.6F + 1.4F * move) - move * bone.sway * 1.5F;
                rz += (float) Math.cos(t * 0.73F) * bone.sway * 0.6F;
            }
            Matrix4f m = new Matrix4f(bone.parent == null ? user : out.get(bone.parent));
            m.translate(bone.pivot[0], bone.pivot[1], bone.pivot[2]);
            m.rotateZ((float) Math.toRadians(rz));
            m.rotateY((float) Math.toRadians(bone.rot[1]));
            m.rotateX((float) Math.toRadians(rx));
            if (look.sway && bone.flicker > 0) {
                float f = (float) (Math.sin(age * 0.9F + bone.phase) * 0.12 + Math.sin(age * 2.3F + bone.phase * 3) * 0.07);
                m.scale(1.0F - f * 0.5F, 1.0F + f, 1.0F - f * 0.5F);
            }
            m.translate(-bone.pivot[0], -bone.pivot[1], -bone.pivot[2]);
            out.put(bone.name, m);
        }
        return out;
    }

    private static void draw(HatModel hat, HatConfig.Look look, Map<String, Matrix4f> bones,
                             PoseStack.Pose pose, VertexConsumer buffer, int light, int overlay) {
        int felt = color(look.feltColor, hat.felt);
        boolean customBand = look.bandColor != 0;
        int band = color(look.bandColor, hat.band);
        // a patterned band (plaid) swaps to the plain cloth when recoloured
        float[] plainBand = customBand && !"band".equals(hat.bandMaterial) ? plainBandUv(hat) : null;

        for (HatModel.Cube cube : hat.cubes) {
            if (!cube.group.isEmpty() && look.hidden.contains(cube.group)) continue;
            Matrix4f m = bones.get(cube.bone);
            int tint = "felt".equals(cube.role) ? felt : "band".equals(cube.role) ? band : 0xFFFFFFFF;
            boolean glow = cube.glow && look.glow;

            for (Map.Entry<String, float[]> face : cube.uv.entrySet()) {
                float[] uv = "band".equals(cube.role) && plainBand != null ? plainBand : face.getValue();
                float[][] c = corners(face.getKey(), cube.lo, cube.hi);
                float[] n = normal(face.getKey());
                Vector3f dir = m.transformDirection(new Vector3f(n[0], n[1], n[2])).normalize();
                // hat space -> model space is a half turn about x
                float nx = glow ? 0 : dir.x, ny = glow ? -1 : -dir.y, nz = glow ? 0 : -dir.z;
                float[][] t = {{uv[0], uv[1]}, {uv[2], uv[1]}, {uv[2], uv[3]}, {uv[0], uv[3]}};

                for (int i = 0; i < 4; i++) {
                    Vector3f p = m.transformPosition(new Vector3f(c[i][0], c[i][1], c[i][2]));
                    buffer.addVertex(pose, p.x / 16.0F, -p.y / 16.0F, -p.z / 16.0F)
                            .setColor(tint)
                            .setUv(t[i][0] / HatModel.atlasSize, t[i][1] / HatModel.atlasSize)
                            .setOverlay(overlay)
                            .setLight(glow ? FULL_BRIGHT : light)
                            .setNormal(pose, nx, ny, nz);
                }
            }
        }
    }

    private static int color(int index, String original) {
        int rgb = index == 0 ? Integer.parseInt(original.substring(1), 16) : HatConfig.PALETTE[index];
        return 0xFF000000 | rgb;
    }

    /** Borrows the plain cloth texture from another hat's band. */
    private static float[] plainBandUv(HatModel current) {
        for (HatModel other : HatModel.ALL) {
            if (other == current || !"band".equals(other.bandMaterial)) continue;
            for (HatModel.Cube cube : other.cubes) {
                if ("band".equals(cube.role)) return cube.uv.values().iterator().next();
            }
        }
        return null;
    }

    /** Top-left, top-right, bottom-right, bottom-left as seen from outside the face. */
    private static float[][] corners(String face, float[] a, float[] b) {
        float x0 = a[0], y0 = a[1], z0 = a[2], x1 = b[0], y1 = b[1], z1 = b[2];
        return switch (face) {
            case "south" -> new float[][]{{x0, y1, z1}, {x1, y1, z1}, {x1, y0, z1}, {x0, y0, z1}};
            case "north" -> new float[][]{{x1, y1, z0}, {x0, y1, z0}, {x0, y0, z0}, {x1, y0, z0}};
            case "east" -> new float[][]{{x1, y1, z1}, {x1, y1, z0}, {x1, y0, z0}, {x1, y0, z1}};
            case "west" -> new float[][]{{x0, y1, z0}, {x0, y1, z1}, {x0, y0, z1}, {x0, y0, z0}};
            case "up" -> new float[][]{{x0, y1, z0}, {x1, y1, z0}, {x1, y1, z1}, {x0, y1, z1}};
            default -> new float[][]{{x0, y0, z1}, {x1, y0, z1}, {x1, y0, z0}, {x0, y0, z0}};
        };
    }

    private static float[] normal(String face) {
        return switch (face) {
            case "south" -> new float[]{0, 0, 1};
            case "north" -> new float[]{0, 0, -1};
            case "east" -> new float[]{1, 0, 0};
            case "west" -> new float[]{-1, 0, 0};
            case "up" -> new float[]{0, 1, 0};
            default -> new float[]{0, -1, 0};
        };
    }
}
