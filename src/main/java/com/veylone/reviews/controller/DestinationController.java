package com.veylone.reviews.controller;

import com.veylone.reviews.dto.ApiResponse;
import com.veylone.reviews.model.Destination;
import com.veylone.reviews.repository.DestinationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// CORS is handled globally by CorsConfig.
@RestController
@RequestMapping("/api/destinations")
public class DestinationController {

    private static final Logger log = LoggerFactory.getLogger(DestinationController.class);
    private final DestinationRepository destinationRepository;

    public DestinationController(DestinationRepository destinationRepository) {
        this.destinationRepository = destinationRepository;
    }

    // GET all destinations
    @GetMapping
    public ResponseEntity<ApiResponse<List<Destination>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok("Destinations fetched", destinationRepository.findAllByOrderByCreatedAtDesc()));
    }

    // POST create destination
    @PostMapping
    public ResponseEntity<ApiResponse<Destination>> create(@RequestBody Map<String, Object> body) {
        try {
            Destination d = mapToDestination(new Destination(), body);
            Destination saved = destinationRepository.save(d);
            log.info("Destination created id={}", saved.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Destination created", saved));
        } catch (Exception e) {
            log.error("Error creating destination: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.error(e.getMessage()));
        }
    }

    // PUT update destination
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Destination>> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            return destinationRepository.findById(id).map(d -> {
                mapToDestination(d, body);
                return ResponseEntity.ok(ApiResponse.ok("Destination updated", destinationRepository.save(d)));
            }).orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            log.error("Error updating destination: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.error(e.getMessage()));
        }
    }

    // DELETE destination
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        if (!destinationRepository.existsById(id)) return ResponseEntity.notFound().build();
        destinationRepository.deleteById(id);
        log.info("Destination deleted id={}", id);
        return ResponseEntity.ok(ApiResponse.ok("Destination deleted", null));
    }

    private Destination mapToDestination(Destination d, Map<String, Object> body) {
        if (body.containsKey("name")) d.setName((String) body.get("name"));
        if (body.containsKey("location")) d.setLocation((String) body.get("location"));
        if (body.containsKey("category")) d.setCategory((String) body.get("category"));
        if (body.containsKey("description")) d.setDescription((String) body.get("description"));
        if (body.containsKey("imageUrl")) d.setImageUrl((String) body.get("imageUrl"));
        if (body.containsKey("price") && body.get("price") != null)
            d.setPrice(Double.parseDouble(body.get("price").toString()));
        if (body.containsKey("stockQuantity") && body.get("stockQuantity") != null)
            d.setStockQuantity(Integer.parseInt(body.get("stockQuantity").toString()));
        if (body.containsKey("unit")) d.setUnit((String) body.get("unit"));
        return d;
    }
}
