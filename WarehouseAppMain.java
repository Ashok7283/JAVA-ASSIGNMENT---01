package com.warehouse.app;
import java.util.*;

// ---------------- Item Class ----------------
class Item {
    protected String sku;
    protected String name;
    protected double unitPrice;
    protected int qtyOnHand;

    public Item(String sku, String name, double unitPrice, int qtyOnHand) {
        this.sku = sku;
        this.name = name;
        this.unitPrice = unitPrice;
        this.qtyOnHand = qtyOnHand;
    }

    public String getSku() { return sku; }
    public String getName() { return name; }
    public double getUnitPrice() { return unitPrice; }
    public int getQtyOnHand() { return qtyOnHand; }

    public void setQtyOnHand(int qty) {
        if (qty >= 0) this.qtyOnHand = qty;
    }

    public void receive(int qty) {
        if (qty > 0) this.qtyOnHand += qty;
    }

    public void pickPack(int qty) {
        if (qty > 0 && qty <= qtyOnHand) this.qtyOnHand -= qty;
    }

    public void dispatch() {
        System.out.println("Dispatching item: " + name);
    }

    public double shippingCost(double weight) {
        return weight * 1.5; // base cost
    }

    public String toString() {
        return name + " (SKU: " + sku + ", Qty: " + qtyOnHand + ")";
    }
}

// ---------------- FragileItem Class ----------------
class FragileItem extends Item {
    public FragileItem(String sku, String name, double unitPrice, int qtyOnHand) {
        super(sku, name, unitPrice, qtyOnHand);
    }

    @Override
    public void pickPack(int qty) {
        System.out.println("Handle with care: Fragile item.");
        super.pickPack(qty);
    }

    @Override
    public double shippingCost(double weight) {
        return weight * 2.0; // fragile items cost more
    }
}

// ---------------- PerishableItem Class ----------------
class PerishableItem extends Item {
    private int shelfLifeDays;

    public PerishableItem(String sku, String name, double unitPrice, int qtyOnHand, int shelfLifeDays) {
        super(sku, name, unitPrice, qtyOnHand);
        this.shelfLifeDays = shelfLifeDays;
    }

    @Override
    public void pickPack(int qty) {
        System.out.println("Store in cold storage: Perishable item.");
        super.pickPack(qty);
    }

    @Override
    public double shippingCost(double weight) {
        return weight * 2.5; // includes refrigeration
    }
}

// ---------------- Warehouse Class ----------------
class Warehouse {
    private String whId;
    private String location;
    private int capacity;
    private List<Item> inventory;

    public Warehouse(String whId, String location, int capacity) {
        this.whId = whId;
        this.location = location;
        this.capacity = capacity;
        this.inventory = new ArrayList<>();
    }

    public void receiveItem(Item item) {
        inventory.add(item);
        System.out.println("Received item: " + item.getName());
    }

    public void listInventory() {
        System.out.println("\n--- Inventory Snapshot ---");
        for (Item item : inventory) {
            System.out.println(item);
        }
    }

    public Item findItem(String sku) {
        for (Item item : inventory) {
            if (item.getSku().equalsIgnoreCase(sku)) {
                return item;
            }
        }
        return null;
    }

    public List<Item> getInventory() {
        return inventory;
    }
}

// ---------------- Shipment Class ----------------
class Shipment {
    private String shipId;
    private String destination;
    private List<Item> items;
    private String status;
    private String carrier;

    public Shipment(String shipId, String destination, String carrier) {
        this.shipId = shipId;
        this.destination = destination;
        this.carrier = carrier;
        this.status = "CREATED";
        this.items = new ArrayList<>();
    }

    public void addItem(Item item) {
        items.add(item);
    }

    public void dispatch() {
        status = "IN_TRANSIT";
        for (Item item : items) {
            item.dispatch();
        }
    }

    public void updateStatus(String newStatus) {
        this.status = newStatus;
    }

    public String getStatus() {
        return status;
    }

    public void printShipmentDetails() {
        System.out.println("\n--- Shipment " + shipId + " ---");
        System.out.println("Destination: " + destination);
        System.out.println("Carrier: " + carrier);
        System.out.println("Status: " + status);
        System.out.println("Items:");
        for (Item item : items) {
            System.out.println(" - " + item);
        }
    }

    public double calculateShippingCost() {
        double total = 0;
        for (Item item : items) {
            total += item.shippingCost(10); // Assume weight = 10 per item
        }
        return total;
    }

    // ✅ Added getter for item list to avoid private access issue
    public List<Item> getItems() {
        return items;
    }
}

// ---------------- LogisticsService Class ----------------
class LogisticsService {
    public void inbound(Warehouse warehouse, Item item) {
        warehouse.receiveItem(item);
    }

    public void outbound(Warehouse warehouse, Shipment shipment) {
        for (Item item : shipment.getItems()) {
            Item whItem = warehouse.findItem(item.getSku());
            if (whItem != null) {
                whItem.pickPack(item.getQtyOnHand());
            }
        }
        shipment.dispatch();
    }

    public void trackShipment(Shipment shipment) {
        System.out.println("Shipment Status: " + shipment.getStatus());
    }

    // Method Overloading
    public double billing(double weight) {
        return weight * 1.5;
    }

    public double billing(double weight, double distance, boolean priority) {
        double base = weight * 1.5 + distance * 0.75;
        return priority ? base * 1.25 : base;
    }
}

// ---------------- Main Class ----------------
public class WarehouseAppMain {
    public static void main(String[] args) {
        // Create warehouse
        Warehouse wh = new Warehouse("WH001", "New York", 1000);

        // Create logistics service
        LogisticsService logistics = new LogisticsService();

        // Create items
        Item item1 = new Item("SKU100", "Regular Widget", 10.0, 50);
        Item item2 = new FragileItem("SKU200", "Glass Vase", 25.0, 20);
        Item item3 = new PerishableItem("SKU300", "Fresh Milk", 2.0, 100, 7);

        // Receive items
        logistics.inbound(wh, item1);
        logistics.inbound(wh, item2);
        logistics.inbound(wh, item3);

        // Snapshot of inventory
        wh.listInventory();

        // Create shipment
        Shipment shipment = new Shipment("SHIP001", "Los Angeles", "DHL");
        shipment.addItem(new Item("SKU100", "Regular Widget", 10.0, 10));
        shipment.addItem(new FragileItem("SKU200", "Glass Vase", 25.0, 5));
        shipment.addItem(new PerishableItem("SKU300", "Fresh Milk", 2.0, 20, 7));

        // Dispatch shipment
        logistics.outbound(wh, shipment);
        shipment.printShipmentDetails();

        // Update status to DELIVERED
        shipment.updateStatus("DELIVERED");
        logistics.trackShipment(shipment);

        // Show final inventory snapshot
        wh.listInventory();

        // Show shipping cost
        System.out.println("\nTotal Shipping Cost: $" + shipment.calculateShippingCost());

        // Demonstrate method overloading
        System.out.println("Billing (weight): $" + logistics.billing(50));
        System.out.println("Billing (weight+distance+priority): $" + logistics.billing(50, 100, true));
    }
}
