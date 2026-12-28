import javax.swing.*;

public class StitchQ extends JFrame {

    static final String[] TIERS = {
        "Economy", "Standard", "Premium"
    };

    static final String[] STAGES = {
        "Cutting", "Tailoring",
        "Quality Check", "Ready to Ship"
    };

    static class Customer {
        String id, name, city, phone;

        Customer(String id, String name,
                 String city, String phone) {
            this.id = id;
            this.name = name;
            this.city = city;
            this.phone = phone;
        }
    }

    static class BST<T> {

        private class Node {
            String key;
            T value;
            Node left, right;

            Node(String key, T value) {
                this.key = key;
                this.value = value;
            }
        }

        private Node root;
        private int size = 0;

        boolean insert(String key, T value) {

            if (root == null) {
                root = new Node(key, value);
                size++;
                return true;
            }

            Node cur = root;

            while (true) {

                int c = key.compareToIgnoreCase(cur.key);

                if (c == 0)
                    return false;

                if (c < 0) {
                    if (cur.left == null) {
                        cur.left = new Node(key, value);
                        size++;
                        return true;
                    }
                    cur = cur.left;
                } else {
                    if (cur.right == null) {
                        cur.right = new Node(key, value);
                        size++;
                        return true;
                    }
                    cur = cur.right;
                }
            }
        }

    } // End of BST class

} // End of StitchQ class