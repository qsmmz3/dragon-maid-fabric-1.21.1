package com.example.dragonmaid.client;

import com.example.dragonmaid.entity.BuckthornBait;
import com.example.dragonmaid.entity.ModEntities;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.fabricmc.fabric.api.client.model.loading.v1.FabricBakedModelManager;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;

@EventBusSubscriber(modid = "dragonmaid", bus = Bus.MOD, value = Dist.CLIENT)
public final class BuckthornBaitRenderer extends EntityRenderer<BuckthornBait> {
    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("dragonmaid", "item/buckthorn_bait");
    private final BlockRenderDispatcher blocks;

    private BuckthornBaitRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.blocks = context.getBlockRenderDispatcher();
        this.shadowRadius = 0.82F;
    }

    @SubscribeEvent
    public static void register(RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.BUCKTHORN_BAIT.get(), BuckthornBaitRenderer::new);
    }

    /** 1.2.9 registers this through Forge's RegisterAdditional; Fabric needs it added as a top-level model. */
    public static void registerModel() {
        ModelLoadingPlugin.register(context -> context.addModels(MODEL));
    }

    @Override
    public void render(BuckthornBait bait, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-yaw));
        pose.scale(BuckthornBait.MODEL_SCALE, BuckthornBait.MODEL_SCALE, BuckthornBait.MODEL_SCALE);
        pose.translate(-0.5, 0.0, -0.5);
        BakedModel model = ((FabricBakedModelManager) Minecraft.getInstance().getModelManager()).getModel(MODEL);
        this.blocks.getModelRenderer().renderModel(
            pose.last(),
            buffers.getBuffer(Sheets.cutoutBlockSheet()),
            null,
            model,
            1.0F,
            1.0F,
            1.0F,
            light,
            OverlayTexture.NO_OVERLAY
        );
        pose.popPose();
        super.render(bait, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(BuckthornBait entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
