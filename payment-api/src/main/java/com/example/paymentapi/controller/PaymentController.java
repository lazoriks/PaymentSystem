package PaymentAPI.controller;

import com.example.paymentapi.model.Payment;
import com.example.paymentapi.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService service;

    @PostMapping
    public ResponseEntity<Payment> create(@Valid @RequestBody Payment payment) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(payment));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Payment> get(@PathVariable Long id) {
        return service.get(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Payment> update(@PathVariable Long id, @RequestParam String status) {
        try {
            return ResponseEntity.ok(service.updateStatus(id, status));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public List<Payment> findByStatus(@RequestParam(required = false) String status) {
        return (status != null) ? service.getByStatus(status) : service.getByStatus("PENDING");
    }

    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getCompletedSummary() {
        double total = service.getCompletedPaymentsTotal();

        Map<String, Object> response = new HashMap<>();
        response.put("status", "COMPLETED");
        response.put("totalAmount", total);
        response.put("timestamp", new Date());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> getStats() {
        Map<String, Long> stats = service.getPaymentStats();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/stats/full")
    public ResponseEntity<Map<String, Object>> getDetailedStats() {
        Map<String, Long> counts = service.getPaymentStats();
        double totalCompleted = service.getCompletedPaymentsTotal();
        Map<String, Object> result = new HashMap<>();
        result.put("countsByStatus", counts);
        result.put("totalCompletedAmount", totalCompleted);
        result.put("generatedAt", new Date());
        return ResponseEntity.ok(result);
    }

}

