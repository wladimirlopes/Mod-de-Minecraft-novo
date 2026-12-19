package com.reddiamond;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Falas do diamante no chat (frases curtas e avisos de perigo). */
public final class Dialogue {
    private Dialogue() {}

    private static final Map<UUID, Map<String, Long>> LAST = new HashMap<>();

    public static final String[] FIRST_CONTACT = {
            "Finalmente... alguém me encontrou. Não me solte, ok?",
            "Sinto seu pulso. Que som delicioso. Vamos nos dar bem, você e eu."
    };
    public static final String[] STAGE_2 = {
            "Nossos corações já batem no mesmo ritmo. Chame meus poderes quando quiser (tecla G)."
    };
    public static final String[] STAGE_3 = {
            "Sinto o céu nas suas costas. Equipe as asas, pule e aperte V para eu te empurrar."
    };
    public static final String[] STAGE_4 = {
            "Agora somos quase um só. Peça minha armadura... mas ela não dura para sempre."
    };
    public static final String[] IDLE = {
            "Ainda estou aqui, sabia?",
            "Fique perto de mim. O mundo lá fora morde.",
            "Você cheira a aventura. Gosto disso.",
            "Não confie em tudo que se move.",
            "Estou com sede... de ação.",
            "Sinto algo observando a gente."
    };
    public static final String[] BLESSING = {
            "Um presentinho meu.",
            "Aproveite este brilho.",
            "Sinta isso correndo nas veias."
    };
    public static final String[] LOW_HP = {
            "Seu coração está fraco! Coma, cure-se, recue!",
            "Você está sangrando demais... não ouse me deixar sozinho."
    };
    public static final String[] LAVA = {
            "LAVA! Saia daí agora!",
            "Esse calor não é meu... Afaste-se da lava!"
    };
    public static final String[] FIRE = {
            "Você está pegando fogo! Água, rápido!"
    };
    public static final String[] CREEPER = {
            "Ouço um chiado... Creeper por perto!",
            "Cuidado, algo explosivo está se esgueirando."
    };
    public static final String[] SURROUNDED = {
            "Estamos cercados! Recue ou lute com tudo.",
            "Muitos deles. Escolha bem seus passos."
    };
    public static final String[] WARDEN = {
            "Silêncio... algo ancestral escuta cada passo. Um Warden!"
    };
    public static final String[] HUNGER = {
            "Sua fome me enfraquece. Coma algo."
    };
    public static final String[] AIR = {
            "Você está sem ar! Suba, respire!"
    };
    public static final String[] FALL = {
            "Essa queda vai doer! Prepare-se!"
    };
    public static final String[] FALL_WINGS = {
            "Você está caindo! Abra as asas: pule no ar!"
    };
    public static final String[] POWER_USED = {
            "Pronto. Use bem esse poder.",
            "Tome. É todo seu, por enquanto."
    };
    public static final String[] NOT_READY = {
            "Ainda estou me recuperando...",
            "Calma. Preciso de mais um tempo."
    };
    public static final String[] ARMOR_ON = {
            "Vista-me. Seremos invencíveis... por um minuto."
    };
    public static final String[] ARMOR_OFF = {
            "Já chega. Minha armadura precisa descansar."
    };

    public static String pick(ServerPlayer p, String[] lines) {
        return lines[p.getRandom().nextInt(lines.length)];
    }

    public static void speak(ServerPlayer p, String msg) {
        MutableComponent c = Component.literal("<").withStyle(ChatFormatting.DARK_GRAY)
                .append(Component.literal("Diamante Vermelho").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD))
                .append(Component.literal("> ").withStyle(ChatFormatting.DARK_GRAY))
                .append(Component.literal(msg).withStyle(ChatFormatting.RED, ChatFormatting.ITALIC));
        p.sendSystemMessage(c);
        p.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.7F, 0.5F);
    }

    public static void speak(ServerPlayer p, String[] lines) {
        speak(p, pick(p, lines));
    }

    /** Fala com tempo mínimo (cooldown em ticks) entre falas da mesma categoria. */
    public static void say(ServerPlayer p, String key, int cooldownTicks, String[] lines) {
        long now = p.level().getGameTime();
        Map<String, Long> map = LAST.computeIfAbsent(p.getUUID(), k -> new HashMap<>());
        Long last = map.get(key);
        if (last != null && now - last < cooldownTicks) return;
        map.put(key, now);
        speak(p, lines);
    }

    public static void clear(UUID id) {
        LAST.remove(id);
    }
}
