
public class SelectionSorter {

    public static void sortByCity(Order[] orders, CustomerManager customerManager) {
        if (orders == null || customerManager == null || orders.length < 2) {
            return;
        }

        quickSort(orders, 0, orders.length - 1, customerManager);
    }

    private static void quickSort(Order[] orders, int low, int high,
                                  CustomerManager customerManager) {
        if (low < high) {
            int pivotIndex = partition(orders, low, high, customerManager);

            quickSort(orders, low, pivotIndex - 1, customerManager);
            quickSort(orders, pivotIndex + 1, high, customerManager);
        }
    }

    private static int partition(Order[] orders, int low, int high,
                                 CustomerManager customerManager) {
        String pivot = getCity(orders[high], customerManager);

        int i = low - 1;

        for (int j = low; j < high; j++) {
            String city = getCity(orders[j], customerManager);

            if (city.compareToIgnoreCase(pivot) <= 0) {
                i++;

                Order temp = orders[i];
                orders[i] = orders[j];
                orders[j] = temp;
            }
        }

        Order temp = orders[i + 1];
        orders[i + 1] = orders[high];
        orders[high] = temp;

        return i + 1;
    }

    private static String getCity(Order order, CustomerManager customerManager) {
        Customer customer = customerManager.findCustomer(order.getCustomerId());

        return customer == null ? "Unknown" : customer.getCity();
    }
}
