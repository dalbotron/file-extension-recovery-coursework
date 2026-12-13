package filetype;

import java.util.stream.IntStream;

/** Правило сравнения байтов заголовка.
 * @param extension расширение без точки
 * @param offset смещение от начала файла
 * @param pattern шестнадцатеричные пары или знаки ??
 */
record Signature(String extension, int offset, String pattern) {
    /** Разбирает одну строку встроенного справочника.
     * @param line строка из трёх полей
     * @return правило для одного варианта заголовка
     */
    static Signature parse(String line) {
        String[] parts = line.split("\\s+");
        return new Signature(parts[0], Integer.parseInt(parts[1]), parts[2]);
    }

    /** @return минимальная длина буфера для сравнения */
    int end() {
        return offset + pattern.length() / 2;
    }

    /** Проверяет наличие всех обязательных байтов.
     * @param data прочитанный фрагмент
     * @return признак совпадения
     */
    boolean matches(byte[] data) {
        return data.length >= end() && IntStream.range(0, pattern.length() / 2)
                .allMatch(i -> accepts(i, data[offset + i]));
    }

    /** Сравнивает одну пару символов с беззнаковым значением.
     * @param index номер пары
     * @param value байт файла
     * @return результат сравнения с учётом маски
     */
    private boolean accepts(int index, byte value) {
        String pair = pattern.substring(index * 2, index * 2 + 2);
        return pair.equals("??") || Integer.parseInt(pair, 16) == (value & 255);
    }
}
