package net.valerio.mccourse.item;

import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Random;

public class Brush extends Item {

    // Lista dei nomi casuali (puoi aggiungerne o toglierne quanti ne vuoi!)
    private static final String[] RANDOM_NAMES = {
            "Vanona",
            "Shui",
            "Ivran",
            "Festor",
            "Carlo",
            "Nuvola",
            "Furia"
    };

    // Meglio creare un'unica istanza di Random per tutta la classe
    private final Random random = new Random();

    public Brush(Properties properties) {
        super(properties);
    }

    // Questo metodo viene chiamato quando clicchi direttamente su un'entità
    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        Level level = player.level;

        // Controlliamo che il target sia un animale (Animal include pecore, lupi, mucche, maiali, polli, ecc.)
        if (!level.isClientSide() && target instanceof Animal animal) {

            // 1. Se è una pecora, cambia anche colore
            if (animal instanceof Sheep sheep) {
                applyRandomColor(sheep);
            }

            if(animal instanceof Horse horse) {
                player.sendMessage(new TextComponent("Jacopo sta ridendo"), player.getUUID());
            }

            // 2. Assegna il nome (a TUTTI gli animali)
            applyName(animal);

            // Danni l'item
            stack.hurtAndBreak(1, player,
                    p -> p.broadcastBreakEvent(hand));

            // Suono di conferma
            level.playSound(null, player.blockPosition(),
                    SoundEvents.DYE_USE, SoundSource.PLAYERS, 1.0f, 1.0f);


            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    private void applyRandomColor(Sheep sheep) {
        DyeColor[] colors = DyeColor.values();
        DyeColor randomColor = colors[random.nextInt(colors.length)];

        // Cambia il colore della pecora
        sheep.setColor(randomColor);
    }

    private void applyName(Animal animal) {
        String nameToApply;

        // Se l'animale è un lupo (cane), chiamalo sempre "steve"
        if (animal instanceof Wolf) {
            nameToApply = "steve";
        } else if (animal instanceof Chicken) {
            nameToApply = "Carlo";
        } else if (animal instanceof Horse) {
            nameToApply = "Jacopo"; //cavallo ahahah

        } else {
            // Altrimenti scegli un nome a caso dalla lista
            nameToApply = RANDOM_NAMES[random.nextInt(RANDOM_NAMES.length)];
        }

        // Imposta il nome (in 1.18.2 si usa TextComponent)
        animal.setCustomName(new TextComponent(nameToApply));

        // Rende il nome sempre visibile anche senza puntare il mirino sull'animale
        // Se preferisci che si veda solo passandoci sopra il mouse, puoi cancellare la riga qui sotto
        animal.setCustomNameVisible(true);
    }
}
