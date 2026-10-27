package ikar.android.util;

public final class ObjectList<T> {

    public int capacityGrowStep = 2;

    public int size;

    public Object[] items;

    public int capacity;

    public final T peekLast() {
        return getAt(this.size - 1);
    }

    @SuppressWarnings("unchecked")
    public final T getAt(int index) {
        return (T) this.items[index];
    }

    public final void setAt(int index, T item) {
        this.items[index] = item;
    }

    public final void removeAt(int index) {
        this.items[index] = null;
        for (int shiftIndex = index + 1; shiftIndex < this.size; shiftIndex++) {
            this.items[shiftIndex - 1] = this.items[shiftIndex];
        }
        this.size--;
    }

    public final void add(T item) {
        if (this.size + 1 > this.capacity) {
            Object[] expandedItems = new Object[this.capacity + this.capacityGrowStep];
            if (this.capacity > 0) {
                System.arraycopy(this.items, 0, expandedItems, 0, this.capacity);
            }
            this.items = expandedItems;
            this.capacity = this.items.length;
        }
        this.items[this.size] = item;
        this.size++;
    }

    public final void insertAt(T item, int index) {
        if (this.size + 1 > this.capacity) {
            Object[] expandedItems = new Object[this.capacity + this.capacityGrowStep];
            if (this.capacity > 0) {
                System.arraycopy(this.items, 0, expandedItems, 0, this.capacity);
            }
            this.items = expandedItems;
            this.capacity = this.items.length;
        }
        for (int shiftIndex = this.size - 1; shiftIndex >= index; shiftIndex--) {
            this.items[shiftIndex + 1] = this.items[shiftIndex];
        }
        this.items[index] = item;
        this.size++;
    }

    public final void clear() {
        if (this.items != null) {
            for (int clearIndex = 0; clearIndex < this.items.length; clearIndex++) {
                this.items[clearIndex] = null;
            }
            this.items = null;
        }
        this.size = 0;
        this.capacity = 0;
    }

    public final boolean contains(T item) {
        for (int index = 0; index < this.size; index++) {
            if (this.items[index] == item || (item != null && item.equals(this.items[index]))) {
                return true;
            }
        }
        return false;
    }

    public final int indexOf(T item) {
        for (int index = 0; index < this.size; index++) {
            if (this.items[index] == item) {
                return index;
            }
            if (item != null && item.equals(this.items[index])) {
                return index;
            }
        }
        return -1;
    }

    public final boolean remove(T item) {
        int foundIndex = indexOf(item);
        if (foundIndex == -1) {
            return false;
        }
        removeAt(foundIndex);
        return true;
    }

    public final String toString() {
        return super.toString() + ":size=" + this.capacity;
    }
}
