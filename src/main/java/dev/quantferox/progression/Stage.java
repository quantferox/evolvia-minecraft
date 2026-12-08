package dev.quantferox.progression;

import java.util.List;

/**
 * Один этап прогрессии.
 *
 * @param number    номер этапа (1..32)
 * @param threshold сколько магических блоков нужно сломать, чтобы этап открылся
 * @param blockIds  новые блоки, которые этап добавляет в пул (id вида "minecraft:dirt")
 */
public record Stage(int number, int threshold, List<String> blockIds) {
}
