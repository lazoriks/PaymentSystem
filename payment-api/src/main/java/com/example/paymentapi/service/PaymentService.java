package PaymentAPI.service;

import com.example.paymentapi.model.Payment;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class PaymentService {

    private final Map<Long, Payment> db = new ConcurrentHashMap<>();

    // CREATE
    public Payment create(Payment p) {
        long id = Math.abs(new Random().nextLong());
        p.setId(id);
        p.setStatus("PENDING");
        db.put(id, p);
        return p;
    }

    // READ
    public Optional<Payment> get(Long id) {
        return Optional.ofNullable(db.get(id));
    }

    // UPDATE (Streams + validation style)
    public Payment updateStatus(Long id, String newStatus) {
        Payment existing = db.get(id);
        if (existing == null) throw new NoSuchElementException("Payment not found");

        // example Stream usage: uppercase currencies of all payments with same amount
        List<String> currencies = db.values().stream()
                .filter(p -> Objects.equals(p.getAmount(), existing.getAmount()))
                .map(Payment::getCurrency)
                .map(String::toUpperCase)
                .distinct()
                .collect(Collectors.toList());

        System.out.println("Currencies with same amount: " + currencies);

        existing.setStatus(newStatus);
        return existing;
    }

    // DELETE
    public void delete(Long id) {
        db.remove(id);
    }

    // BONUS: List all with filtering by status
    public List<Payment> getByStatus(String status) {
        return db.values().stream()
                .filter(p -> p.getStatus().equalsIgnoreCase(status))
                .collect(Collectors.toList());
    }

    // SUMMARIZE all completed payments
    public double getCompletedPaymentsTotal() {
        return db.values().stream()
                .filter(p -> "COMPLETED".equalsIgnoreCase(p.getStatus()))
                .mapToDouble(Payment::getAmount)
                .sum();
    }

    // STATISTICS: count payments by status
    public Map<String, Long> getPaymentStats() {
        return db.values().stream()
                .collect(Collectors.groupingBy(
                        p -> p.getStatus().toUpperCase(),
                        Collectors.counting()
                ));
    }

}
