import java.util.ArrayList;
import java.util.List;

import javax.swing.*;

public class StitchQ extends JFrame {

    static final String[] TIERS = {
        "Economy", "Standard", "Premium"
    };

    static final String[] STAGES = {
        "Cutting", "Tailoring",
        "Quality Check", "Ready to Ship"
    };
// ZOUFISHA - PUSH 2
// ORDER BINARY SEARCH TREE

static BST<Order> orderTree = new BST<>();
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

        // Push 4 - BST Insertion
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

        // Push 5 - BST Search
        T search(String key) {

            Node cur = root;

            while (cur != null) {

                int c = key.compareToIgnoreCase(cur.key);

                if (c == 0)
                    return cur.value;

                if (c < 0)
                    cur = cur.left;
                else
                    cur = cur.right;
            }

            return null;
        }
List<T> inOrder() {
    List<T> result = new ArrayList<>();
    inOrderHelper(root, result);
    return result;
}

private void inOrderHelper(Node node, List<T> result) {
    if (node == null) {
        return;
    }

    inOrderHelper(node.left, result);
    result.add(node.value);
    inOrderHelper(node.right, result);
}
    } // End of BST class
    // ZOUFISHA - PUSH 1: ORDER CLASS

    static class Order {
        String id;
        String customerId;
        String city;
        String garment;
        String tier;
        String stage;
        String deadline;

        int quantity;

        double total;
        double advance;
        double finalPaid;

        Order(String id, String customerId,
              String city, String garment,
              String tier, int quantity,
              double total, String deadline,
              String stage, double advance,
              double finalPaid) {

            this.id = id;
            this.customerId = customerId;
            this.city = city;
            this.garment = garment;
            this.tier = tier;
            this.quantity = quantity;
            this.total = total;
            this.deadline = deadline;
            this.stage = stage;
            this.advance = advance;
            this.finalPaid = finalPaid;
        }

        double balance() {
            return Math.max(0, total - advance - finalPaid);
        }
    }
    
static boolean addOrderToTree(Order order) {
    return orderTree.insert(order.id, order);
}

static Order searchOrderInTree(String orderId) {
    return orderTree.search(orderId);
}

static List<Order> getOrdersInSortedOrder() {
    return orderTree.inOrder();
}
// ZOUFISHA - PUSH 3: PAYMENT MANAGEMENT

static boolean recordPayment(String orderId, double amount) {

    Order order = searchOrderInTree(orderId);

    if (order == null) {
        return false;
    }

    if (amount <= 0 || amount > order.balance()) {
        return false;
    }

    order.finalPaid += amount;

    return true;
}
// ZOUFISHA - PUSH 6: SELECT AN ORDER

Order selectedOrder() {

    int row = orderTable.getSelectedRow();

    if (row < 0) {
        info("Select an order from the Orders table first.");
        return null;
    }

    String id = (String) orderTable.getValueAt(row, 0);

    return findOrder(id);
}
} // End of StitchQ class
