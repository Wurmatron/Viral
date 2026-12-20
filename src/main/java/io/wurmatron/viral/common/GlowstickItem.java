package io.wurmatron.viral.common;

import io.wurmatron.viral.Viral;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class GlowstickItem extends Item {
  public GlowstickItem(Properties prop) {
    super(prop);
  }

  @Override
  public void inventoryTick(ItemStack stack, Level world, Entity entity, int x, boolean bol) {
    super.inventoryTick(stack, world, entity, x, bol);
    if (world.isClientSide()) {
      return;
    }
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
  public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
    ItemStack stack = player.getItemInHand(hand);
    if (hand == InteractionHand.MAIN_HAND && stack.getDamageValue() == 0) stack.setDamageValue(1);
    return super.use(world, player, hand);
  }
}
