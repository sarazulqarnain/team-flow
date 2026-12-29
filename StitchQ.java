import java.io.File;
import java.io.FileWriter;
import java.io.FileReader;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;

import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class StitchQ extends JFrame {

 // MEMBER 4 - PUSH 1: GUI VARIABLES

// Main panel (used by the current constructor)
JPanel mainPanel;

// File paths
final File customerFile = new File("stitchq_customers.csv");
final File orderFile = new File("stitchq_orders.csv");

// Tables
JTable customerTable, orderTable;
JTable queueTable, shipmentTable;

// Table models
DefaultTableModel customerModel, orderModel;
DefaultTableModel queueModel, shipmentModel;

// Dashboard labels
JLabel totalOrdersLabel, activeLabel;
JLabel shippedLabel, balanceLabel, urgentLabel;

// Heading font
static Font mainHeading(int size) {
    return new Font("Serif", Font.BOLD | Font.ITALIC, size);
}
// MEMBER 4 - PUSH 2: MAIN CONSTRUCTOR

// MEMBER 4 - PUSH 2: MAIN WINDOW

public StitchQ() {

    super("StitchQ - Wholesale Garment Management");

    loadData();

    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

    setSize(1120, 720);

    setMinimumSize(new Dimension(950, 620));

    setLocationRelativeTo(null);

    getContentPane().setBackground(
        new Color(245, 247, 250));

    setLayout(new BorderLayout(10, 10));

    add(header(), BorderLayout.NORTH);

    JTabbedPane tabs = new JTabbedPane();

    tabs.setFont(mainHeading(15));

    tabs.addTab("Dashboard", dashboard());
    tabs.addTab("Customers", customersPanel());
    tabs.addTab("Orders", ordersPanel());
    tabs.addTab("Production Queue", queuePanel());
    tabs.addTab("Shipment Planner", shipmentPanel());

    add(tabs, BorderLayout.CENTER);

    refreshAll();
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
static BST<Customer> customerTree = new BST<>();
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
        int size() {
            return size;
}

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


// MEMBER 4 - PUSH 12: SAVE DATA

void saveData() {

    try (PrintWriter customerWriter = new PrintWriter(new FileWriter(customerFile));
         PrintWriter orderWriter = new PrintWriter(new FileWriter(orderFile))) {

        // Save customers
        for (Customer c : customerTree.inOrder()) {
            customerWriter.println(
                enc(c.id) + ";" +
                enc(c.name) + ";" +
                enc(c.city) + ";" +
                enc(c.phone)
            );
        }

        // Save orders
        for (Order o : orderTree.inOrder()) {
            orderWriter.println(
                enc(o.id) + ";" +
                enc(o.customerId) + ";" +
                enc(o.city) + ";" +
                enc(o.garment) + ";" +
                enc(o.tier) + ";" +
                o.quantity + ";" +
                o.total + ";" +
                enc(o.deadline) + ";" +
                enc(o.stage) + ";" +
                o.advance + ";" +
                o.finalPaid
            );
        }

    } catch (IOException e) {
        error("Could not save data: " + e.getMessage());
    }
}



// MEMBER 4 - PUSH 10: REFRESH ALL

void refreshAll() {
    if (customerModel != null) {
        refreshCustomers();
    }

    if (orderModel != null) {
        refreshOrders();
    }

    if (queueModel != null) {
        refreshQueue();
    }

    if (shipmentModel != null) {
        refreshShipments();
    }

    if (totalOrdersLabel != null) {
        List<Order> orders = orderTree.inOrder();

        int total = orders.size();
        int active = 0;
        int ready = 0;
        double due = 0;

        for (Order o : orders) {
            if (!o.stage.equalsIgnoreCase("Ready to Ship")
                    && !o.stage.equalsIgnoreCase("Shipped")) {
                active++;
            }

            if (o.stage.equalsIgnoreCase("Ready to Ship")) {
                ready++;
            }

            due += o.balance();
        }

        totalOrdersLabel.setText(String.valueOf(total));
        activeLabel.setText(String.valueOf(active));
        shippedLabel.setText(String.valueOf(ready));
        balanceLabel.setText("Rs. " + money(due));
    }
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
// MEMBER 4 - PUSH 3: HEADER

JPanel header() {

    JPanel p = new JPanel(new BorderLayout());

    p.setBackground(new Color(30, 45, 65));

    p.setBorder(BorderFactory.createEmptyBorder(
        16, 20, 16, 20));

    JLabel title = new JLabel("StitchQ");

    title.setForeground(Color.WHITE);
    title.setFont(mainHeading(28));

    JLabel subtitle = new JLabel(
        "Wholesale Garment Order, Payment and Production Management");

    subtitle.setForeground(new Color(220, 228, 238));

    JPanel text = new JPanel(new GridLayout(2, 1));

    text.setOpaque(false);

    text.add(title);
    text.add(subtitle);

    p.add(text, BorderLayout.WEST);

    return p;
    
}
// MEMBER 4 - PUSH 4: DASHBOARD

JPanel dashboard() {

    JPanel p = new JPanel(new BorderLayout(12, 12));

    p.setBorder(BorderFactory.createEmptyBorder(
        18, 18, 18, 18));

    p.setBackground(new Color(245, 247, 250));

    JPanel cards = new JPanel(new GridLayout(2, 2, 12, 12));

    cards.setOpaque(false);

    totalOrdersLabel = cardValue(cards, "Total Orders");

    activeLabel = cardValue(cards, "Orders in Production");

    shippedLabel = cardValue(cards, "Ready to Ship");

    balanceLabel = cardValue(cards, "Total Pending Balance");

    p.add(cards, BorderLayout.NORTH);

    JPanel info = new JPanel(new BorderLayout(8, 8));

    info.setBackground(Color.WHITE);

    info.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(220, 225, 232)),
        BorderFactory.createEmptyBorder(16, 16, 16, 16)));

    urgentLabel = new JLabel(
        "Add orders to see the next priority order.");

    urgentLabel.setFont(new Font("SansSerif", Font.BOLD, 16));

    JLabel priorityHeading = new JLabel("Production Priority");

    priorityHeading.setFont(mainHeading(19));

    info.add(priorityHeading, BorderLayout.NORTH);
    info.add(urgentLabel, BorderLayout.CENTER);

    JButton refresh = new JButton("Refresh Dashboard");

    refresh.addActionListener(e -> refreshAll());

    info.add(refresh, BorderLayout.SOUTH);

    p.add(info, BorderLayout.CENTER);

    return p;
}

JLabel cardValue(JPanel parent, String name) {

    JPanel c = new JPanel(new BorderLayout(4, 8));

    c.setBackground(Color.WHITE);

    c.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(220, 225, 232)),
        BorderFactory.createEmptyBorder(16, 16, 16, 16)));

    JLabel heading = new JLabel(name);

    heading.setForeground(new Color(75, 85, 95));

    JLabel value = new JLabel("0");

    value.setFont(new Font("SansSerif", Font.BOLD, 26));

    value.setForeground(new Color(30, 45, 65));

    c.add(heading, BorderLayout.NORTH);
    c.add(value, BorderLayout.CENTER);

    parent.add(c);

    return value;
}

// MEMBER 4 - PUSH 5: CUSTOMER AND ORDER PANELS

JPanel customersPanel() {
    JPanel p = panel();

    customerModel = model(new String[]{
        "Customer ID", "Name", "City", "Phone"
    });

    customerTable = new JTable(customerModel);
    p.add(new JScrollPane(customerTable), BorderLayout.CENTER);

    JPanel buttons = new JPanel();

    JButton add = new JButton("Add Customer");
    add.addActionListener(e -> addCustomer());

    JButton search = new JButton("Search by ID");
    search.addActionListener(e -> searchCustomer());

    JButton showAll = new JButton("Show All");
    showAll.addActionListener(e -> refreshCustomers());

    buttons.add(add);
    buttons.add(search);
    buttons.add(showAll);

    p.add(buttons, BorderLayout.SOUTH);

    return p;
}

JPanel ordersPanel() {
    JPanel p = panel();

    orderModel = model(new String[]{
        "Order ID", "Customer ID", "City", "Garment",
        "Tier", "Qty", "Total", "Deadline", "Stage",
        "Advance", "Final Paid", "Balance"
    });

    orderTable = new JTable(orderModel);
    p.add(new JScrollPane(orderTable), BorderLayout.CENTER);

    JPanel buttons = new JPanel();

    JButton add = new JButton("Add Preorder");
    add.addActionListener(e -> addOrder());

    JButton stage = new JButton("Update Stage");
    stage.addActionListener(e -> updateStage());

    JButton payment = new JButton("Record Payment");
    payment.addActionListener(e -> recordPayment());

    JButton find = new JButton("Find Order");
    find.addActionListener(e -> findOrder());

    buttons.add(add);
    buttons.add(stage);
    buttons.add(payment);
    buttons.add(find);

    p.add(buttons, BorderLayout.SOUTH);

    return p;
}

// MEMBER 4 - PUSH 6: PRODUCTION AND SHIPMENT PANELS

JPanel queuePanel() {
    JPanel p = panel();

    queueModel = model(new String[]{
        "Priority", "Order ID", "Customer ID", "City",
        "Garment", "Tier", "Quantity", "Deadline",
        "Stage", "Balance"
    });

    queueTable = new JTable(queueModel);
    p.add(new JScrollPane(queueTable), BorderLayout.CENTER);

    JPanel buttons = new JPanel();

    JButton refresh = new JButton("Refresh Queue");
    refresh.addActionListener(e -> refreshQueue());

    JButton urgent = new JButton("Show Urgent Orders");
    urgent.addActionListener(e -> showUrgent());

    buttons.add(refresh);
    buttons.add(urgent);

    p.add(buttons, BorderLayout.SOUTH);

    return p;
}

JPanel shipmentPanel() {
    JPanel p = panel();

    shipmentModel = model(new String[]{
        "City", "Order ID", "Customer ID", "Garment",
        "Quantity", "Deadline", "Stage", "Tier"
    });

    shipmentTable = new JTable(shipmentModel);
    p.add(new JScrollPane(shipmentTable), BorderLayout.CENTER);

    JButton refresh = new JButton("Refresh Shipments");
    refresh.addActionListener(e -> refreshShipments());

    p.add(refresh, BorderLayout.SOUTH);

    return p;
}

JPanel panel() {
    JPanel p = new JPanel(new BorderLayout(10, 10));
    p.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
    p.setBackground(new Color(245, 247, 250));
    return p;
}

DefaultTableModel model(String[] columns) {
    return new DefaultTableModel(columns, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
}

// MEMBER 4 - PUSH 7: CUSTOMER MANAGEMENT

void addCustomer() {
    String id = JOptionPane.showInputDialog(this, "Enter Customer ID:");
    if (id == null || id.trim().isEmpty()) return;

    String name = JOptionPane.showInputDialog(this, "Enter Customer Name:");
    if (name == null || name.trim().isEmpty()) return;

    String city = JOptionPane.showInputDialog(this, "Enter City:");
    if (city == null || city.trim().isEmpty()) return;

    String phone = JOptionPane.showInputDialog(this, "Enter Phone Number:");
    if (phone == null) return;

    id = id.trim();
    name = name.trim();
    city = city.trim();
    phone = phone.trim();

    if (findCustomer(id) != null) {
        error("Customer ID already exists.");
        return;
    }

    Customer c = new Customer(id, name, city, phone);
    customerTree.insert(id, c);

    saveData();
    refreshAll();

    info("Customer added successfully!");
}

void searchCustomer() {
    String id = JOptionPane.showInputDialog(this, "Enter Customer ID to search:");
    if (id == null || id.trim().isEmpty()) return;

    Customer c = findCustomer(id.trim());

    if (c == null) {
        error("Customer not found.");
        return;
    }

    double due = 0;

    for (Order o : orderTree.inOrder()) {
        if (o.customerId.equalsIgnoreCase(c.id)) {
            due += o.balance();
        }
    }

    info(
        "Customer ID: " + c.id +
        "\nName: " + c.name +
        "\nCity: " + c.city +
        "\nPhone: " + c.phone +
        "\nPending Balance: Rs. " + money(due)
    );
}

Customer findCustomer(String id) {
    return customerTree.search(id);
}

// MEMBER 4 - PUSH 8: ORDER CREATION AND SEARCH

void addOrder() {
    if (customerTree.size() == 0) {
        error("Please add a customer first.");
        return;
    }

    String id = JOptionPane.showInputDialog(this, "Enter Order ID:");
    if (id == null || id.trim().isEmpty()) return;
    id = id.trim();

    if (findOrder(id) != null) {
        error("Order ID already exists.");
        return;
    }

    String customerId = JOptionPane.showInputDialog(this, "Enter Customer ID:");
    if (customerId == null || customerId.trim().isEmpty()) return;
    customerId = customerId.trim();

    Customer customer = findCustomer(customerId);

    if (customer == null) {
        error("Customer not found.");
        return;
    }

    String garment = JOptionPane.showInputDialog(this, "Enter Garment Type:");
    if (garment == null || garment.trim().isEmpty()) return;
    garment = garment.trim();

    String quantityText = JOptionPane.showInputDialog(this, "Enter Quantity:");
    if (quantityText == null) return;

    String totalText = JOptionPane.showInputDialog(this, "Enter Total Amount:");
    if (totalText == null) return;

    String deadline = JOptionPane.showInputDialog(
        this,
        "Enter Deadline (YYYY-MM-DD):",
        LocalDate.now().plusDays(7).toString()
    );
    if (deadline == null || deadline.trim().isEmpty()) return;

    JComboBox<String> tierBox = new JComboBox<>(TIERS);
    JComboBox<String> stageBox = new JComboBox<>(STAGES);

    JPanel choices = new JPanel(new GridLayout(2, 2, 8, 8));
    choices.add(new JLabel("Quality Tier:"));
    choices.add(tierBox);
    choices.add(new JLabel("Production Stage:"));
    choices.add(stageBox);

    int choice = JOptionPane.showConfirmDialog(
        this, choices, "Order Details",
        JOptionPane.OK_CANCEL_OPTION
    );

    if (choice != JOptionPane.OK_OPTION) return;

    try {
        int quantity = Integer.parseInt(quantityText.trim());
        double total = Double.parseDouble(totalText.trim());

        if (quantity <= 0 || total <= 0) {
            error("Quantity and amount must be greater than zero.");
            return;
        }

        LocalDate.parse(deadline.trim());

        Order order = new Order(
            id,
            customer.id,
            customer.city,
            garment,
            (String) tierBox.getSelectedItem(),
            quantity,
            total,
            deadline.trim(),
            (String) stageBox.getSelectedItem(),
            0,
            0
        );

        orderTree.insert(id, order);

        saveData();
        refreshAll();

        info("Preorder added successfully!");

    } catch (NumberFormatException e) {
        error("Please enter a valid quantity and amount.");
    } catch (DateTimeParseException e) {
        error("Invalid date. Use YYYY-MM-DD.");
    }
}

void findOrder() {
    String id = JOptionPane.showInputDialog(this, "Enter Order ID:");
    if (id == null || id.trim().isEmpty()) return;

    Order o = findOrder(id.trim());

    if (o == null) {
        error("Order not found.");
        return;
    }

    info(
        "Order ID: " + o.id +
        "\nCustomer ID: " + o.customerId +
        "\nCity: " + o.city +
        "\nGarment: " + o.garment +
        "\nTier: " + o.tier +
        "\nQuantity: " + o.quantity +
        "\nTotal: Rs. " + money(o.total) +
        "\nDeadline: " + o.deadline +
        "\nStage: " + o.stage +
        "\nAdvance: Rs. " + money(o.advance) +
        "\nFinal Paid: Rs. " + money(o.finalPaid) +
        "\nBalance: Rs. " + money(o.balance())
    );
}

// MEMBER 4 - PUSH 9: REFRESH TABLES

void refreshQueue() {
    if (queueModel == null) return;

    queueModel.setRowCount(0);

    Order[] list = priorityOrders();

    int priority = 1;

    for (Order o : list) {
        queueModel.addRow(new Object[]{
            priority++,
            o.id,
            o.customerId,
            o.city,
            o.garment,
            o.tier,
            o.quantity,
            o.deadline,
            o.stage,
            money(o.balance())
        });
    }

    if (urgentLabel != null) {
        if (list.length == 0) {
            urgentLabel.setText("No active production orders.");
        } else {
            Order o = list[0];
            urgentLabel.setText(
                "Next Priority: " + o.id +
                " | " + o.garment +
                " | Deadline: " + o.deadline
            );
        }
    }
}

void refreshShipments() {
    if (shipmentModel == null) return;

    shipmentModel.setRowCount(0);

    for (Order o : shipmentOrders()) {
        shipmentModel.addRow(new Object[]{
            o.city,
            o.id,
            o.customerId,
            o.garment,
            o.quantity,
            o.deadline,
            o.stage,
            o.tier
        });
    }
}

void refreshCustomers() {
    if (customerModel == null) return;

    customerModel.setRowCount(0);

    for (Customer c : customerTree.inOrder()) {
        customerModel.addRow(new Object[]{
            c.id,
            c.name,
            c.city,
            c.phone
        });
    }
}

void refreshOrders() {
    if (orderModel == null) return;

    orderModel.setRowCount(0);

    for (Order o : orderTree.inOrder()) {
        orderModel.addRow(new Object[]{
            o.id,
            o.customerId,
            o.city,
            o.garment,
            o.tier,
            o.quantity,
            money(o.total),
            o.deadline,
            o.stage,
            money(o.advance),
            money(o.finalPaid),
            money(o.balance())
        });
    }
}

// MEMBER 4 - PUSH 11: SEED SAMPLE DATA

void seedData() {

    Customer[] customers = {
        new Customer("C101", "Siddiqui Garments", "Karachi", "03001234567"),
        new Customer("C102", "Al Noor Traders", "Lahore", "03011234567"),
        new Customer("C103", "Royal Collection", "Hyderabad", "03021234567"),
        new Customer("C104", "Fashion House", "Karachi", "03031234567"),
        new Customer("C105", "Madina Clothing", "Islamabad", "03041234567"),
        new Customer("C106", "Classic Apparel", "Multan", "03051234567"),
        new Customer("C107", "Urban Threads", "Lahore", "03061234567"),
        new Customer("C108", "Awan Textiles", "Faisalabad", "03071234567"),
        new Customer("C109", "Elite Garments", "Peshawar", "03081234567"),
        new Customer("C110", "Mehran Wear", "Sukkur", "03091234567")
    };

    int[] insertionOrder = {4, 1, 7, 0, 3, 6, 9, 2, 5, 8};

    for (int index : insertionOrder) {
        Customer c = customers[index];
        customerTree.insert(c.id, c);
    }

    Order[] orders = {
        new Order("O101", "C101", "Karachi", "Shalwar Kameez", "Premium",
            100, 250000, LocalDate.now().plusDays(2).toString(),
            "Cutting", 250000, 0),

        new Order("O102", "C102", "Lahore", "3-Piece Suit", "Standard",
            50, 300000, LocalDate.now().plusDays(3).toString(),
            "Tailoring", 0, 0),

        new Order("O103", "C103", "Hyderabad", "Vest", "Economy",
            80, 120000, LocalDate.now().plusDays(4).toString(),
            "Quality Check", 0, 0),

        new Order("O104", "C104", "Karachi", "Sherwani", "Economy",
            40, 160000, LocalDate.now().plusDays(5).toString(),
            "Cutting", 0, 0),

        new Order("O105", "C105", "Islamabad", "3-Piece Suit", "Premium",
            75, 375000, LocalDate.now().plusDays(6).toString(),
            "Tailoring", 0, 0),

        new Order("O106", "C101", "Karachi", "Shalwar Kameez", "Standard",
            30, 90000, LocalDate.now().plusDays(7).toString(),
            "Quality Check", 0, 0)
    };

    for (Order o : orders) {
        orderTree.insert(o.id, o);
    }

    saveData();
}

// MEMBER 4 - PUSH 13: LOAD DATA

void loadData() {

    if (!customerFile.exists() && !orderFile.exists()) {
        seedData();
        return;
    }

    // Load customers
    if (customerFile.exists()) {
        try (BufferedReader reader = new BufferedReader(
                new FileReader(customerFile))) {

            String line;

            while ((line = reader.readLine()) != null) {
                String[] data = line.split(";", -1);

                if (data.length != 4) continue;

                Customer c = new Customer(
                    dec(data[0]),
                    dec(data[1]),
                    dec(data[2]),
                    dec(data[3])
                );

                customerTree.insert(c.id, c);
            }

        } catch (Exception e) {
            System.err.println("Customer loading error: " + e.getMessage());
        }
    }

    // Load orders
    if (orderFile.exists()) {
        try (BufferedReader reader = new BufferedReader(
                new FileReader(orderFile))) {

            String line;

            while ((line = reader.readLine()) != null) {
                String[] data = line.split(";", -1);

                if (data.length != 11) continue;

                Order o = new Order(
                    dec(data[0]),
                    dec(data[1]),
                    dec(data[2]),
                    dec(data[3]),
                    dec(data[4]),
                    Integer.parseInt(data[5]),
                    Double.parseDouble(data[6]),
                    dec(data[7]),
                    dec(data[8]),
                    Double.parseDouble(data[9]),
                    Double.parseDouble(data[10])
                );

                orderTree.insert(o.id, o);
            }

        } catch (Exception e) {
            System.err.println("Order loading error: " + e.getMessage());
        }
    }
}

// MEMBER 4 - PUSH 14: UTILITY METHODS

String enc(String s) {
    return s.replace("%", "%25")
            .replace(";", "%3B")
            .replace("\n", "%0A");
}

String dec(String s) {
    return s.replace("%0A", "\n")
            .replace("%3B", ";")
            .replace("%25", "%");
}

String money(double v) {
    return String.format("%.2f", v);
}

void error(String s) {
    JOptionPane.showMessageDialog(
        this,
        s,
        "Input Error",
        JOptionPane.ERROR_MESSAGE
    );
}

// MAIN METHOD
public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> new StitchQ().setVisible(true));
}

} // End of StitchQ class
