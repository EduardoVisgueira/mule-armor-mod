package com.serv.Mule.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.horse.Mule;
import net.minecraft.world.item.DyeableHorseArmorItem;
import net.minecraft.world.item.HorseArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MuleArmorLayer extends RenderLayer<Mule, net.minecraft.client.model.ChestedHorseModel<Mule>> {
    private final HorseModel<Mule> model;

    public MuleArmorLayer(RenderLayerParent<Mule, net.minecraft.client.model.ChestedHorseModel<Mule>> parent, EntityModelSet modelSet) {
        super(parent);
        this.model = new HorseModel<>(modelSet.bakeLayer(ModelLayers.HORSE_ARMOR));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Mule mule, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        ItemStack itemstack = mule.getItemBySlot(EquipmentSlot.CHEST);

        if (itemstack.getItem() instanceof HorseArmorItem) {
            HorseArmorItem armorItem = (HorseArmorItem) itemstack.getItem();

            // Copia a posição e rotação do modelo original da Mula para a armadura ficar alinhada
            this.getParentModel().copyPropertiesTo(this.model);
            this.model.prepareMobModel(mule, limbSwing, limbSwingAmount, partialTicks);
            this.model.setupAnim(mule, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

            float r = 1.0F;
            float g = 1.0F;
            float b = 1.0F;
            if (armorItem instanceof DyeableHorseArmorItem) {
                int color = ((DyeableHorseArmorItem) armorItem).getColor(itemstack);
                r = (float)(color >> 16 & 255) / 255.0F;
                g = (float)(color >> 8 & 255) / 255.0F;
                b = (float)(color & 255) / 255.0F;
            }

            VertexConsumer vertexconsumer = buffer.getBuffer(RenderType.entityCutoutNoCull(armorItem.getTexture()));
            this.model.renderToBuffer(poseStack, vertexconsumer, packedLight, OverlayTexture.NO_OVERLAY, r, g, b, 1.0F);
        }
    }
}