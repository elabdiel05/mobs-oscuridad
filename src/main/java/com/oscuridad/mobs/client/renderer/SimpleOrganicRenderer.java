package com.oscuridad.mobs.client.renderer;

import com.oscuridad.mobs.MobsOscuridad;
import com.oscuridad.mobs.client.model.OrganicMobModel;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;

public class SimpleOrganicRenderer<T extends MobEntity> extends MobEntityRenderer<T, LivingEntityRenderState, OrganicMobModel<LivingEntityRenderState>> {
    private final Identifier texture;

    public SimpleOrganicRenderer(EntityRendererFactory.Context ctx, OrganicMobModel<LivingEntityRenderState> model, String texName, float shadowRadius) {
        super(ctx, model, shadowRadius);
        this.texture = MobsOscuridad.id("textures/entity/" + texName);
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public Identifier getTexture(LivingEntityRenderState state) {
        return texture;
    }
}
