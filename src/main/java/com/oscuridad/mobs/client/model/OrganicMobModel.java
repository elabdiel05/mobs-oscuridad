package com.oscuridad.mobs.client.model;

import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.util.math.MathHelper;

public class OrganicMobModel<T extends LivingEntityRenderState> extends EntityModel<T> {
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart appendageA;
    private final ModelPart appendageB;

    public OrganicMobModel(ModelPart root) {
        super(root);
        this.root = root;
        this.body = root.getChild("body");
        this.appendageA = root.getChild("appendage_a");
        this.appendageB = root.getChild("appendage_b");
    }

    public static TexturedModelData createTexturedModelData(int variant) {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();

        switch (variant) {
            case 0 -> { // Warden Abisal (alto, robusto, cuernos/costillas)
                root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-7.0f, -26.0f, -5.0f, 14.0f, 20.0f, 10.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("appendage_a", ModelPartBuilder.create().uv(0, 30).cuboid(-11.0f, -34.0f, -2.0f, 4.0f, 14.0f, 4.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("appendage_b", ModelPartBuilder.create().uv(16, 30).cuboid(7.0f, -34.0f, -2.0f, 4.0f, 14.0f, 4.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
            }
            case 1 -> { // Larva Sónica
                root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-3.0f, -4.0f, -6.0f, 6.0f, 4.0f, 12.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("appendage_a", ModelPartBuilder.create().uv(0, 16).cuboid(-2.0f, -5.0f, -8.0f, 1.0f, 2.0f, 3.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("appendage_b", ModelPartBuilder.create().uv(8, 16).cuboid(1.0f, -5.0f, -8.0f, 1.0f, 2.0f, 3.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
            }
            case 2 -> { // Arteria serpenteante
                root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-3.5f, -5.0f, -7.0f, 7.0f, 5.0f, 14.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("appendage_a", ModelPartBuilder.create().uv(0, 19).cuboid(-2.5f, -4.0f, 6.0f, 5.0f, 4.0f, 7.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("appendage_b", ModelPartBuilder.create().uv(24, 19).cuboid(-2.0f, -4.0f, -12.0f, 4.0f, 4.0f, 6.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
            }
            case 3 -> { // Cerebro Errante con nervios colgantes
                root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-5.0f, -10.0f, -5.0f, 10.0f, 8.0f, 10.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("appendage_a", ModelPartBuilder.create().uv(0, 18).cuboid(-4.0f, -3.0f, -2.0f, 2.0f, 4.0f, 2.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("appendage_b", ModelPartBuilder.create().uv(8, 18).cuboid(2.0f, -3.0f, 1.0f, 2.0f, 4.0f, 2.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
            }
            case 4 -> { // Ojo Flotante
                root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-6.0f, -18.0f, -6.0f, 12.0f, 12.0f, 12.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("appendage_a", ModelPartBuilder.create().uv(0, 24).cuboid(-3.0f, -6.0f, -2.0f, 2.0f, 6.0f, 2.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("appendage_b", ModelPartBuilder.create().uv(8, 24).cuboid(1.0f, -6.0f, 1.0f, 2.0f, 6.0f, 2.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
            }
            default -> { // Caparazón Parásito
                root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-6.0f, -7.0f, -7.0f, 12.0f, 6.0f, 14.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("appendage_a", ModelPartBuilder.create().uv(0, 20).cuboid(-9.0f, -4.0f, -5.0f, 3.0f, 4.0f, 10.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
                root.addChild("appendage_b", ModelPartBuilder.create().uv(26, 20).cuboid(6.0f, -4.0f, -5.0f, 3.0f, 4.0f, 10.0f), ModelTransform.pivot(0.0f, 24.0f, 0.0f));
            }
        }
        return TexturedModelData.of(data, 64, 64);
    }

    @Override
    public void setAngles(T state) {
        super.setAngles(state);
        float swing = MathHelper.cos(state.limbFrequency * 0.8f) * 0.35f * state.limbAmplitudeMultiplier;
        this.appendageA.pitch = swing;
        this.appendageB.pitch = -swing;
        this.body.yaw = MathHelper.sin(state.age * 0.1f) * 0.06f;
    }
}
