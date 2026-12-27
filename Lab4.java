import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class Lab4 {
    private static final Scanner sc = new Scanner(System.in);

    // 1.3 Обобщённый интерфейс сравнения ("Сравнимое")
    public interface ComparableEntity<T> {
        int compare(T other);
    }

    public static class ComparableNumber implements ComparableEntity<ComparableNumber> {
        private final int value;

        public ComparableNumber(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }

        @Override
        public int compare(ComparableNumber other) {
            if (other == null) {
                throw new IllegalArgumentException("Объект для сравнения не может быть null");
            }
            return Integer.compare(this.value, other.value);
        }

        @Override
        public String toString() {
            return String.valueOf(value);
        }
    }

    // 1.1 Обобщённая коробка
    public static class Box<T> {
        private T value;

        public Box() {
            this.value = null;
        }

        public Box(T value) {
            this.value = value;
        }

        public boolean isEmpty() {
            return value == null;
        }

        public void put(T value) {
            if (!isEmpty()) {
                throw new IllegalStateException("Коробка уже заполнена");
            }
            this.value = value;
        }

        public T peek() {
            return value;
        }

        public T take() {
            T res = this.value;
            this.value = null;
            return res;
        }

        @Override
        public String toString() {
            return "Box{value=" + value + ", empty=" + isEmpty() + "}";
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Box)) return false;
            Box<?> box = (Box<?>) o;
            return Objects.equals(value, box.value);
        }

        @Override
        public int hashCode() {
            return Objects.hash(value);
        }
    }

    // 2.2 Поиск максимума из коробок
    public static class NumberBoxHolder {
        private final List<Box<? extends Number>> boxes;

        public NumberBoxHolder() {
            this.boxes = new ArrayList<>();
        }

        public NumberBoxHolder(List<Box<? extends Number>> boxes) {
            this.boxes = new ArrayList<>(boxes != null ? boxes : List.of());
        }

        public void add(Box<? extends Number> box) {
            if (box == null) {
                throw new IllegalArgumentException("Коробка не может быть null");
            }
            boxes.add(box);
        }

        public List<Box<? extends Number>> getBoxes() {
            return Collections.unmodifiableList(boxes);
        }

        public static double maxFromBoxes(List<Box<? extends Number>> boxes) {
            if (boxes == null || boxes.isEmpty()) {
                throw new IllegalArgumentException("Список коробок пуст");
            }
            Double max = null;
            for (Box<? extends Number> box : boxes) {
                if (box != null && !box.isEmpty()) {
                    double v = box.peek().doubleValue();
                    if (!Double.isFinite(v)) {
                        continue;
                    }
                    if (max == null || v > max) {
                        max = v;
                    }
                }
            }
            if (max == null) {
                throw new IllegalStateException("Во всех коробках нет корректных числовых значений");
            }
            return max;
        }

        @Override
        public String toString() {
            return "NumberBoxHolder{boxes=" + boxes + "}";
        }
    }

    // 3.1 Функция
    public static <T, P> List<P> map(List<T> source, Function<? super T, ? extends P> op) {
        List<P> out = new ArrayList<>();
        if (source == null || source.isEmpty()) return out;
        for (T item : source) {
            out.add(op.apply(item));
        }
        return out;
    }

    // 3.2 Фильтр
    public static <T> List<T> filter(List<T> source, Predicate<? super T> op) {
        List<T> out = new ArrayList<>();
        if (source == null || source.isEmpty()) return out;
        for (T item : source) {
            if (op.test(item)) {
                out.add(item);
            }
        }
        return out;
    }

    // 3.3 Сокращение (безопасно для пустого списка)
    public static <T> T reduce(List<T> source, BinaryOperator<T> op, Supplier<? extends T> fallback) {
        Objects.requireNonNull(op, "Оператор не может быть null");
        Objects.requireNonNull(fallback, "Fallback не может быть null");
        if (source == null || source.isEmpty()) {
            return fallback.get();
        }
        T acc = source.get(0);
        for (int i = 1; i < source.size(); i++) {
            acc = op.apply(acc, source.get(i));
        }
        return acc != null ? acc : fallback.get();
    }

    // 3.4 Коллекционирование
    public static <T, P> P collect(List<T> source, Supplier<P> factory, BiConsumer<P, T> acc) {
        P target = factory.get();
        if (source == null) return target;
        for (T item : source) {
            acc.accept(target, item);
        }
        return target;
    }

    // Вспомогательный метод для 1.1: передача коробки и извлечение значения
    private static <T> T extract(Box<T> box) {
        return box.take();
    }

    // Проверка и чтение ввода с клавиатуры
    private static String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("Ошибка: строка не должна быть пустой!");
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = sc.nextLine().trim();
            if (raw.isEmpty()) {
                System.out.println("Ошибка: ввод не может быть пустым!");
                continue;
            }
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите целое число!");
            }
        }
    }

    private static int readPositiveInt(String prompt) {
        while (true) {
            int val = readInt(prompt);
            if (val > 0) return val;
            System.out.println("Ошибка: число должно быть больше 0!");
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = sc.nextLine().trim().replace(',', '.');
            if (raw.isEmpty()) {
                System.out.println("Ошибка: ввод не может быть пустым!");
                continue;
            }
            try {
                double val = Double.parseDouble(raw);
                if (!Double.isFinite(val)) {
                    throw new NumberFormatException();
                }
                return val;
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите конечное число!");
            }
        }
    }

    private static List<String> readStringList(String prompt) {
        while (true) {
            String line = readNonEmptyString(prompt);
            String[] parts = line.split("[,;\\s]+");
            List<String> result = new ArrayList<>();
            for (String p : parts) {
                String token = p.trim();
                if (!token.isEmpty()) {
                    result.add(token);
                }
            }
            if (!result.isEmpty()) {
                return result;
            }
            System.out.println("Ошибка: введите хотя бы одну строку!");
        }
    }

    private static List<String> readOptionalStringList(String prompt) {
        System.out.print(prompt);
        String line = sc.nextLine().trim();
        if (line.isEmpty()) {
            return List.<String>of();
        }
        String[] parts = line.split("[,;\\s]+");
        List<String> result = new ArrayList<>();
        for (String p : parts) {
            if (!p.isBlank()) {
                result.add(p.trim());
            }
        }
        return result;
    }

    private static List<Integer> readIntList(String prompt, boolean allowEmpty) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            if (line.isEmpty()) {
                if (allowEmpty) {
                    return List.of();
                }
                System.out.println("Ошибка: введите хотя бы одно целое число!");
                continue;
            }
            String[] parts = line.split("[,;\\s]+");
            List<Integer> result = new ArrayList<>();
            boolean valid = true;
            for (String p : parts) {
                String token = p.trim();
                if (token.isEmpty()) continue;
                try {
                    result.add(Integer.parseInt(token));
                } catch (NumberFormatException e) {
                    System.out.println("Ошибка: некорректное целое число '" + token + "'!");
                    valid = false;
                    break;
                }
            }
            if (valid && (!result.isEmpty() || allowEmpty)) {
                return result;
            }
        }
    }

    private static List<int[]> readIntArraysList(String label) {
        int count = readPositiveInt("Количество массивов для '" + label + "': ");
        List<int[]> arrays = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            while (true) {
                List<Integer> nums = readIntList("Массив #" + (i + 1) + " (целые числа через пробел/запятую): ", false);
                if (!nums.isEmpty()) {
                    int[] arr = new int[nums.size()];
                    for (int j = 0; j < nums.size(); j++) {
                        arr[j] = nums.get(j);
                    }
                    arrays.add(arr);
                    break;
                }
            }
        }
        return arrays;
    }

    private static List<List<Integer>> readNestedIntLists() {
        int count = readPositiveInt("Количество вложенных списков: ");
        List<List<Integer>> nested = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            nested.add(readIntList("Список #" + (i + 1) + " (Enter - пустой): ", true));
        }
        return nested;
    }

    // Точка входа со всеми демонстрациями
    public static void main(String[] args) {
        System.out.println("=== Лабораторная работа №4 (Вариант 4) ===");

        // 1.1 Коробка
        System.out.println("\n1.1 Коробка");
        Box<Integer> box = new Box<>();
        box.put(readInt("Введите целое число для коробки: "));
        try {
            box.put(readInt("Попытка положить второе число: "));
        } catch (IllegalStateException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
        System.out.println("Извлечено: " + extract(box) + ", после извлечения: " + box);

        // 1.3 Сравнимое
        System.out.println("\n1.3 Сравнимое");
        ComparableEntity<ComparableNumber> a = new ComparableNumber(readInt("Первое число: "));
        ComparableNumber b = new ComparableNumber(readInt("Второе число: "));
        int cmp = a.compare(b);
        System.out.println("Результат compare(" + b + "): " + cmp);

        // 2.2 Максимум из коробок
        System.out.println("\n2.2 Максимум из коробок");
        int n = readPositiveInt("Сколько коробок создать: ");
        List<Box<? extends Number>> boxes = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            Box<Double> numBox = new Box<>();
            numBox.put(readDouble("Число #" + (i + 1) + ": "));
            boxes.add(numBox);
        }
        NumberBoxHolder holder = new NumberBoxHolder(boxes);
        System.out.println(holder);
        System.out.println("Максимум: " + NumberBoxHolder.maxFromBoxes(holder.getBoxes()));

        // 3.1 Функция
        System.out.println("\n3.1 Функция");
        List<String> mapWords = readStringList("Введите строки для подсчёта длины: ");
        System.out.println("Длины строк: " + map(mapWords, String::length));

        List<Integer> mapNums = readIntList("Введите целые числа для модуля: ", false);
        System.out.println("Модули чисел: " + map(mapNums, Math::abs));

        List<int[]> mapArrays = readIntArraysList("максимум в массиве");
        System.out.println("Максимумы массивов: " + map(mapArrays, arr -> {
            int max = arr[0];
            for (int v : arr) {
                if (v > max) max = v;
            }
            return max;
        }));

        // 3.2 Фильтр
        System.out.println("\n3.2 Фильтр");
        List<String> filterWords = readStringList("Введите строки (фильтр: длина >= 3): ");
        System.out.println("Строки длиной >= 3: " + filter(filterWords, s -> s.length() >= 3));

        List<Integer> filterNums = readIntList("Введите целые числа (фильтр: <= 0): ", false);
        System.out.println("Числа <= 0: " + filter(filterNums, num -> num <= 0));

        List<int[]> filterArrays = readIntArraysList("без положительных чисел");
        List<int[]> filtered = filter(filterArrays, arr -> {
            for (int v : arr) {
                if (v > 0) return false;
            }
            return true;
        });
        System.out.println("Массивов без положительных чисел: " + filtered.size());

        // 3.3 Сокращение
        System.out.println("\n3.3 Сокращение");
        List<String> reduceWords = readOptionalStringList("Введите строки для конкатенации (Enter - пустой список): ");
        System.out.println("Склейка строк: '" + reduce(reduceWords, (s1, s2) -> s1 + s2, () -> "") + "'");

        List<Integer> reduceNums = readIntList("Введите целые числа для суммы (Enter - пустой список): ", true);
        System.out.println("Сумма чисел: " + reduce(reduceNums, Integer::sum, () -> 0));

        List<List<Integer>> nested = readNestedIntLists();
        List<Integer> sizes = map(nested, List::size);
        System.out.println("Суммарное число элементов: " + reduce(sizes, Integer::sum, () -> 0));

        // 3.4 Коллекционирование
        System.out.println("\n3.4 Коллекционирование");
        List<Integer> collectNums = readIntList("Введите целые числа для разделения на +/-: ", false);
        List<List<Integer>> split = collect(
                collectNums,
                () -> List.of(new ArrayList<>(), new ArrayList<>()),
                (acc, num) -> {
                    if (num > 0) acc.get(0).add(num);
                    else if (num < 0) acc.get(1).add(num);
                }
        );
        System.out.println("Положительные и отрицательные: " + split);

        List<String> collectWords = readStringList("Введите строки для группировки по длине и удаления дублей: ");
        Map<Integer, List<String>> byLen = collect(
                collectWords,
                LinkedHashMap::new,
                (map, s) -> map.computeIfAbsent(s.length(), k -> new ArrayList<>()).add(s)
        );
        System.out.println("Группы по длине: " + byLen.values());

        Set<String> unique = collect(
                collectWords,
                LinkedHashSet::new,
                Set::add
        );
        System.out.println("Уникальные строки: " + unique);

        sc.close();
    }
}