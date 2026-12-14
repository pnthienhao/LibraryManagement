package lms.model;

import java.io.Serializable;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 * Shopping cart kept in the session: bookId -> CartItem. (LinkedHashMap is a
 * HashMap that remembers insertion order.)
 */
public class Cart implements Serializable {

    private final HashMap<Integer, CartItem> items = new LinkedHashMap<>();

    public void add(BookDto book, int quantity) {
        CartItem item = items.get(book.getId());
        if (item == null) {
            items.put(book.getId(), new CartItem(book.getId(), book.getTitle(), book.getAuthor(), book.getPrice(), quantity));
        } else {
            item.setQuantity(item.getQuantity() + quantity);
        }
    }

    /**
     * quantity <= 0 removes the item.
     */
    public void update(int bookId, int quantity) {
        if (quantity <= 0) {
            items.remove(bookId);
        } else if (items.containsKey(bookId)) {
            items.get(bookId).setQuantity(quantity);
        }
    }

    public CartItem get(int bookId) {
        return items.get(bookId);
    }

    public Collection<CartItem> getItems() {
        return items.values();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public void clear() {
        items.clear();
    }

    public int getCount() {
        int n = 0;
        for (CartItem i : items.values()) {
            n += i.getQuantity();
        }
        return n;
    }

    public long getTotal() {
        long t = 0;
        for (CartItem i : items.values()) {
            t += i.getSubtotal();
        }
        return t;
    }
}
