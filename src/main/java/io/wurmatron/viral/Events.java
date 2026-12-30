package io.wurmatron.viral;

import io.wurmatron.viral.common.ConfigHandler;
import io.wurmatron.viral.common.ViralItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.PowerParticleOption;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Prediction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.extensions.IForgePlayer;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = Viral.MODID)
public class Events {

    public static final TagKey<EntityType<?>> TAG_INFECTED = TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Viral.MODID, "infected"));
    public static final TagKey<EntityType<?>> TAG_IMMUNE = TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Viral.MODID, "immune"));

    @SubscribeEvent
    public static void livingCreation(MobSpawnEvent.FinalizeSpawn e) {
        attemptToInfect(e.getEntity(), false);
    }

    public static void attemptToInfect(LivingEntity entity, boolean spread) {
        if (entity.entityTags().stream().anyMatch(tag -> tag.equalsIgnoreCase(TAG_IMMUNE.location().getPath())))
            return;
        int rate = ConfigHandler.COMMON.baseInfectionChance.get();
        if (ConfigHandler.COMMON.spreadChance.get() > 0 && spread)
            rate = ConfigHandler.COMMON.spreadChance.get();
        if (rate > 0 && isAllowedToBeInfected(entity))
            entity.addTag("infected");
    }

    public static boolean isAllowedToBeInfected(LivingEntity e) {
        if (ForgeRegistries.ENTITY_TYPES.getKey(e.getType()) != null) {
            String id = ForgeRegistries.ENTITY_TYPES.getKey(e.getType()).toString();
            for (String blacklisted : ConfigHandler.COMMON.blacklistedMobs.get()) {
                if (id.matches(blacklisted)) {
                    return false;
                }
            }
        }
        return !(e instanceof IForgePlayer);
    }

    @SubscribeEvent
    public static void onEntityUpdate(LivingEvent.LivingTickEvent e) {
        RandomSource rand = e.getEntity().level().getRandom();
        if (e.getEntity().entityTags().stream().anyMatch(tag -> tag.equalsIgnoreCase(TAG_INFECTED.location().getPath()))) {
            LivingEntity liv = e.getEntity();
            if (e.getEntity().level() instanceof ServerLevel)
                ((ServerLevel) e.getEntity().level())
                        .sendParticles(PowerParticleOption.create(ParticleTypes.DRAGON_BREATH,1f),
                                liv.getX(),
                                liv.getY() + (e.getEntity().getBbHeight() / 2),
                                liv.getZ(),
                                1,
                                ((rand.nextDouble() * .1) * (double) liv.getBbWidth()) / 5,
                                (rand.nextDouble() * (double) liv.getBbHeight()) / 5,
                                ((rand.nextDouble()
                                        * .1) * (double) liv.getBbWidth()) / 5,
                                .1);
            if (liv.level().getGameTime() % 100 == 0) {
                infectionTick(liv);
            }
        }
    }

    public static void infectionTick(LivingEntity entity) {
        spreadInfection(entity);
        if (entity instanceof Animal && ConfigHandler.COMMON.damagePassive.get()) {
            entity.hurt(entity.damageSources().starve(), ConfigHandler.COMMON.passiveDamageAmount.get().floatValue());
        } else if (entity instanceof Monster && ConfigHandler.COMMON.boostHostile.get()) {
            entity.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 160));
        } else if (entity instanceof Mob && ConfigHandler.COMMON.neutralResist.get()) {
            entity.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 160));
        }
    }

    public static void spreadInfection(LivingEntity entity) {
        AABB infectionArea = new AABB(entity.getX() - 8, entity.getY() - 8, entity.getZ() - 8, entity.getX() + 8, entity.getY() + 8, entity.getZ() + 8);
        for (Entity toBeInfected : entity.level().getEntities(null, infectionArea)) {
            if (toBeInfected instanceof LivingEntity)
                attemptToInfect((LivingEntity) toBeInfected, true);
        }
    }

    @SubscribeEvent
    public static boolean onEntityUpdate(AttackEntityEvent e) {
        Player player = e.getEntity();
        if (player.level().isClientSide()) {
            return false;
        }
        if (player.getMainHandItem().is(ViralItems.SYRINGE_EMPTY.get())) {
            if (e.getTarget().entityTags().stream().anyMatch(tag -> tag.equalsIgnoreCase(TAG_INFECTED.location().getPath()))) {
                if (!player.getAbilities().instabuild) {
                    player.getMainHandItem().shrink(1);
                }
                ItemStack filled = new ItemStack(ViralItems.SYRINGE_FILLED.get());
                if (!player.getInventory().add(filled)) {
                    player.drop(filled, false,Prediction.PREDICTED);
                }
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent
    public static void onEntityUpdate(PlayerInteractEvent.EntityInteractSpecific e) {
        ItemStack hand = e.getEntity().getMainHandItem();
        if (hand.is(ViralItems.SYRINGE_CURE.get())) {
            if (e.getTarget().removeTag(TAG_INFECTED.location().getPath()))
                hand.shrink(1);
        } else if (hand.is(ViralItems.SYRINGE_IMMUNITY.get())) {
            hand.shrink(1);
            e.getTarget().removeTag(TAG_INFECTED.location().getPath());
            e.getTarget().addTag(TAG_IMMUNE.location().getPath());
        } else if (hand.is(ViralItems.SYRINGE_FILLED.get())) {
            hand.shrink(1);
            e.getTarget().addTag(TAG_INFECTED.location().getPath());
        }
    }

    @SubscribeEvent
    public static void onLivingChangeTarget(LivingChangeTargetEvent e) {
        if (e.getEntity() != null && e.getNewTarget() instanceof Player player) {
            if (player.hasEffect(Viral.REPEL_EFFECT.getHolder().orElseThrow())) {
                e.setNewTarget(null);
            }
        }
    }
}