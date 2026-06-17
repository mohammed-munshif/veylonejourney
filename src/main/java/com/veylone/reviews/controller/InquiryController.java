package com.veylone.reviews.controller;

import com.veylone.reviews.dto.ApiResponse;
import com.veylone.reviews.model.Inquiry;
import com.veylone.reviews.repository.InquiryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// CORS is handled globally by CorsConfig (configurable via FRONTEND_ORIGIN) —
// a per-controller @CrossOrigin("*") here would add a second, conflicting
// Access-Control-Allow-Origin header.
@RestController
@RequestMapping("/api/inquiries")
public class InquiryController {

    private static final Logger log = LoggerFactory.getLogger(InquiryController.class);
    private final InquiryRepository inquiryRepository;

    public InquiryController(InquiryRepository inquiryRepository) {
        this.inquiryRepository = inquiryRepository;
    }

    // POST /api/inquiries — save from WelcomeModal
    @PostMapping
    public ResponseEntity<ApiResponse<Inquiry>> createInquiry(@RequestBody Map<String, Object> body) {
        Inquiry inquiry = new Inquiry();
        inquiry.setName((String) body.getOrDefault("name", ""));
        inquiry.setCountry((String) body.getOrDefault("country", ""));
        inquiry.setWhatsapp((String) body.getOrDefault("whatsapp", ""));
        inquiry.setPassport((String) body.getOrDefault("passport", ""));
        inquiry.setEmail((String) body.getOrDefault("email", ""));
        Object days = body.get("days");
        inquiry.setDays(days != null ? Integer.parseInt(days.toString()) : 0);
        inquiry.setStatus("PENDING");
        Inquiry saved = inquiryRepository.save(inquiry);
        log.info("Inquiry saved id={} name={}", saved.getId(), saved.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Inquiry saved", saved));
    }

    // GET /api/inquiries — fetch all for admin panel
    @GetMapping
    public ResponseEntity<ApiResponse<List<Inquiry>>> getAllInquiries() {
        List<Inquiry> list = inquiryRepository.findAllByOrderByCreatedAtDesc();
        return ResponseEntity.ok(ApiResponse.ok("Inquiries fetched", list));
    }

    // PATCH /api/inquiries/{id}/status — update status
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<Inquiry>> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return inquiryRepository.findById(id).map(inq -> {
            inq.setStatus(body.getOrDefault("status", inq.getStatus()));
            return ResponseEntity.ok(ApiResponse.ok("Status updated", inquiryRepository.save(inq)));
        }).orElse(ResponseEntity.notFound().build());
    }
}
