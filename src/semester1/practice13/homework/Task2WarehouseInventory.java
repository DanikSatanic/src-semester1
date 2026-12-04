package semester1.practice13.homework;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

class Product {
    private String sku;
    private String name;
    private double price;

    public Product(String sku, String name, double price) {
        if (price <= 0) {
            throw new IllegalArgumentException("Ціна має бути більшою за 0: " + price);
        }
        this.sku = sku;
        this.name = name;
        this.price = price;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return sku + " (" + name + ", " + String.format("%.2f", price) + " грн)";
    }
}

class Warehouse {
    private HashMap<String, Product> catalog = new HashMap<>();
    private HashMap<String, Integer> stock = new HashMap<>();

    public boolean addProduct(Product p, int initialQty) {
        if (p == null || initialQty < 0 || catalog.containsKey(p.getSku())) {
            return false;
        }
        catalog.put(p.getSku(), p);
        stock.put(p.getSku(), initialQty);
        return true;
    }

    public boolean restock(String sku, int amount) {
        if (!catalog.containsKey(sku) || amount <= 0) {
            return false;
        }
        stock.put(sku, stock.getOrDefault(sku, 0) + amount);
        return true;
    }

    public boolean sell(String sku, int qty) {
        int current = stock.getOrDefault(sku, 0);
        if (qty <= 0 || current < qty) {
            return false;
        }
        stock.put(sku, current - qty);
        return true;
    }

    public int removeOutOfStock() {
        int removed = 0;
        Iterator<Map.Entry<String, Integer>> it = stock.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> entry = it.next();
            if (entry.getValue() == 0) {
                catalog.remove(entry.getKey());
                it.remove();
                removed++;
            }
        }
        return removed;
    }

    public double getTotalInventoryValue() {
        double total = 0;
        for (Map.Entry<String, Integer> entry : stock.entrySet()) {
            total += catalog.get(entry.getKey()).getPrice() * entry.getValue();
        }
        return total;
    }

    public Product findProduct(String sku) {
        return catalog.get(sku);
    }

    public HashMap<String, Integer> getStockCopy() {
        return new HashMap<>(stock);
    }
}

public class Task2WarehouseInventory {
    public static void main(String[] args) {
        System.out.println("================ 📦 СКЛАД ТОВАРІВ (WAREHOUSE) ================");
        Warehouse warehouse = new Warehouse();
        warehouse.addProduct(new Product("SKU-1", "Ноутбук Lenovo", 28000.0), 3);
        warehouse.addProduct(new Product("SKU-2", "Мишка Logitech", 1200.0), 5);
        warehouse.addProduct(new Product("SKU-3", "Клавіатура Keychron", 3500.0), 2);
        warehouse.addProduct(new Product("SKU-4", "Кабель USB-C", 250.0), 4);
        System.out.printf("Початкова вартість складу (%d позиції): %.2f грн%n",
                warehouse.getStockCopy().size(), warehouse.getTotalInventoryValue());

        System.out.println();
        System.out.println("--- Операції руху товарів ---");
        if (warehouse.restock("SKU-2", 3)) {
            System.out.println("  ➕ Поповнення SKU-2 (+3 шт.) -> залишок: " + left(warehouse, "SKU-2"));
        }
        trySell(warehouse, "SKU-1", 1);
        trySell(warehouse, "SKU-3", 2);
        trySell(warehouse, "SKU-4", 10);
        trySell(warehouse, "SKU-4", 4);

        ArrayList<String> empty = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : warehouse.getStockCopy().entrySet()) {
            if (entry.getValue() == 0) {
                empty.add(entry.getKey());
            }
        }

        System.out.println();
        System.out.println("--- Очищення нульових залишків через Iterator ---");
        int removed = warehouse.removeOutOfStock();
        System.out.println("  🗑️ Видалено позицій із залишком 0: " + removed + " (" + String.join(", ", empty) + ")");
        HashMap<String, Integer> stockCopy = warehouse.getStockCopy();
        System.out.println("  • Активних позицій залишилось: " + stockCopy.size());
        for (Map.Entry<String, Integer> entry : stockCopy.entrySet()) {
            Product p = warehouse.findProduct(entry.getKey());
            System.out.printf("  • %s (%s): %d шт. x %.2f = %.2f грн%n", p.getSku(), p.getName(),
                    entry.getValue(), p.getPrice(), p.getPrice() * entry.getValue());
        }
        System.out.printf("  💰 Підсумкова вартість складу: %.2f грн%n", warehouse.getTotalInventoryValue());
        System.out.println("==============================================================");
    }

    private static int left(Warehouse warehouse, String sku) {
        return warehouse.getStockCopy().getOrDefault(sku, 0);
    }

    private static void trySell(Warehouse warehouse, String sku, int qty) {
        if (warehouse.sell(sku, qty)) {
            System.out.println("  ✅ Продаж " + sku + " (-" + qty + " шт.)     -> залишок: " + left(warehouse, sku));
        } else {
            System.out.println("  ⚠️ Відхилено продаж " + sku + " (" + qty + " шт.) — на складі лише "
                    + left(warehouse, sku) + " шт.!");
        }
    }
}
