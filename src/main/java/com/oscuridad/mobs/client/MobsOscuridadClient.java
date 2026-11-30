package com.oscuridad.mobs.client;

import com.oscuridad.mobs.MobsOscuridad;
import com.oscuridad.mobs.client.model.OrganicMobModel;
import com.oscuridad.mobs.client.renderer.SimpleOrganicRenderer;
import com.oscuridad.mobs.network.CarapaceMashPayload;
import com.oscuridad.mobs.network.CarapaceSyncPayload;
import com.oscuridad.mobs.registry.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.entity.EmptyEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.text.Text;

public class MobsOscuridadClient implements ClientModInitializer {
    public static final EntityModelLayer WARDEN_LAYER = new EntityModelLayer(MobsOscuridad.id("abyssal_warden"), "main");
    public static final EntityModelLayer LARVA_LAYER = new EntityModelLayer(MobsOscuridad.id("sonic_larva"), "main");
    public static final EntityModelLayer ARTERY_LAYER = new EntityModelLayer(MobsOscuridad.id("artery"), "main");
    public static final EntityModelLayer BRAIN_LAYER = new EntityModelLayer(MobsOscuridad.id("abyssal_brain"), "main");
    public static final EntityModelLayer WATCHER_LAYER = new EntityModelLayer(MobsOscuridad.id("abyssal_watcher"), "main");
    public static final EntityModelLayer CARAPACE_LAYER = new EntityModelLayer(MobsOscuridad.id("bone_carapace"), "main");

    private static boolean isGrabbed = false;
    private static float grabProgress = 0.0f;
    private static boolean spaceWasDown = false;

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(WARDEN_LAYER, () -> OrganicMobModel.createTexturedModelData(0));
        EntityModelLayerRegistry.registerModelLayer(LARVA_LAYER, () -> OrganicMobModel.createTexturedModelData(1));
        EntityModelLayerRegistry.registerModelLayer(ARTERY_LAYER, () -> OrganicMobModel.createTexturedModelData(2));
        EntityModelLayerRegistry.registerModelLayer(BRAIN_LAYER, () -> OrganicMobModel.createTexturedModelData(3));
        EntityModelLayerRegistry.registerModelLayer(WATCHER_LAYER, () -> OrganicMobModel.createTexturedModelData(4));
        EntityModelLayerRegistry.registerModelLayer(CARAPACE_LAYER, () -> OrganicMobModel.createTexturedModelData(5));

        EntityRendererRegistry.register(ModEntities.ABYSSAL_WARDEN, ctx -> new SimpleOrganicRenderer<>(ctx, new OrganicMobModel<>(ctx.getPart(WARDEN_LAYER), 0), "abyssal_warden.png", 0.7f));
        EntityRendererRegistry.register(ModEntities.SONIC_LARVA, ctx -> new SimpleOrganicRenderer<>(ctx, new OrganicMobModel<>(ctx.getPart(LARVA_LAYER), 1), "sonic_larva.png", 0.3f));
        EntityRendererRegistry.register(ModEntities.ARTERY, ctx -> new SimpleOrganicRenderer<>(ctx, new OrganicMobModel<>(ctx.getPart(ARTERY_LAYER), 2), "artery.png", 0.35f));
        EntityRendererRegistry.register(ModEntities.ABYSSAL_BRAIN, ctx -> new SimpleOrganicRenderer<>(ctx, new OrganicMobModel<>(ctx.getPart(BRAIN_LAYER), 3), "abyssal_brain.png", 0.4f));
        EntityRendererRegistry.register(ModEntities.ABYSSAL_WATCHER, ctx -> new SimpleOrganicRenderer<>(ctx, new OrganicMobModel<>(ctx.getPart(WATCHER_LAYER), 4), "abyssal_watcher.png", 0.45f));
        EntityRendererRegistry.register(ModEntities.BONE_CARAPACE, ctx -> new SimpleOrganicRenderer<>(ctx, new OrganicMobModel<>(ctx.getPart(CARAPACE_LAYER), 5), "bone_carapace.png", 0.5f));
        EntityRendererRegistry.register(ModEntities.WATCHER_BEAM, EmptyEntityRenderer::new);

        ClientPlayNetworking.registerGlobalReceiver(CarapaceSyncPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                isGrabbed = payload.grabbed();
                grabProgress = payload.progress();
            });
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (isGrabbed && client.player != null) {
                boolean spaceDown = client.options.jumpKey.isPressed();
                if (spaceDown && !spaceWasDown) {
                    ClientPlayNetworking.send(new CarapaceMashPayload());
                }
                spaceWasDown = spaceDown;
            } else {
                spaceWasDown = false;
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> renderCarapaceHud(drawContext));
    }

    private static void renderCarapaceHud(DrawContext ctx) {
        if (!isGrabbed) return;
        MinecraftClient client = MinecraftClient.getInstance();
        int sw = client.getWindow().getScaledWidth();
        int sh = client.getWindow().getScaledHeight();

        int barW = 160;
        int barH = 12;
        int x = (sw - barW) / 2;
        int y = (sh / 2) + 26;

        ctx.fill(x - 2, y - 2, x + barW + 2, y + barH + 2, 0xCC120408);
        int fillW = (int) (barW * Math.min(1.0f, Math.max(0.0f, grabProgress)));
        ctx.fill(x, y, x + fillW, y + barH, 0xFFDC143C);

        Text label = Text.literal("§c§l[ESPACIO] §fPARA LIBERARTE");
        int textW = client.textRenderer.getWidth(label);
        ctx.drawTextWithShadow(client.textRenderer, label, (sw - textW) / 2, y - 13, 0xFFFFFF);
    }
}
