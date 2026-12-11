package com.fsbboss.item;

import com.fsbboss.ModEntities;
import com.fsbboss.entity.ArtemFSBBossEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Повестка: ПКМ по блоку призывает босса Артём ФСБ. Предмет расходуется. */
public class SummonsItem extends Item {
    public SummonsItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }

        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            tell(player, "message.fsbboss.peaceful");
            return InteractionResult.FAIL;
        }
        if (level.dimension() != Level.OVERWORLD) {
            tell(player, "message.fsbboss.dimension");
            return InteractionResult.FAIL;
        }

        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        ArtemFSBBossEntity boss = ModEntities.ARTEM_FSB_BOSS.get().create(serverLevel);
        if (boss == null) {
            return InteractionResult.FAIL;
        }
        float yaw = player != null ? player.getYRot() + 180.0F : 0.0F;
        boss.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, yaw, 0.0F);
        if (!serverLevel.noCollision(boss.getBoundingBox())) {
            tell(player, "message.fsbboss.no_space");
            return InteractionResult.FAIL;
        }

        serverLevel.addFreshEntity(boss);
        serverLevel.playSound(null, pos, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 4.0F, 1.0F);
        if (player != null) {
            context.getItemInHand().consume(1, player);
        }
        return InteractionResult.CONSUME;
    }

    private static void tell(Player player, String key) {
        if (player != null) {
            player.displayClientMessage(Component.translatable(key), true);
        }
    }
}
