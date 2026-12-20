package io.wurmatron.viral;

import io.wurmatron.viral.common.ConfigHandler;
import io.wurmatron.viral.common.ViralItems;
import net.minecraft.client.renderer.EffectInstance;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.event.entity.living.LivingSetAttackTargetEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.IOException;
import java.util.Random;

public class Events {

    public static final String TAG_INFECTED = "infected";
    public static final String TAG_IMMUNE = "immune";

    @SubscribeEvent
    public static void LivingCreation(LivingSpawnEvent.SpecialSpawn e) {
        attemptToInfect(e.getEntityLiving(), false);
    }

    public static void attemptToInfect(LivingEntity entity, boolean spread) {
        for (String tag : entity.getTags())
            if (tag.equals(TAG_IMMUNE))
                return;
        int rate = ConfigHandler.COMMON.baseInfectionChance.get();
        if (ConfigHandler.COMMON.spreadChance.get() > 0 && spread)
            rate = ConfigHandler.COMMON.spreadChance.get();
        if (isAllowedToBeInfected(entity) && entity.getRandom().nextInt(rate) == 1) {
            entity.addTag(TAG_INFECTED);
        }
    }

    public static boolean isAllowedToBeInfected(LivingEntity e) {
        ResourceLocation registryName = ForgeRegistries.ENTITIES.getKey(e.getType());
        if (registryName != null) {
            String id = registryName.toString();
            for (String blacklisted : ConfigHandler.COMMON.blacklistedMobs.get()) {
                if (id.matches(blacklisted)) {
                    return false;
                }
            }
        }
        return !(e instanceof Player);
    }

    @SubscribeEvent
    public static void onEntityUpdate(LivingUpdateEvent e) {
        Random rand = e.getEntity().level.getRandom();
        for (String tag : e.getEntityLiving().getTags()) {
            if (tag.equalsIgnoreCase("infected")) {
                LivingEntity liv = e.getEntityLiving();
                if (e.getEntity().level instanceof ServerLevel)
                    ((ServerLevel) e.getEntity().level)
                            .sendParticles(ParticleTypes.DRAGON_BREATH,
                                    liv.getX(),
                                    liv.getY() + (e.getEntityLiving().getBbHeight() / 2),
                                    liv.getZ(),
                                    1,
                                    ((rand.nextDouble() * .1) * (double) liv.getBbWidth()) / 5,
                                    (rand.nextDouble() * (double) liv.getBbHeight()) / 5,
                                    ((rand.nextDouble() * .1) * (double) liv.getBbWidth()) / 5,
                                    .1);
                if (liv.level.getGameTime() % 100 == 0) {
                    infectionTick(liv);
                }
            }
        }
    }

    public static void infectionTick(LivingEntity entity) {
        spreadInfection(entity);
        if (entity instanceof Animal && ConfigHandler.COMMON.damagePassive.get()) {
            entity.hurt(DamageSource.STARVE, ConfigHandler.COMMON.passiveDamageAmount.get().floatValue());
        } else if (entity instanceof Monster && ConfigHandler.COMMON.boostHostile.get()) {
            entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 160));
        } else if (entity instanceof Mob && ConfigHandler.COMMON.neutralResist.get()) {
            entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 160));
        }
    }

    public static void spreadInfection(LivingEntity entity) {
        AABB infectionArea = new AABB(entity.getX() - 8, entity.getY() - 8, entity.getZ() - 8, entity.getX() + 8, entity.getY() + 8, entity.getZ() + 8);
        for (Entity toBeInfected : entity.level.getEntities(null, infectionArea)) {
            if (toBeInfected instanceof LivingEntity)
                attemptToInfect((LivingEntity) toBeInfected, true);
        }
    }

    @SubscribeEvent
    public static void onEntityUpdate(AttackEntityEvent e) {
        Player player = e.getPlayer();
        if (player.level.isClientSide()) {
            return;
        }
        if (player.getMainHandItem().is(ViralItems.SYRINGE_EMPTY.get())) {
            if (e.getTarget().getTags().contains(TAG_INFECTED)) {
                if (!player.getAbilities().instabuild) {
                    player.getMainHandItem().shrink(1);
                }
                ItemStack filled = new ItemStack(ViralItems.SYRINGE_FILLED.get());
                if (!player.getInventory().add(filled)) {
                    player.drop(filled, false);
                }
                e.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onEntityUpdate(PlayerInteractEvent.EntityInteract e) {
        if (e.getPlayer().getInventory().getItem(e.getPlayer().getInventory().selected).getItem().equals(ViralItems.SYRINGE_CURE.get())) {
            ItemStack hand = e.getPlayer().getInventory().getItem(e.getPlayer().getInventory().selected);
            for (String tag : e.getTarget().getTags()) {
                if (tag.equals(TAG_INFECTED)) {
                    hand.setCount(hand.getCount() - 1);
                    if (hand.getCount() <= 0)
                        hand = ItemStack.EMPTY;
                    e.getPlayer().getInventory().setItem(e.getPlayer().getInventory().selected, hand);
                    e.getTarget().removeTag(TAG_INFECTED);
                }
            }
        }
        if (e.getPlayer().getInventory().getItem(e.getPlayer().getInventory().selected).getItem().equals(ViralItems.SYRINGE_IMMUNITY.get())) {
            ItemStack hand = e.getPlayer().getInventory().getItem(e.getPlayer().getInventory().selected);
            hand.setCount(hand.getCount() - 1);
            if (hand.getCount() <= 0)
                hand = ItemStack.EMPTY;
            e.getPlayer().getInventory().setItem(e.getPlayer().getInventory().selected, hand);
            for (String tag : e.getTarget().getTags()) {
                if (tag.equals(TAG_INFECTED)) {
                    e.getTarget().removeTag(TAG_INFECTED);
                }
            }
            e.getTarget().addTag(TAG_IMMUNE);
        }
        if (e.getPlayer().getInventory().getItem(e.getPlayer().getInventory().selected).getItem().equals(ViralItems.SYRINGE_FILLED.get())) {
            ItemStack hand = e.getPlayer().getInventory().getItem(e.getPlayer().getInventory().selected);
            hand.setCount(hand.getCount() - 1);
            if (hand.getCount() <= 0)
                hand = ItemStack.EMPTY;
            e.getPlayer().getInventory().setItem(e.getPlayer().getInventory().selected, hand);
            e.getTarget().addTag(TAG_INFECTED);
        }
    }

    @SubscribeEvent
    public static void onEntityUpdate(LivingSetAttackTargetEvent e) {
        if (e.getTarget() != null && e.getTarget() instanceof Player) {
            Player player = (Player) e.getTarget();
            if (player.getEffect(Viral.REPEL_EFFECT.get()) != null) {
                Mob mob = (Mob) e.getEntityLiving();
                mob.setTarget(null);
            }
        }
    }
}
