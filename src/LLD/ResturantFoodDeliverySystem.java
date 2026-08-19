package LLD;

//FR
/*
1.Search resturant by dish,location
2.Select resturant and explore dish
3.Add items to cart
4.place order / make payments
5.Delivery partner assigned
6.Track order status*/

//NFR
/*1.Extendibility (add more resturants, food)
2.No double assignement
3.No double cart/duplicate cart updates   */

import java.util.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

class Location{
    double x;
    double y;

    Location(double x,double y){
        this.x = x;
        this.y=y;
    }
    double distanceTo(Location other){
        return Math.sqrt(Math.pow(x- other.x,2)+Math.pow(y- other.y,2));
    }
}

class Customer {
    public UUID customerId;
    public String email;
    public String contact;
    public Location lat_long;
    public Cart cart;
}

class Item{
    public UUID itemId;
    public String itemName;
    public double price;

    public Item(String itemName, double price) {
        this.itemName = itemName;
        this.price = price;
    }
}

class Cart{
    final ReentrantLock lock = new ReentrantLock();
    Map<Item,Double> cartItems = new HashMap<>();
    private UUID cartId;

    void addItem(Item item,Integer qty){
        lock.lock();
        try {
            cartItems.put(item, item.price * qty);
        }
        finally {
            lock.unlock();
        }
    }

    void clearItem(){
        lock.lock();
        try {
            cartItems.clear();
        }
        finally {
            lock.unlock();
        }
    }

}

class Resturant{
    public UUID restutantId;
    public Location location;
    public List<Item> items;
    public ResturantStatus resturantStatus = ResturantStatus.OPEN;

    public Resturant(Location location, List<Item> items) {
        this.location = location;
        this.items = items;
    }

    boolean hasDish(String itemName){
        for (Item item:items){
            if(item.itemName.equals(itemName))
                return true;
        }
        return false;
    }
}

class ResturantService{
    Map<UUID,Resturant> resturants = new HashMap<>();
    void addResturant(Resturant resturant){
        resturants.put(resturant.restutantId,resturant);
    }

    List<Resturant> searchByDish(String dish){
        List<Resturant> resultResturant = new ArrayList<>();
        for (Resturant resturant:resturants.values()){
            if(resturant.resturantStatus.equals(ResturantStatus.OPEN) &&
                    resturant.hasDish(dish))
                resultResturant.add(resturant);
        }
        return resultResturant;
    }

    List<Resturant> searchByProximity(double radius,Customer customer){
        List<Resturant> resultResturant = new ArrayList<>();
        for (Resturant resturant:resturants.values()){
            if(resturant.resturantStatus.equals(ResturantStatus.OPEN) &&
                    resturant.location.distanceTo(customer.lat_long)>=radius)
                resultResturant.add(resturant);
        }
        return resultResturant;
    }
}

enum ResturantStatus{
    OPEN,CLOSED
}

enum OrderStatus{
    CONFIRMED,PARTNER_ASSIGNED, CANCELLED,FAILED,DELIVERED
}


class Order{
    public String orderId;
    public Map<Item,Double> items;
    public Resturant resturant;
    public Customer customer;
    public List<UUID> rejectedDeliveryPartners;
    public OrderStatus orderStatus = OrderStatus.CONFIRMED;
    public double totalAmount;

    public Order(Map<Item,Double> items, Resturant resturant, Customer customer,Double totalAmount) {
        this.orderId = UUID.randomUUID().toString();
        this.items = items;
        this.resturant = resturant;
        this.customer = customer;
        this.totalAmount = totalAmount;
    }
}

class orderService{
    final Map<String ,Order> orders = new LinkedHashMap<>();
    Order order ;
    Order orderPlace(Customer customer,Resturant resturant){
        Cart cart = customer.cart;
        cart.lock.lock();
        try {
            double totalAmount = 0.0;
            if (!cart.cartItems.isEmpty()) {
                totalAmount = cart.cartItems.values().stream()
                        .mapToDouble(Double::doubleValue)
                        .sum();
                order = new Order(cart.cartItems, resturant, customer, totalAmount);
                orders.put(order.orderId, order);
                cart.clearItem();
            }
        }
        finally {
            cart.lock.unlock();
        }
        return order;
    }
}

class DeliveryPartner{
    public UUID deliveryPartnerId;
    public Location location;
    public boolean available = true;

}

class DeliveryPartnerAssignmentService{
    public List<DeliveryPartner> deliveryPartners = new ArrayList<>();

    void registerDeliveryPartner(DeliveryPartner deliveryPartner){
        deliveryPartners.add(deliveryPartner);
    }

    DeliveryPartner nearestPartner = null;

    synchronized  DeliveryPartner deliveryPartnerAssign(Order order){
        for (DeliveryPartner partner:deliveryPartners) {
            if (!partner.available)
                continue;

            double bestDistance = Double.MAX_VALUE;
            if (bestDistance>partner.location.distanceTo(order.resturant.location))
                nearestPartner = partner;

            if(nearestPartner!=null)
                nearestPartner.available=false;
        }
        return nearestPartner;
    }

    void releaseDeliveryPartner(DeliveryPartner deliveryPartner) {
        deliveryPartner.available = true;
    }

}

interface DeliveryPartnerAssignmentStrategy{
    //proximity(resturant location ,  DeliveryPartner location)
    //priority
}

public class ResturantFoodDeliverySystem {
}
