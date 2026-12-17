package net.valerio.mccourse.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class HorseGunItem extends BowItem {

    public HorseGunItem(Properties properties) {
        super(properties);
    }

    // Permette di caricare e sparare anche senza avere frecce nell'inventario
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    // Cosa succede quando rilasci il tasto destro per sparare
    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (entity instanceof Player player) {
            int i = this.getUseDuration(stack) - timeLeft;
            float power = getPowerForTime(i);

            // Se hai caricato abbastanza (o togli l'if se vuoi che spari subito appena lasci)
            if (power >= 0.1D) {
                if (!level.isClientSide()) {
                    HorseEggProjectile projectile = new HorseEggProjectile(level, player);
                    // Imposta la traiettoria e la velocità in base a quanto hai caricato l'arco
                    projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, power * 3.0F, 1.0F);
                    level.addFreshEntity(projectile);

                    // Consuma durabilità della pistola
                    stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
                }

                // Suono di sparo/lancio
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.EGG_THROW, SoundSource.PLAYERS, 1.0F, 1.0F / (level.getRandom().nextFloat() * 0.4F + 1.2F) + power * 0.5F);
            }
        }
    }
}