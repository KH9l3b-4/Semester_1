package practice12;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Objects;

/** Завдання 4: матриця доріг, сусіди міст і логістичний диспетчер. */

public class Task4MatrixAndCityNetwork {

    public static void main(String[] args) {
        ArrayList<String> cities = new ArrayList<>();
        cities.add("Київ");
        cities.add("Львів");
        cities.add("Одеса");
        cities.add("Дніпро");

        int[][] distances = {
                {0, 540, 480, 450},
                {540, 0, 790, 0},
                {480, 790, 0, 460},
                {450, 0, 460, 0}
        };

        HashSet<String> closedCities = new HashSet<>();
        closedCities.add("Одеса");

        RouteDispatcher dispatcher = new RouteDispatcher(cities, distances, closedCities);
        dispatcher.addOrder(new TripOrder("ORD-1", "Київ", "Львів", new Train()));
        dispatcher.addOrder(new TripOrder("ORD-1", "Київ", "Львів", new Bus()));
        dispatcher.addOrder(new TripOrder("ORD-2", "Київ", "Одеса", new Bus()));
        dispatcher.addOrder(new TripOrder("ORD-3", "Львів", "Дніпро", new DeliveryTruck()));
        dispatcher.addOrder(new TripOrder("ORD-4", "Київ", "Дніпро", new DeliveryTruck()));

        System.out.println("================ 🚚 ЛОГІСТИЧНИЙ ДИСПЕТЧЕР: МАТРИЦЯ ТА МЕРЕЖА 🚚 ================");
        System.out.println("--- 1. Аналіз мережі доріг (2D-масив -> HashSet) ---");
        HashSet<String> kyivNeighbors = dispatcher.getDirectNeighbors("Київ");
        HashSet<String> lvivNeighbors = dispatcher.getDirectNeighbors("Львів");
        System.out.printf("  Прямі сусіди міста Київ [%d]:   %s%n", kyivNeighbors.size(), kyivNeighbors);
        System.out.printf("  Прямі сусіди міста Львів [%d]:  %s%n", lvivNeighbors.size(), lvivNeighbors);
        System.out.printf("  Спільні сусіди Київ ∩ Львів:   %s%n",
                dispatcher.getCommonNeighbors("Київ", "Львів"));
        System.out.printf("  Тільки з Києва (Київ \\ Львів): %s%n",
                dispatcher.getExclusiveNeighbors("Київ", "Львів"));

        System.out.printf("%n--- 2. Фільтрація заявок через Iterator.remove() (Закриті міста: %s) ---%n",
                dispatcher.getClosedCitiesCopy());
        int removed = dispatcher.filterInvalidOrders();

        ArrayList<TripOrder> approvedOrders = dispatcher.getOrdersCopy();
        System.out.printf("%n--- 3. Схвалені рейси (залишилось %d) ---%n", approvedOrders.size());
        int totalDistance = 0;
        double totalCost = 0.0;
        for (TripOrder order : approvedOrders) {
            int distance = dispatcher.getDistance(order.getFromCity(), order.getToCity());
            double time = order.getTransport().calculateTimeHours(distance);
            double cost = order.getTransport().calculateCostUah(distance);
            totalDistance += distance;
            totalCost += cost;
            System.out.printf("  ✅ %-5s | %-6s -> %-7s | %3d км | %-13s | Час: %.2f год | Вартість: %.2f грн%n",
                    order.getOrderId(), order.getFromCity(), order.getToCity(), distance,
                    order.getTransport().getName(), time, cost);
        }

        System.out.println("\n--- Підсумок ---");
        System.out.printf("Видалено заявок: %d | Схвалено: %d%n", removed, approvedOrders.size());
        System.out.printf("Загальна відстань: %d км | Загальна вартість перевезень: %.2f грн%n",
                totalDistance, totalCost);
        System.out.println("=================================================================================");
    }
}

abstract class Transport {
    private final String name;
    private final double speedKmH;

    protected Transport(String name, double speedKmH) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Назва транспорту не може бути порожньою");
        }
        if (!Double.isFinite(speedKmH) || speedKmH <= 0.0) {
            throw new IllegalArgumentException("Швидкість має бути додатною");
        }
        this.name = name;
        this.speedKmH = speedKmH;
    }

    public String getName() { return name; }

    public double getSpeedKmH() { return speedKmH; }

    public double calculateTimeHours(int distanceKm) {
        if (distanceKm < 0) throw new IllegalArgumentException("Відстань не може бути від'ємною");
        return distanceKm / speedKmH;
    }

    public abstract double calculateCostUah(int distanceKm);
}

class Bus extends Transport {
    Bus() { super("Bus", 80.0); }

    @Override
    public double calculateCostUah(int distanceKm) {
        validateDistance(distanceKm);
        return distanceKm * 2.5;
    }

    private void validateDistance(int distanceKm) {
        if (distanceKm < 0) throw new IllegalArgumentException("Відстань не може бути від'ємною");
    }
}

class Train extends Transport {
    Train() { super("Train", 100.0); }

    @Override
    public double calculateCostUah(int distanceKm) {
        if (distanceKm < 0) throw new IllegalArgumentException("Відстань не може бути від'ємною");
        return distanceKm * 1.8 + 150.0;
    }
}

class DeliveryTruck extends Transport {
    DeliveryTruck() { super("DeliveryTruck", 70.0); }

    @Override
    public double calculateCostUah(int distanceKm) {
        if (distanceKm < 0) throw new IllegalArgumentException("Відстань не може бути від'ємною");
        return distanceKm * 4.0 + 300.0;
    }
}

class TripOrder {
    private final String orderId;
    private final String fromCity;
    private final String toCity;
    private final Transport transport;

    TripOrder(String orderId, String fromCity, String toCity, Transport transport) {
        if (orderId == null || orderId.isBlank()) throw new IllegalArgumentException("ID заявки не може бути порожнім");
        if (fromCity == null || fromCity.isBlank() || toCity == null || toCity.isBlank()) {
            throw new IllegalArgumentException("Міста маршруту не можуть бути порожніми");
        }
        this.orderId = orderId;
        this.fromCity = fromCity;
        this.toCity = toCity;
        this.transport = Objects.requireNonNull(transport, "Транспорт не може бути null");
    }

    public String getOrderId() { return orderId; }

    public String getFromCity() { return fromCity; }

    public String getToCity() { return toCity; }

    public Transport getTransport() { return transport; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof TripOrder order)) return false;
        return orderId.equals(order.orderId);
    }

    @Override
    public int hashCode() { return Objects.hash(orderId); }
}

class RouteDispatcher {
    private final ArrayList<String> cities;
    private final int[][] distances;
    private final HashSet<String> closedCities;
    private final ArrayList<TripOrder> orders = new ArrayList<>();

    RouteDispatcher(ArrayList<String> cities, int[][] distances, HashSet<String> closedCities) {
        if (cities == null || distances == null || closedCities == null) {
            throw new IllegalArgumentException("Дані мережі не можуть бути null");
        }
        if (distances.length != cities.size()) {
            throw new IllegalArgumentException("Матриця має відповідати кількості міст");
        }
        this.cities = new ArrayList<>(cities);
        this.distances = new int[distances.length][];
        for (int i = 0; i < distances.length; i++) {
            if (distances[i] == null || distances[i].length != cities.size()) {
                throw new IllegalArgumentException("Матриця відстаней має бути квадратною");
            }
            this.distances[i] = distances[i].clone();
        }
        this.closedCities = new HashSet<>(closedCities);
    }

    public void addOrder(TripOrder order) {
        orders.add(Objects.requireNonNull(order, "Заявка не може бути null"));
    }

    public int getDistance(String from, String to) {
        int fromIndex = cities.indexOf(from);
        int toIndex = cities.indexOf(to);
        if (fromIndex < 0 || toIndex < 0) return 0;
        return distances[fromIndex][toIndex];
    }

    public HashSet<String> getDirectNeighbors(String city) {
        HashSet<String> neighbors = new HashSet<>();
        int cityIndex = cities.indexOf(city);
        if (cityIndex < 0) return neighbors;
        for (int i = 0; i < distances[cityIndex].length; i++) {
            if (distances[cityIndex][i] > 0) neighbors.add(cities.get(i));
        }
        return neighbors;
    }

    public HashSet<String> getCommonNeighbors(String cityA, String cityB) {
        HashSet<String> common = getDirectNeighbors(cityA);
        common.retainAll(getDirectNeighbors(cityB));
        return common;
    }

    public HashSet<String> getExclusiveNeighbors(String cityA, String cityB) {
        HashSet<String> exclusive = getDirectNeighbors(cityA);
        exclusive.removeAll(getDirectNeighbors(cityB));
        return exclusive;
    }

    public int filterInvalidOrders() {
        HashSet<String> seenIds = new HashSet<>();
        int removed = 0;
        Iterator<TripOrder> iterator = orders.iterator();
        while (iterator.hasNext()) {
            TripOrder order = iterator.next();
            String route = order.getFromCity() + " -> " + order.getToCity();
            if (!seenIds.add(order.getOrderId())) {
                printRemoval("ДУБЛІКАТ", order, route);
                iterator.remove();
                removed++;
            } else if (closedCities.contains(order.getFromCity()) || closedCities.contains(order.getToCity())) {
                printRemoval("МІСТО ЗАКРИТЕ", order, route);
                iterator.remove();
                removed++;
            } else if (getDistance(order.getFromCity(), order.getToCity()) <= 0) {
                printRemoval("НЕМАЄ ДОРОГИ", order, route);
                iterator.remove();
                removed++;
            }
        }
        return removed;
    }

    private void printRemoval(String reason, TripOrder order, String route) {
        System.out.printf("  ❌ [%-13s] %s (%s) — видалено!%n", reason, order.getOrderId(), route);
    }

    public ArrayList<TripOrder> getOrdersCopy() { return new ArrayList<>(orders); }

    public HashSet<String> getClosedCitiesCopy() { return new HashSet<>(closedCities); }
}
