package com.fsbboss.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Пердежный спрей: дальность 2 блока, урон 0,5 сердца (1.0), слепота на 3 секунды.
 * Прочность 64 использования, перезарядка полсекунды.
 */
public class FartSprayItem extends Item {
    public static final double RANGE = 2.0D;
    public static final float DAMAGE = 1.0F;
    public static final int BLINDNESS_TICKS = 60;
    public static final int COOLDOWN_TICKS = 10;

    public FartSprayItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel) {
            Vec3 eye = player.getEyePosition();
            Vec3 look = player.getLookAngle();

            for (int i = 1; i <= 4; i++) {
                Vec3 p = eye.add(look.scale(i * 0.5D));
                serverLevel.sendParticles(ParticleTypes.SNEEZE, p.x, p.y - 0.2D, p.z, 4, 0.1D, 0.1D, 0.1D, 0.01D);
            }
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.PUFFER_FISH_BLOW_OUT,
                    SoundSource.PLAYERS, 0.8F, 1.2F);

            LivingEntity target = findTarget(serverLevel, player, eye, look);
            if (target != null) {
                target.hurt(serverLevel.damageSources().playerAttack(player), DAMAGE);
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, BLINDNESS_TICKS, 0), player);
            }

            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    /** Ближайшее существо перед игроком в пределах RANGE блоков. */
    private static LivingEntity findTarget(ServerLevel level, Player player, Vec3 eye, Vec3 look) {
        AABB area = player.getBoundingBox().inflate(RANGE + 1.0D);
        LivingEntity best = null;
        double bestDistSq = Double.MAX_VALUE;
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area,
                e -> e != player && e.isAlive() && !e.isSpectator())) {
            double distSq = entity.getBoundingBox().distanceToSqr(eye);
            if (distSq > RANGE * RANGE) {
                continue;
            }
            Vec3 toTarget = entity.getBoundingBox().getCenter().subtract(eye);
            if (toTarget.lengthSqr() > 1.0E-4D && look.dot(toTarget.normalize()) < 0.7D) {
                continue;
            }
            if (distSq < bestDistSq) {
                bestDistSq = distSq;
                best = entity;
            }
        }
        return best;
    }
}
