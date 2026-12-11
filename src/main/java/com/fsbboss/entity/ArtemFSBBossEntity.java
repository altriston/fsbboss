package com.fsbboss.entity;

import com.fsbboss.FsbBossMod;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Босс Артём ФСБ.
 * Здоровье 500, урон 10, броня 8. Фаза 2 (66% здоровья): ускорение. Фаза 3 (33%): призывает двух зомби.
 * Награда: 6 алмазов (таблица лута entities/artem_fsb_boss.json, только если босса убил игрок) и 500 опыта.
 */
public class ArtemFSBBossEntity extends Monster {
    private static final ResourceLocation PHASE2_SPEED_ID =
            ResourceLocation.fromNamespaceAndPath(FsbBossMod.MODID, "phase2_speed");

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.translatable("entity.fsbboss.artem_fsb_boss"),
            BossEvent.BossBarColor.RED,
            BossEvent.BossBarOverlay.NOTCHED_10);

    private int phase = 1;

    public ArtemFSBBossEntity(EntityType<? extends ArtemFSBBossEntity> type, Level level) {
        super(type, level);
        this.xpReward = 500;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 500.0D)
                .add(Attributes.ARMOR, 8.0D)
                .add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.FOLLOW_RANGE, 40.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.7D)
                .add(Attributes.SCALE, 1.3D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    // ---------- полоска босса ----------

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    // ---------- фазы ----------

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());

        float ratio = this.getHealth() / this.getMaxHealth();
        if (this.phase < 2 && ratio <= 0.66F) {
            this.phase = 2;
            this.enterPhase2();
        }
        if (this.phase < 3 && ratio <= 0.33F) {
            this.phase = 3;
            this.enterPhase3();
        }
    }

    private void enterPhase2() {
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.addOrReplacePermanentModifier(new AttributeModifier(
                    PHASE2_SPEED_ID, 0.25D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
        this.playSound(SoundEvents.RAVAGER_ROAR, 2.0F, 1.0F);
    }

    private void enterPhase3() {
        this.playSound(SoundEvents.RAVAGER_ROAR, 2.0F, 0.8F);
        if (this.level() instanceof ServerLevel serverLevel) {
            for (int i = 0; i < 2; i++) {
                Zombie zombie = EntityType.ZOMBIE.create(serverLevel);
                if (zombie != null) {
                    double offset = i == 0 ? 1.5D : -1.5D;
                    zombie.moveTo(this.getX() + offset, this.getY(), this.getZ(), this.random.nextFloat() * 360.0F, 0.0F);
                    serverLevel.addFreshEntity(zombie);
                }
            }
        }
    }

    // ---------- сохранение ----------

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Phase", this.phase);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.phase = Math.max(1, tag.getInt("Phase"));
    }

    // ---------- звуки ----------

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.ZOMBIE_STEP, 0.15F, 0.8F);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ZOMBIE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_DEATH;
    }
}
