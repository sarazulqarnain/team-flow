
public class ProductionManager {

    private final OrderManager orderManager;

    private static final String[] STAGES = {
        "Cutting",
        "Stitching",
        "Finishing",
        "Quality Check",
        "Completed"
    };

    public ProductionManager(OrderManager orderManager) {
        this.orderManager = orderManager;
    }

    // Move an order to the next production stage
    public boolean moveToNextStage(String orderId) {
        Order order = orderManager.findOrder(orderId);

        if (order == null) {
            return false;
        }

        int currentIndex = getStageIndex(order.getStage());

        if (currentIndex == -1 || currentIndex == STAGES.length - 1) {
            return false;
        }

        order.setStage(STAGES[currentIndex + 1]);
        return true;
    }

    // Get all orders currently in a particular stage
    public Order[] getOrdersByStage(String stage) {
        Order[] allOrders = orderManager.getAllOrders();
        Order[] result = new Order[allOrders.length];
        int count = 0;

        if (getStageIndex(stage) == -1) {
            return new Order[0];
        }

        for (Order order : allOrders) {
            if (order.getStage().equalsIgnoreCase(stage)) {
                result[count++] = order;
            }
        }

        Order[] filtered = new Order[count];

        for (int i = 0; i < count; i++) {
            filtered[i] = result[i];
        }

        return filtered;
    }

    // Find the position of a production stage
    private int getStageIndex(String stage) {
        if (stage == null) {
            return -1;
        }

        for (int i = 0; i < STAGES.length; i++) {
            if (STAGES[i].equalsIgnoreCase(stage.trim())) {
                return i;
            }
        }

        return -1;
    }

    // Display all production stages
    public String[] getProductionStages() {
        return STAGES.clone();
    }
}
