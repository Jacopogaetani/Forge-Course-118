package net.valerio.mccourse.item; // O cambia con il tuo package entity

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public class HorseEggProjectile extends ThrowableItemProjectile {

    public HorseEggProjectile(EntityType<? extends HorseEggProjectile> type, Level level) {
        super(type, level);
    }

    public HorseEggProjectile(Level level, LivingEntity shooter) {
        // Qui puoi passare il tuo EntityType registrato oppure usare SNOWBALL/EGG se non vuoi registrarne uno nuovo
        super(EntityType.SNOWBALL, shooter, level);
    }

    // L'aspetto visivo del proiettile in volo (l'uovo del cavallo)
    @Override
    protected Item getDefaultItem() {
        return Items.HORSE_SPAWN_EGG;
    }

    // Cosa succede quando l'uovo tocca terra o colpisce qualcosa
    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);

        if (!this.level.isClientSide()) {
            double x = this.getX();
            double y = this.getY();
            double z = this.getZ();

            // 1. Prima l'esplosione (4.0F è la potenza esatta di una TNT)
            this.level.explode(
                    this,
                    x, y, z,
                    4.0F,
                    Explosion.BlockInteraction.BREAK // Distrugge i blocchi come una vera TNT (metti NONE se non vuoi crateri)
            );

            // 2. Poi facciamo spawnare il cavallo: così è già immune a quell'esplosione!
            Horse horse = EntityType.HORSE.create(this.level);
            if (horse != null) {
                horse.moveTo(x, y, z, this.getYRot(), 0.0F);
                this.level.addFreshEntity(horse);
            }

            // Rimuove il proiettile dopo l'impatto
            this.discard();
        }
    }
}