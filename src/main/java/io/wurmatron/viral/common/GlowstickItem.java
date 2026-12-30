package io.wurmatron.viral.common;

import io.wurmatron.viral.Viral;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class GlowstickItem extends Item {
  public GlowstickItem(Properties prop) {
    super(prop);
  }

  @Override
  public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
    super.inventoryTick(stack, level, entity, slot);
    if (entity instanceof Player player) {
        if (!player.hasEffect(Viral.REPEL_EFFECT.getHolder().orElseThrow())
          || (player.hasEffect(Viral.REPEL_EFFECT.getHolder().orElseThrow())
              && player.getEffect(Viral.REPEL_EFFECT.getHolder().orElseThrow()).getDuration()
                  <= 20)) {
        if (stack.getDamageValue() > 0 && stack.getDamageValue() < stack.getMaxDamage()) {
          player.addEffect(
              new MobEffectInstance(Viral.REPEL_EFFECT.getHolder().orElseThrow(), 120));
          stack.setDamageValue(stack.getDamageValue() + 1);
        }
      }
    }
  }

  @Override
  public InteractionResult use(Level world, Player player, InteractionHand hand) {
    ItemStack stack = player.getItemInHand(hand);
    if (hand == InteractionHand.MAIN_HAND && stack.getDamageValue() == 0) stack.setDamageValue(1);
    return super.use(world, player, hand);
  }
}
