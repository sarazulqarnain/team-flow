import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.awt.BorderLayout;
import java.util.Comparator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class StitchQ extends JFrame {

    // MEMBER 4 - PUSH 1: GUI VARIABLES

// Main panels
JPanel mainPanel;
JPanel customerPanel;
JPanel orderPanel;

// Customer table
JTable customerTable;
DefaultTableModel customerModel;

// Order table
JTable orderTable;
DefaultTableModel orderModel;

// Search fields
JTextField customerSearchField;
JTextField orderSearchField;

// Dashboard labels
JLabel totalOrdersLabel;
JLabel totalCustomersLabel;
JLabel pendingPaymentsLabel;
// MEMBER 4 - PUSH 2: MAIN CONSTRUCTOR

public StitchQ() {

    setTitle("StitchQ - Order Management System");

    setSize(1100, 700);

    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

    setLocationRelativeTo(null);

    mainPanel = new JPanel();
    mainPanel.setLayout(new BorderLayout());

    add(mainPanel);

    setVisible(true);
}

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
// MEMBER 2 - PUSH 5: FIND ORDER

static Order findOrder(String id) {
    return searchOrderInTree(id);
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
// GUI INFORMATION MESSAGE
void info(String message) {
    JOptionPane.showMessageDialog(this, message);
}


// ZOUFISHA - PUSH 7: RECORD PAYMENT (GUI)

void recordPayment() {
    Order o = selectedOrder();
    if (o == null) return;

    String[] types = {"Advance Deposit", "Final Payment"};
    JComboBox<String> type = new JComboBox<>(types);
    JTextField amount = new JTextField();

    Object[] fields = {
        "Order: " + o.id + " | Current Balance: " + o.balance(),
        "Payment Type:", type,
        "Amount:", amount
    };

    if (JOptionPane.showConfirmDialog(
            this, fields, "Record Payment",
            JOptionPane.OK_CANCEL_OPTION)
            == JOptionPane.OK_OPTION) {
        try {
            double a = Double.parseDouble(amount.getText().trim());

            if (a <= 0 || a > o.balance() + 0.001) {
                JOptionPane.showMessageDialog(
                    this,
                    "Payment must be positive and cannot exceed the pending balance."
                );
                return;
            }

            boolean adv = type.getSelectedIndex() == 0;

            if (adv)
                o.advance += a;
            else
                o.finalPaid += a;

            saveData();
            refreshAll();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this, "Enter a valid numeric payment amount."
            );
        }
    }
}

// MEMBER 4 - SAVE ORDER DATA

void saveData() {
    try (PrintWriter writer =
            new PrintWriter(new FileWriter("orders.txt"))) {

        for (Order o : orderTree.inOrder()) {
            writer.println(
                o.id + "," +
                o.customerId + "," +
                o.city + "," +
                o.garment + "," +
                o.tier + "," +
                o.quantity + "," +
                o.total + "," +
                o.deadline + "," +
                o.stage + "," +
                o.advance + "," +
                o.finalPaid
            );
        }

    } catch (IOException ex) {
        JOptionPane.showMessageDialog(
            this,
            "Could not save order data: " + ex.getMessage()
        );
    }
}

void refreshAll() {
    // Table refresh will be implemented by Member 4.
}

// ZOUFISHA - PUSH 8: UPDATE PRODUCTION STAGE (GUI)

void updateStage() {
    Order o = selectedOrder();
    if (o == null) return;

    JComboBox<String> s = new JComboBox<>(STAGES);
    s.setSelectedItem(o.stage);

    if (JOptionPane.showConfirmDialog(
            this, s, "Select New Production Stage",
            JOptionPane.OK_CANCEL_OPTION)
            == JOptionPane.OK_OPTION) {

        String ns = (String) s.getSelectedItem();
        o.stage = ns;

        saveData();
        refreshAll();
    }
}
// MEMBER 3 - PUSH 1: QUICK SORT

static <T> void quickSort(T[] a, Comparator<T> cmp) {
    quickSort(a, 0, a.length - 1, cmp);
}
// MEMBER 3 - PUSH 2: RECURSIVE QUICK SORT

static <T> void quickSort(
        T[] a, int low, int high, Comparator<T> cmp) {

    if (low >= high)
        return;

    int p = partition(a, low, high, cmp);

    quickSort(a, low, p - 1, cmp);

    quickSort(a, p + 1, high, cmp);
}
// MEMBER 3 - PUSH 3: PARTITION FUNCTION

static <T> int partition(
        T[] a, int low, int high, Comparator<T> cmp) {

    int mid = low + (high - low) / 2;

    if (cmp.compare(a[mid], a[low]) < 0)
        swap(a, mid, low);

    if (cmp.compare(a[high], a[low]) < 0)
        swap(a, high, low);

    if (cmp.compare(a[high], a[mid]) < 0)
        swap(a, high, mid);

    swap(a, mid, high);

    T pivot = a[high];

    int i = low - 1;

    for (int j = low; j < high; j++) {

        if (cmp.compare(a[j], pivot) <= 0) {
            i++;
            swap(a, i, j);
        }
    }

    swap(a, i + 1, high);

    return i + 1;
}
// MEMBER 3 - PUSH 4: SWAP FUNCTION

static <T> void swap(T[] a, int i, int j) {

    T t = a[i];

    a[i] = a[j];

    a[j] = t;
}
// MEMBER 3 - PUSH 5: PRODUCTION PRIORITY SORTING

Order[] priorityOrders() {

    List<Order> open = new ArrayList<>();

    for (Order o : orderTree.inOrder()) {

        if (!o.stage.equals("Ready to Ship"))
            open.add(o);
    }

    Order[] a = open.toArray(new Order[0]);

    quickSort(a, this::comparePriority);

    return a;
}
// MEMBER 3 - PUSH 6: DEADLINE AND TIER COMPARISON

int comparePriority(Order a, Order b) {

    int d = a.deadline.compareTo(b.deadline);

    if (d != 0)
        return d;

    int t = tierRank(b.tier) - tierRank(a.tier);

    if (t != 0)
        return t;

    return a.id.compareToIgnoreCase(b.id);
}

int tierRank(String t) {

    if (t.equals("Premium"))
        return 3;

    if (t.equals("Standard"))
        return 2;

    return 1;
}
// MEMBER 3 - PUSH 7: SHIPMENT SORTING

Order[] shipmentOrders() {

    Order[] a = orderTree.inOrder()
                         .toArray(new Order[0]);

    quickSort(a, (x, y) -> {

        int c = x.city.compareToIgnoreCase(y.city);

        if (c != 0)
            return c;

        c = x.deadline.compareTo(y.deadline);

        if (c != 0)
            return c;

        return x.id.compareToIgnoreCase(y.id);
    });

    return a;
}
// MEMBER 3 - PUSH 8: SHOW URGENT ORDER

void showUrgent() {

    Order[] sorted = priorityOrders();

    if (sorted.length > 0) {

        Order o = sorted[0];

        info("Next urgent order:\nOrder ID: " + o.id +
             "\nCity: " + o.city +
             "\nTier: " + o.tier +
             "\nDeadline: " + o.deadline +
             "\nStage: " + o.stage);

        return;
    }

    info("Production queue is empty. All orders are Ready to Ship.");
}
} // End of StitchQ class
