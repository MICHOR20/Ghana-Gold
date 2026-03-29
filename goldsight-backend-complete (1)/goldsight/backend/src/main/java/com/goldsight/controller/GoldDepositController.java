package com.goldsight.controller;

import com.goldsight.dto.request.GoldDepositRequest;
import com.goldsight.dto.response.ApiResponse;
import com.goldsight.dto.response.GoldDepositResponse;
import com.goldsight.model.User;
import com.goldsight.service.GoldDepositService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * GoldDepositController — Manages gold deposit sites.
 *
 * GET    /api/v1/deposits                  List all (paginated)
 * GET    /api/v1/deposits/{id}             Get by ID
 * GET    /api/v1/deposits/region/{region}  Filter by region
 * GET    /api/v1/deposits/nearby           Find nearby by lat/lon
 * GET    /api/v1/deposits/mine             Get current user's deposits
 * POST   /api/v1/deposits                  Create
 * PUT    /api/v1/deposits/{id}             Update
 * DELETE /api/v1/deposits/{id}             Delete
 */
@RestController
@RequestMapping("/api/v1/deposits")
@RequiredArgsConstructor
public class GoldDepositController {

    private final GoldDepositService depositService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<GoldDepositResponse>>> getAll(
            @RequestParam(defaultValue = "0")   int page,
            @RequestParam(defaultValue = "20")  int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        Sort sort = direction.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Page<GoldDepositResponse> result =
                depositService.getAll(PageRequest.of(page, size, sort));
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<GoldDepositResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(depositService.getById(id)));
    }

    @GetMapping("/region/{region}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<GoldDepositResponse>>> getByRegion(
            @PathVariable String region) {
        return ResponseEntity.ok(ApiResponse.success(depositService.getByRegion(region)));
    }

    @GetMapping("/nearby")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<GoldDepositResponse>>> getNearby(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(defaultValue = "50") double radiusKm) {
        return ResponseEntity.ok(
                ApiResponse.success(depositService.findNearby(lat, lon, radiusKm)));
    }

    @GetMapping("/mine")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<GoldDepositResponse>>> getMyDeposits(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<GoldDepositResponse> result = depositService.getByOwner(
                currentUser.getId(), PageRequest.of(page, size, Sort.by("createdAt").descending()));
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MINING_OPERATOR')")
    public ResponseEntity<ApiResponse<GoldDepositResponse>> create(
            @Valid @RequestBody GoldDepositRequest request,
            @AuthenticationPrincipal User currentUser) {

        GoldDepositResponse response = depositService.create(request, currentUser);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Deposit created successfully"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MINING_OPERATOR')")
    public ResponseEntity<ApiResponse<GoldDepositResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody GoldDepositRequest request,
            @AuthenticationPrincipal User currentUser) {

        GoldDepositResponse response = depositService.update(id, request, currentUser);
        return ResponseEntity.ok(ApiResponse.success(response, "Deposit updated successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MINING_OPERATOR')")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {

        depositService.delete(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success(null, "Deposit deleted successfully"));
    }
}
