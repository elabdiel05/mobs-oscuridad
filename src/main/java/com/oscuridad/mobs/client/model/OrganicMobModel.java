package com.oscuridad.mobs.client.model;

import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;

public class OrganicMobModel<T extends LivingEntityRenderState> extends EntityModel<T> {
    private final int variant;
    private final List<ModelPart> animLeft = new ArrayList<>();
    private final List<ModelPart> animRight = new ArrayList<>();
    private final List<ModelPart> pulseParts = new ArrayList<>();
    private ModelPart armL, armR, headPart;

    public OrganicMobModel(ModelPart root, int variant) {
        super(root);
        this.variant = variant;
        if (root.hasChild("arm_l")) this.armL = root.getChild("arm_l");
        if (root.hasChild("arm_r")) this.armR = root.getChild("arm_r");
        if (root.hasChild("head")) this.headPart = root.getChild("head");

        String[] leftNames = {"arm_l", "leg_l", "mand_l", "tent_a0", "tent_a1", "tent_b0", "tent_b1", "tend_a", "tend_c", "leg0", "leg2", "leg4", "claw_a"};
        String[] rightNames = {"arm_r", "leg_r", "mand_r", "tent_a2", "tent_a3", "tent_b2", "tent_b3", "tend_b", "tend_d", "leg1", "leg3", "leg5", "claw_b"};
        String[] pulseNames = {"ring_a", "ring_b", "ring_c", "valve_a", "valve_b", "seg1", "seg2", "seg3", "seg4", "seg5", "cereb"};

        for (String n : leftNames) if (root.hasChild(n)) animLeft.add(root.getChild(n));
        for (String n : rightNames) if (root.hasChild(n)) animRight.add(root.getChild(n));
        for (String n : pulseNames) if (root.hasChild(n)) pulseParts.add(root.getChild(n));
    }

    public static TexturedModelData createTexturedModelData(int variant) {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();

        switch (variant) {
            case 0 -> { // ABYSSAL WARDEN (pivotes en hombros y caderas para animación real)
                root.addChild("body", ModelPartBuilder.create().uv(0, 16).cuboid(-6.0f, -26.0f, -3.0f, 12.0f, 14.0f, 6.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("head", ModelPartBuilder.create()
                        .uv(0, 0).cuboid(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f)
                        .uv(32, 0).cuboid(-6.0f, -12.0f, -1.0f, 2.0f, 5.0f, 2.0f)
                        .uv(40, 0).cuboid(4.0f, -12.0f, -1.0f, 2.0f, 5.0f, 2.0f), ModelTransform.pivot(0.0f, -2.0f, 0.0f));
                root.addChild("spike_l", ModelPartBuilder.create().uv(0, 52).cuboid(-8.0f, -29.0f, -2.0f, 4.0f, 4.0f, 4.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("spike_r", ModelPartBuilder.create().uv(16, 52).cuboid(4.0f, -29.0f, -2.0f, 4.0f, 4.0f, 4.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("arm_l", ModelPartBuilder.create().uv(36, 16).cuboid(-4.0f, -1.0f, -2.0f, 4.0f, 14.0f, 4.0f), ModelTransform.pivot(-6.0f, 0.0f, 0.0f));
                root.addChild("arm_r", ModelPartBuilder.create().uv(36, 34).cuboid(0.0f, -1.0f, -2.0f, 4.0f, 14.0f, 4.0f), ModelTransform.pivot(6.0f, 0.0f, 0.0f));
                root.addChild("leg_l", ModelPartBuilder.create().uv(0, 36).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f), ModelTransform.pivot(-3.0f, 12.0f, 0.0f));
                root.addChild("leg_r", ModelPartBuilder.create().uv(16, 36).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f), ModelTransform.pivot(3.0f, 12.0f, 0.0f));
            }
            case 1 -> { // SONIC LARVA
                root.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-3.0f, -6.0f, -11.0f, 6.0f, 6.0f, 6.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("mand_l", ModelPartBuilder.create().uv(24, 0).cuboid(-3.0f, -2.0f, -15.0f, 2.0f, 1.0f, 4.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("mand_r", ModelPartBuilder.create().uv(36, 0).cuboid(1.0f, -2.0f, -15.0f, 2.0f, 1.0f, 4.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("seg1", ModelPartBuilder.create().uv(0, 12).cuboid(-2.5f, -5.0f, -5.0f, 5.0f, 5.0f, 5.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("seg2", ModelPartBuilder.create().uv(20, 12).cuboid(-2.5f, -5.0f, 0.0f, 5.0f, 5.0f, 5.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("seg3", ModelPartBuilder.create().uv(40, 12).cuboid(-2.5f, -5.0f, 5.0f, 5.0f, 5.0f, 5.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("seg4", ModelPartBuilder.create().uv(0, 22).cuboid(-2.0f, -4.0f, 10.0f, 4.0f, 4.0f, 4.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("seg5", ModelPartBuilder.create().uv(16, 22).cuboid(-2.0f, -4.0f, 14.0f, 4.0f, 4.0f, 4.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("tail", ModelPartBuilder.create().uv(32, 22).cuboid(-1.5f, -3.0f, 18.0f, 3.0f, 3.0f, 6.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
            }
            case 2 -> { // ARTERY (tubo orgánico continuo bien alineado en el eje Z)
                root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0f, -4.0f, -8.0f, 8.0f, 16.0f, 8.0f), ModelTransform.of(0.0f, 20.0f, 0.0f, 1.5708f, 0.0f, 0.0f));
                root.addChild("body2", ModelPartBuilder.create().uv(32, 0).cuboid(-4.0f, -8.0f, 8.0f, 8.0f, 8.0f, 8.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("ring_a", ModelPartBuilder.create().uv(0, 24).cuboid(-5.0f, -9.0f, -6.0f, 10.0f, 2.0f, 10.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("ring_b", ModelPartBuilder.create().uv(0, 36).cuboid(-5.0f, -9.0f, 2.0f, 10.0f, 2.0f, 10.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("valve_a", ModelPartBuilder.create().uv(40, 24).cuboid(-3.0f, -7.0f, -14.0f, 6.0f, 6.0f, 6.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("valve_b", ModelPartBuilder.create().uv(40, 36).cuboid(-3.0f, -7.0f, 16.0f, 6.0f, 6.0f, 6.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
            }
            case 3 -> { // ABYSSAL BRAIN (lóbulos redondeados, cerebelo atrás y tentáculos largos colgando)
                root.addChild("brain", ModelPartBuilder.create().uv(0, 0).cuboid(-6.0f, -19.0f, -7.0f, 12.0f, 10.0f, 14.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("cereb", ModelPartBuilder.create().uv(0, 24).cuboid(-4.0f, -13.0f, 4.0f, 8.0f, 6.0f, 8.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("stem", ModelPartBuilder.create().uv(0, 38).cuboid(-2.0f, -9.0f, -2.0f, 4.0f, 6.0f, 4.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                float[][] tPos = {{-5, -5}, {-5, 3}, {3, -5}, {3, 3}};
                for (int i = 0; i < 4; i++) {
                    root.addChild("tent_a" + i, ModelPartBuilder.create().uv(32 + 8 * i, 24).cuboid(-1.0f, 0.0f, -1.0f, 2.0f, 10.0f, 2.0f), ModelTransform.pivot(tPos[i][0] + 1.0f, 14.0f, tPos[i][1] + 1.0f));
                    root.addChild("tent_b" + i, ModelPartBuilder.create().uv(32 + 8 * i, 36).cuboid(-1.0f, 0.0f, -1.0f, 2.0f, 10.0f, 2.0f), ModelTransform.pivot(tPos[i][0] * 0.5f, 15.0f, tPos[i][1] * 0.5f));
                }
            }
            case 4 -> { // ABYSSAL WATCHER
                root.addChild("eye", ModelPartBuilder.create().uv(0, 0).cuboid(-6.0f, -18.0f, -6.0f, 12.0f, 12.0f, 12.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("nerve", ModelPartBuilder.create().uv(0, 24).cuboid(-2.0f, -14.0f, 6.0f, 4.0f, 4.0f, 10.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("tend_a", ModelPartBuilder.create().uv(28, 24).cuboid(-5.0f, -16.0f, 6.0f, 2.0f, 2.0f, 8.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("tend_b", ModelPartBuilder.create().uv(28, 34).cuboid(3.0f, -16.0f, 6.0f, 2.0f, 2.0f, 8.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("tend_c", ModelPartBuilder.create().uv(0, 38).cuboid(-5.0f, -10.0f, 6.0f, 2.0f, 2.0f, 8.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("tend_d", ModelPartBuilder.create().uv(20, 38).cuboid(3.0f, -10.0f, 6.0f, 2.0f, 2.0f, 8.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
            }
            default -> { // BONE CARAPACE (cuerpo elevado y patas con pivote en el caparazón para caminar claro)
                root.addChild("shell", ModelPartBuilder.create().uv(0, 0).cuboid(-7.0f, -13.0f, -8.0f, 14.0f, 6.0f, 16.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("head", ModelPartBuilder.create().uv(0, 22).cuboid(-3.0f, -11.0f, -13.0f, 6.0f, 5.0f, 6.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("claw_a", ModelPartBuilder.create().uv(24, 22).cuboid(-7.0f, -9.0f, -17.0f, 3.0f, 3.0f, 9.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("claw_b", ModelPartBuilder.create().uv(0, 34).cuboid(4.0f, -9.0f, -17.0f, 3.0f, 3.0f, 9.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("spike_a", ModelPartBuilder.create().uv(48, 34).cuboid(-4.0f, -17.0f, -2.0f, 2.0f, 4.0f, 2.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("spike_b", ModelPartBuilder.create().uv(56, 34).cuboid(2.0f, -17.0f, 2.0f, 2.0f, 4.0f, 2.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                float[][] legs = {{-8, -5}, {8, -5}, {-8, 0}, {8, 0}, {-8, 5}, {8, 5}};
                for (int i = 0; i < 6; i++) {
                    float dir = (i % 2 == 0) ? -0.35f : 0.35f;
                    root.addChild("leg" + i, ModelPartBuilder.create().uv(8 * i, 46).cuboid(-1.0f, 0.0f, -1.0f, 2.0f, 8.0f, 2.0f),
                            ModelTransform.of(legs[i][0], 16.0f, legs[i][1], 0.0f, 0.0f, dir));
                }
            }
        }
        return TexturedModelData.of(data, 64, 64);
    }

    @Override
    public void setAngles(T state) {
        super.setAngles(state);
        float swing = MathHelper.cos(state.limbFrequency * 0.9f) * 0.65f * state.limbAmplitudeMultiplier;
        float idle = MathHelper.sin(state.age * 0.14f) * 0.12f;

        for (ModelPart p : animLeft) p.pitch = swing + idle;
        for (ModelPart p : animRight) p.pitch = -swing - idle;

        if (headPart != null) {
            headPart.yaw = state.yawDegrees * 0.017453292f;
            headPart.pitch = state.pitch * 0.017453292f;
        }

        // Brazos del Warden agresivos al avanzar
        if (variant == 0 && armL != null && armR != null && state.limbAmplitudeMultiplier > 0.1f) {
            float lunge = MathHelper.sin(state.age * 0.35f) * 0.55f * state.limbAmplitudeMultiplier;
            armL.pitch = -0.85f + lunge;
            armR.pitch = -0.85f - lunge;
        }

        for (int i = 0; i < pulseParts.size(); i++) {
            pulseParts.get(i).yaw = MathHelper.sin(state.age * 0.22f + i) * 0.18f;
        }
    }
}
