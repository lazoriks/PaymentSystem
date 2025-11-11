import java.util.*;

enum SpotType { SMALL, MEDIUM, LARGE }

class Spot {
    final SpotType type;
    final int id;
    Spot(SpotType type, int id) { this.type = type; this.id = id; }
    public String toString() { return type + "-" + id; }
}

class Ticket {
    final String ticketId;
    final Spot spot;
    final String plate;
    Ticket(String ticketId, Spot spot, String plate) {
        this.ticketId = ticketId; this.spot = spot; this.plate = plate;
    }
}

public class ParkingSystem {
    // available queues for each spot type (smallest id reused first)
    private final Map<SpotType, Deque<Spot>> available = new EnumMap<>(SpotType.class);
    private final Map<String, Ticket> occupied = new HashMap<>();
    private int ticketCounter = 0;

    public ParkingSystem(int smallCount, int mediumCount, int largeCount) {
        available.put(SpotType.SMALL, new ArrayDeque<>());
        available.put(SpotType.MEDIUM, new ArrayDeque<>());
        available.put(SpotType.LARGE, new ArrayDeque<>());
        for (int i = 1; i <= smallCount; i++) available.get(SpotType.SMALL).addLast(new Spot(SpotType.SMALL, i));
        for (int i = 1; i <= mediumCount; i++) available.get(SpotType.MEDIUM).addLast(new Spot(SpotType.MEDIUM, i));
        for (int i = 1; i <= largeCount; i++) available.get(SpotType.LARGE).addLast(new Spot(SpotType.LARGE, i));
    }

    // Returns ticketId or null if no spot
    public String park(String plate, SpotType carType) {
        Spot spot = findSpotFor(carType);
        if (spot == null) return null;
        String ticketId = "T" + (++ticketCounter);
        Ticket t = new Ticket(ticketId, spot, plate);
        occupied.put(ticketId, t);
        return ticketId;
    }

    private Spot findSpotFor(SpotType carType) {
        // priority: equal size first, then larger
        List<SpotType> preference = new ArrayList<>();
        switch (carType) {
            case SMALL: preference = Arrays.asList(SpotType.SMALL, SpotType.MEDIUM, SpotType.LARGE); break;
            case MEDIUM: preference = Arrays.asList(SpotType.MEDIUM, SpotType.LARGE); break;
            case LARGE: preference = Arrays.asList(SpotType.LARGE); break;
        }
        for (SpotType s : preference) {
            Deque<Spot> q = available.get(s);
            if (!q.isEmpty()) return q.removeFirst();
        }
        return null;
    }

    // Free spot by ticketId, return true if success
    public boolean leave(String ticketId) {
        Ticket t = occupied.remove(ticketId);
        if (t == null) return false;
        available.get(t.spot.type).addLast(t.spot);
        return true;
    }

    public int getAvailableCount(SpotType type) {
        return available.get(type).size();
    }

    // debug
    public static void main(String[] args) {
        ParkingSystem ps = new ParkingSystem(2, 2, 1);
        System.out.println("Available small: " + ps.getAvailableCount(SpotType.SMALL)); //2
        String t1 = ps.park("ABC-1", SpotType.SMALL);
        System.out.println("Parked ABC-1 -> " + t1);
        String t2 = ps.park("CAR-2", SpotType.MEDIUM);
        System.out.println("Parked CAR-2 -> " + t2);
        String t3 = ps.park("TRUCK", SpotType.LARGE);
        System.out.println("Parked TRUCK -> " + t3);
        System.out.println("Available large: " + ps.getAvailableCount(SpotType.LARGE)); //0
        System.out.println("Leave " + t2 + " -> " + ps.leave(t2));
        System.out.println("Available medium: " + ps.getAvailableCount(SpotType.MEDIUM)); //1
    }
}
