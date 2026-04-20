package com.serv.Mule.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;
import net.minecraft.world.entity.animal.horse.Mule;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HorseArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Mule.class)
public abstract class MuleMixin extends AbstractChestedHorse {

    protected MuleMixin(EntityType<? extends AbstractChestedHorse> type, Level level) {
        super(type, level);
    }

    // Habilita o slot de armadura na lógica base
    @Override
    public boolean canWearArmor() {
        return true;
    }

    @Override
    public boolean isArmor(ItemStack stack) {
        return stack.getItem() instanceof HorseArmorItem;
    }

    // Garante que a armadura esteja visualmente no slot do peito (Chest Slot) da entidade
    @Override
    protected void updateContainerEquipment() {
        if (!this.level.isClientSide) {
            super.updateContainerEquipment();
            // Slot 1 é convencionalmente Armor em cavalos, mas o primeiro slot de carga em mulas
            // Nós forçamos o item do Slot 1 para o slot de equipamento visual
            this.setItemSlot(EquipmentSlot.CHEST, this.inventory.getItem(1));
            this.setDropChance(EquipmentSlot.CHEST, 0.0F);
        }
    }

    // --- SAVE/LOAD MANUAL PARA EVITAR PERDA DE DADOS ---
    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        ItemStack armor = this.inventory.getItem(1);
        if (!armor.isEmpty()) {
            tag.put("MuleArmorItem", armor.save(new CompoundTag()));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("MuleArmorItem")) {
            ItemStack armor = ItemStack.of(tag.getCompound("MuleArmorItem"));
            this.inventory.setItem(1, armor);
        }
        this.updateContainerEquipment();
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);

        // LOGICA DE PRIORIDADE:
        // 1. Se estiver segurando um BAÚ, deixa o Vanilla lidar (super) para equipar o baú.
        if (!itemstack.isEmpty() && itemstack.is(Blocks.CHEST.asItem())) {
            return super.mobInteract(player, hand);
        }

        // 2. Se for ARMADURA e a mula já estiver domada
        if (!itemstack.isEmpty() && itemstack.getItem() instanceof HorseArmorItem && !this.isBaby()) {
            if (this.isTamed()) {
                // Só equipa se o slot 1 estiver vazio para evitar deletar itens
                if (this.inventory.getItem(1).isEmpty()) {
                    ItemStack toEquip = itemstack.copy();
                    toEquip.setCount(1);

                    this.inventory.setItem(1, toEquip);

                    if (!player.getAbilities().instabuild) {
                        itemstack.shrink(1);
                    }

                    // Som de equipar armadura
                    this.playSound(SoundEvents.HORSE_ARMOR, 0.5F, 1.0F);
                    return InteractionResult.sidedSuccess(this.level.isClientSide);
                }
            }
        }

        // 3. Qualquer outra interação (abrir inventário, montar, etc) vai pro Vanilla
        return super.mobInteract(player, hand);
    }

    @Override
    public int getArmorValue() {
        ItemStack stack = this.inventory.getItem(1);
        if (stack.getItem() instanceof HorseArmorItem) {
            HorseArmorItem armorItem = (HorseArmorItem) stack.getItem();
            return armorItem.getProtection();
        }
        return 0;
    }
}