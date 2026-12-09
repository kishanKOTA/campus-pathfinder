import java.util.ArrayList;
import java.util.List;
import java.util.LinkedList;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

/**
 * This class implements HashtableMap using chaining for collision resolution.
 * and also dynamically resizes when the load factor reaches 0.75 
 *
 * @param <KeyType> the type of keys maintained by this map
 * @param <ValueType> the type of mapped values
 */

public class HashtableMap<KeyType, ValueType> implements MapADT<KeyType, ValueType> {

    /**
     * nested class to store key-value pairs
     */
    protected class Pair {
        public KeyType key;
        public ValueType value;
        
        public Pair(KeyType key, ValueType value) {
            this.key = key;
            this.value = value;
        }
    }
    
    // The array which stores our key-value pairs using chaining
    protected LinkedList<Pair>[] table;
    // Number of key-value pairs in the hashtable
    private int size; 
    // Load factor threshold for triggering resize
    private static final double LOAD_FACTOR_THRESHOLD = 0.75;

    /**
     * Constructor with specified initial capacity
     * @param capacity the initial capacity of the hashtable
     * @throws IllegalArgumentException if capacity is less than or equal to 0
     */
    @SuppressWarnings("unchecked")
    public HashtableMap(int capacity) {
        // if capacity is less than or equal to 0 it throws illegalArgumentException
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be > 0");
        }
        this.size = 0;
        // Creating a raw array and cast
        this.table = (LinkedList<Pair>[]) new LinkedList[capacity];
    }

    /**
     * No-args constructor with default capacity of 8
     */
    public HashtableMap() {
        this(8);
    }

    /**
     * Computes the index for a given key based on table length
     * @param key the key to hash
     * @return the index in the table
     */
    private int getIndex(KeyType key) {
        return Math.abs(key.hashCode()) % table.length;
    }

    /**
     * Inserts a key-value pair without checking load factor.
     * This is used ONLY during resize when rehashing.
     * @param key the key to insert or update
     * @param value the value to associate with the key
     */
    private void putWithoutResize(KeyType key, ValueType value) {
        int index = getIndex(key);
        
        // Creating the bucket if null
        if (table[index] == null) {
            table[index] = new LinkedList<>();
        }
        
        // Check if key already exists and update if exists
        for (Pair pair : table[index]) {
            if (pair.key.equals(key)) {
                pair.value = value;
                return;
            }
        }

        // inserting new pair
        table[index].add(new Pair(key, value));
        size++;
   }
   

    /**
     * Helper method to resize and rehash the table when load factor exceeds threshold
     */
    @SuppressWarnings("unchecked")
    private void resize() {
        // Save old table
        LinkedList<Pair>[] oldTable = table;
        
        // Double the capacity
        table = (LinkedList<Pair>[]) new LinkedList[oldTable.length * 2];
        
        // Reset size to 0 (will be incremented during rehashing)
        size = 0;
        
        // Rehash all existing key-value pairs
        for (int i = 0; i < oldTable.length; i++) {
            if (oldTable[i] != null) {
                for (Pair pair : oldTable[i]) {
                    // Reinsert each pair using putWithoutResize
                    putWithoutResize(pair.key, pair.value);
                }
            }
        }
    }
    
    /**
     * This method adds a new key-value pair to this collection.
     * @param key the key of the key,value pair
     * @param value the value that key maps to
     * @throws IllegalArgumentException if key already maps to a value
     * @throws NullPointerException if key is null
     */
    @Override
    public void put(KeyType key, ValueType value) throws IllegalArgumentException {
        if (key == null) {
            throw new NullPointerException("Key cannot be null");
        }
        
        // Checking if key already exists - must throw exception per MapADT
        if (containsKey(key)) {
            throw new IllegalArgumentException("Key already exists");
        }
        
        // Checking if we need to resize BEFORE inserting
        // Resizeing if adding one more element would meet or exceed threshold
        if (((double)(size + 1) / table.length) >= LOAD_FACTOR_THRESHOLD) {
            resize();
        }
        
        int index = getIndex(key);
        
        // Initialize the linked list at this index if it doesn't exist
        if (table[index] == null) {
            table[index] = new LinkedList<>();
        }
        
        // Add new key-value pair
        table[index].add(new Pair(key, value));
        size++;
    }
    
    /**
     * This method checks whether a key maps to a value in this collection.
     * @param key the key to check
     * @return true if the key maps to a value, false otherwise
     * @throws NullPointerException if key is null
     */
    @Override
    public boolean containsKey(KeyType key) {
        if (key == null) {
            throw new NullPointerException("Key cannot be null");
        }
        
        int index = getIndex(key);
        
        // Check if the bucket exists
        if (table[index] == null) {
            return false;
        }
        
        // Search through the chain at this index
        for (Pair pair : table[index]) {
            if (pair.key.equals(key)) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * This method retrieves the specific value that a key maps to.
     * @param key the key to look up
     * @return the value that key maps to
     * @throws NoSuchElementException when key is not stored in this collection
     * @throws NullPointerException if key is null
     */
    @Override
    public ValueType get(KeyType key) throws NoSuchElementException {
        if (key == null) {
            throw new NullPointerException("Key cannot be null");
        }
        
        int index = getIndex(key);
        
        // Check if the bucket exists
        if (table[index] == null) {
            throw new NoSuchElementException("Key not found");
        }
        
        // Search through the chain at this index
        for (Pair pair : table[index]) {
            if (pair.key.equals(key)) {
                return pair.value;
            }
        }
        
        throw new NoSuchElementException("Key not found");
    }
    
    /**
     * Remove the mapping for a key from this collection.
     * @param key the key whose mapping to remove
     * @return the value that the removed key mapped to
     * @throws NoSuchElementException when key is not stored in this collection
     * @throws NullPointerException if key is null
     */
    @Override
    public ValueType remove(KeyType key) throws NoSuchElementException {
        if (key == null) {
            throw new NullPointerException("Key cannot be null");
        }
        
        int index = getIndex(key);
        
        // Check if the bucket exists
        if (table[index] == null) {
            throw new NoSuchElementException("Key not found");
        }
        
        // Search through the chain and remove if found
        for (int i = 0; i < table[index].size(); i++) {
            Pair pair = table[index].get(i);
            if (pair.key.equals(key)) {
                ValueType value = pair.value;
                table[index].remove(i);
                size--;
                return value;
            }
        }
        
        throw new NoSuchElementException("Key not found");
    }
    
    /**
     * Removes all key,value pairs from this collection without changing the
     * capacity of the underlying array.
     */
    @SuppressWarnings("unchecked")
    @Override
    public void clear() {
        int currentCapacity = table.length;
        table = (LinkedList<Pair>[]) new LinkedList[currentCapacity];
        size = 0;
    }
    
    /**
     * Retrieves the number of keys stored in this collection.
     * @return the number of keys stored in this collection
     */
    @Override
    public int getSize() {
        return size;
    }
    
    /**
     * Retrieves this collection's capacity.
     * @return the size of the underlying array for this collection
     */
    @Override
    public int getCapacity() {
        return table.length;
    }
    
    @Override
    public List<KeyType> getKeys() {
         List<KeyType> keys = new ArrayList<>();

         for (int i = 0; i < table.length; i++) {
              if (table[i] != null) {
                   for (Pair pair : table[i]) {
                       keys.add(pair.key);
            }
        }
    }

        return keys;
}


    /**
     * Tests basic put and get operations with various data types.
     * Verifies that put throws IllegalArgumentException for duplicate keys.
     */
    @Test
    public void testPutAndGet() {
        HashtableMap<String, Integer> map = new HashtableMap<>();
        
        // Put a new key-value pair
        map.put("one", 1);
        
        // Check that we can retrieve it
        Assertions.assertEquals(1, map.get("one"), "Failed to retrieve correct value for 'one'");
        Assertions.assertEquals(1, map.getSize(), "Size should be 1 after one insertion");
        
        // Attempt to update existing key should throw IllegalArgumentException
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            map.put("one", 100);
        }, "put() should throw IllegalArgumentException for duplicate key");
        
        // Add more pairs
        map.put("two", 2);
        map.put("three", 3);
        
        // Verify all values
        Assertions.assertEquals(1, map.get("one"), "Value for 'one' should be 1");
        Assertions.assertEquals(2, map.get("two"), "Value for 'two' should be 2");
        Assertions.assertEquals(3, map.get("three"), "Value for 'three' should be 3");
        Assertions.assertEquals(3, map.getSize(), "Size should be 3 after three insertions");
    }
    
    /**
     * Tests that resize is triggered when load factor reaches 0.75.
     * Verifies that all elements are correctly rehashed after resize.
     */
    @Test
    public void testResizeAndRehashing() {
        // Start with capacity 4 to make testing easier
        HashtableMap<Integer, String> map = new HashtableMap<>(4);
        
        // Initial capacity is 4
        Assertions.assertEquals(4, map.getCapacity(), "Initial capacity should be 4");
        
        // Add elements: load factor 0.75 at size 3 (3/4 = 0.75)
        map.put(1, "one");
        Assertions.assertEquals(4, map.getCapacity(), "Capacity should still be 4 after 1 element");
        
        map.put(2, "two");
        Assertions.assertEquals(4, map.getCapacity(), "Capacity should still be 4 after 2 elements");
        
        // Adding third element brings us to load factor 0.75, should trigger resize
        map.put(3, "three");
        Assertions.assertEquals(8, map.getCapacity(), 
            "Capacity should be 8 after reaching load factor 0.75");
        
        // Verify all values are still accessible after resize/rehashing
        Assertions.assertEquals("one", map.get(1), "Value for key 1 should be 'one' after resize");
        Assertions.assertEquals("two", map.get(2), "Value for key 2 should be 'two' after resize");
        Assertions.assertEquals("three", map.get(3), "Value for key 3 should be 'three' after resize");
        Assertions.assertEquals(3, map.getSize(), "Size should be 3 after resize");
        
        // Add more elements to verify resize chain works
        map.put(4, "four");
        map.put(5, "five");
        map.put(6, "six"); // Should trigger another resize at 6/8 = 0.75
        
        Assertions.assertEquals(16, map.getCapacity(), "Capacity should be 16 after second resize");
        
        // Verify all values still accessible
        for (int i = 1; i <= 6; i++) {
            Assertions.assertTrue(map.containsKey(i), "Should contain key " + i);
        }
    }
    
    /**
     * Tests containsKey method with existing and non-existing keys.
     * Also tests behavior with null keys.
     */
    @Test
    public void testContainsKey() {
        HashtableMap<String, Integer> map = new HashtableMap<>();
        
        // Empty map should not contain any keys
        Assertions.assertFalse(map.containsKey("apple"), "Empty map should not contain 'apple'");
        
        // Add some key-value pairs
        map.put("apple", 5);
        map.put("banana", 10);
        map.put("cherry", 15);
        
        // Check that existing keys are found
        Assertions.assertTrue(map.containsKey("apple"), "Should contain key 'apple'");
        Assertions.assertTrue(map.containsKey("banana"), "Should contain key 'banana'");
        Assertions.assertTrue(map.containsKey("cherry"), "Should contain key 'cherry'");
        
        // Check that non-existing key is not found
        Assertions.assertFalse(map.containsKey("date"), "Should not contain key 'date'");
        
        // Check null key handling - should throw NullPointerException
        Assertions.assertThrows(NullPointerException.class, () -> {
            map.containsKey(null);
        }, "Should throw NullPointerException for null key");
    }
    
    /**
     * Tests remove operation and proper exception throwing.
     * Verifies that remove throws NoSuchElementException when key doesn't exist.
     */
    @Test
    public void testRemove() {
        HashtableMap<String, Integer> map = new HashtableMap<>();
        
        // Add key-value pairs
        map.put("x", 100);
        map.put("y", 200);
        map.put("z", 300);
        
        // Initial size check
        Assertions.assertEquals(3, map.getSize(), "Size should be 3 initially");
        
        // Remove one key
        Integer removedValue = map.remove("y");
        
        // Check removed value is correct
        Assertions.assertEquals(200, removedValue, "Removed value should be 200");
        
        // Check size decreased
        Assertions.assertEquals(2, map.getSize(), "Size should be 2 after one removal");
        
        // Check key no longer exists
        Assertions.assertFalse(map.containsKey("y"), "Key 'y' should not exist after removal");
        
        // Check other keys still exist
        Assertions.assertTrue(map.containsKey("x"), "Key 'x' should still exist");
        Assertions.assertTrue(map.containsKey("z"), "Key 'z' should still exist");
        
        // Test removing non-existent key throws NoSuchElementException
        Assertions.assertThrows(NoSuchElementException.class, () -> {
            map.remove("nonexistent");
        }, "Should throw NoSuchElementException for non-existent key");
        
        // Test removing null key throws NullPointerException
        Assertions.assertThrows(NullPointerException.class, () -> {
            map.remove(null);
        }, "Should throw NullPointerException for null key");
    }
    
    /**
     * Tests clear method and verifies capacity is maintained.
     * Also tests that the map can be reused after clearing.
     */
    @Test
    public void testClearAndReuse() {
        HashtableMap<String, String> map = new HashtableMap<>();
        
        // Add multiple key-value pairs
        map.put("first", "A");
        map.put("second", "B");
        map.put("third", "C");
        
        Assertions.assertEquals(3, map.getSize(), "Size should be 3 after insertions");
        int capacityBeforeClear = map.getCapacity();
        
        // Clear the map
        map.clear();
        
        // Check that size is 0
        Assertions.assertEquals(0, map.getSize(), "Size should be 0 after clear");
        
        // Check that capacity is maintained
        Assertions.assertEquals(capacityBeforeClear, map.getCapacity(), 
            "Capacity should be maintained after clear");
        
        // Check that keys no longer exist
        Assertions.assertFalse(map.containsKey("first"), "Should not contain 'first' after clear");
        
        // Verify we can add new elements after clear
        map.put("new", "value");
        Assertions.assertEquals(1, map.getSize(), "Size should be 1 after adding to cleared map");
        Assertions.assertEquals("value", map.get("new"), "Should be able to retrieve new value");
    }
}
