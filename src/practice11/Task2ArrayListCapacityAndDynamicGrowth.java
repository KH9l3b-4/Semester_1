package practice11;

/**
 * Завдання 2
 * Демонструє основні механізми динамічного розширення буфера в ArrayList.
 */
public class Task2ArrayListCapacityAndDynamicGrowth {

    public static void main(String[] args) {
        var emulator = new CustomArrayCapacityEmulator<String>();
        // var raw = new ArrayList<>(); // Без явного типу це ArrayList<Object>.

        System.out.println("================ ЕМУЛЯТОР ВНУТРІШНЬОЇ БУДОВИ ARRAYLIST (ПІД КАПОТОМ) ================");
        System.out.printf("[ІНІЦІАЛІЗАЦІЯ]: size = %d | capacity = %d%n",
                emulator.size(), emulator.getCapacity());

        System.out.println("\n--- Додавання 35 елементів у список ---");
        int previousCapacity = emulator.getCapacity();
        for (int i = 1; i <= 35; i++) {
            emulator.add("Block-" + i);
            if (emulator.getCapacity() != previousCapacity) {
                System.out.printf("  [GROW #%d] Додавання %d-го елемента: %d -> %d "
                                + "(System.arraycopy скопіював %d ел.)%n",
                        emulator.getResizeCount(), i, previousCapacity,
                        emulator.getCapacity(), previousCapacity);
                previousCapacity = emulator.getCapacity();
            }
        }
        System.out.printf("Стан після додавання 35 елементів: size = %d | capacity = %d "
                        + "(Вільний резерв: %d комірок null)%n",
                emulator.size(), emulator.getCapacity(), emulator.getCapacity() - emulator.size());

        System.out.println("\n--- Тестування вставки add(0, 'HEADER') та видалення remove(5) ---");
        emulator.add(0, "HEADER");
        System.out.println("  -> Вставлено 'HEADER' на індекс 0 (зсунуто 35 елементів)");
        String removed = emulator.remove(5);
        System.out.printf("  -> Видалено елемент '%s' з індексу 5 (хвіст занулено для GC)%n", removed);
        System.out.printf("  Поточний стан: size = %d | capacity = %d | Перший: '%s' | Останній: '%s'%n",
                emulator.size(), emulator.getCapacity(), emulator.get(0), emulator.get(emulator.size() - 1));

        System.out.println("\n--- Оптимізація пам'яті trimToSize() ---");
        emulator.trimToSize();
        System.out.printf("  -> Буфер стиснуто до Object[%d]%n", emulator.getCapacity());
        System.out.printf("  Фінальна телеметрія: size = %d | capacity = %d | Кількість розширень: %d | "
                        + "Скопійовано елементів: %d%n",
                emulator.size(), emulator.getCapacity(), emulator.getResizeCount(),
                emulator.getTotalElementsCopied());
        System.out.println("=====================================================================================");
    }
}

/** A small generic list backed by an Object[] buffer. */
class CustomArrayCapacityEmulator<E> {
    private static final int DEFAULT_CAPACITY = 10;

    private Object[] elementData;
    private int size;
    private int resizeCount;
    private int totalElementsCopied;

    CustomArrayCapacityEmulator() {
        elementData = new Object[DEFAULT_CAPACITY];
    }

    private void ensureCapacityInternal() {
        if (size != elementData.length) {
            return;
        }

        int oldCapacity = elementData.length;
        int newCapacity = oldCapacity + (oldCapacity >> 1);
        Object[] newBuffer = new Object[newCapacity];
        System.arraycopy(elementData, 0, newBuffer, 0, size);
        elementData = newBuffer;
        resizeCount++;
        totalElementsCopied += size;
    }

    public void add(E element) {
        ensureCapacityInternal();
        elementData[size++] = element;
    }

    public void add(int index, E element) {
        checkPositionIndex(index);
        ensureCapacityInternal();
        System.arraycopy(elementData, index, elementData, index + 1, size - index);
        elementData[index] = element;
        size++;
    }

    @SuppressWarnings("unchecked")
    public E remove(int index) {
        checkElementIndex(index);
        E oldElement = (E) elementData[index];
        int numMoved = size - index - 1;
        if (numMoved > 0) {
            System.arraycopy(elementData, index + 1, elementData, index, numMoved);
        }
        elementData[--size] = null;
        return oldElement;
    }

    @SuppressWarnings("unchecked")
    public E get(int index) {
        checkElementIndex(index);
        return (E) elementData[index];
    }

    @SuppressWarnings("unchecked")
    public E set(int index, E element) {
        checkElementIndex(index);
        E oldElement = (E) elementData[index];
        elementData[index] = element;
        return oldElement;
    }

    public int size() {
        return size;
    }

    public int getCapacity() {
        return elementData.length;
    }

    public int getResizeCount() {
        return resizeCount;
    }

    public int getTotalElementsCopied() {
        return totalElementsCopied;
    }

    public void trimToSize() {
        if (elementData.length == size) {
            return;
        }
        Object[] trimmedBuffer = new Object[size];
        System.arraycopy(elementData, 0, trimmedBuffer, 0, size);
        elementData = trimmedBuffer;
    }

    private void checkElementIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", size: " + size);
        }
    }

    private void checkPositionIndex(int index) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", size: " + size);
        }
    }
}
