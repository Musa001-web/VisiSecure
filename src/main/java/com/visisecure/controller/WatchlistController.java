package com.visisecure.controller;

import com.visisecure.dto.ApiResponse;
import com.visisecure.dto.WatchlistDTO;
import com.visisecure.service.WatchlistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/watchlist")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ESTATE_ADMIN')")
public class WatchlistController {

    private final WatchlistService watchlistService;

    @PostMapping
    public ResponseEntity<ApiResponse<WatchlistDTO.Response>> createWatchlistEntry(
            @Valid @RequestBody WatchlistDTO.CreateRequest request) {
        return ResponseEntity.ok(watchlistService.createWatchlistEntry(request));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<WatchlistDTO.Response>>> getAllWatchlistEntries() {
        return ResponseEntity.ok(watchlistService.getAllWatchlistEntries());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<WatchlistDTO.Response>> getWatchlistEntryById(@PathVariable UUID id) {
        return ResponseEntity.ok(watchlistService.getWatchlistEntryById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<WatchlistDTO.Response>> updateWatchlistEntry(
            @PathVariable UUID id,
            @Valid @RequestBody WatchlistDTO.UpdateRequest request) {
        return ResponseEntity.ok(watchlistService.updateWatchlistEntry(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteWatchlistEntry(@PathVariable UUID id) {
        return ResponseEntity.ok(watchlistService.deleteWatchlistEntry(id));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<WatchlistDTO.Response>>> getActiveWatchlistEntries() {
        return ResponseEntity.ok(watchlistService.getActiveWatchlistEntries());
    }

    @GetMapping("/risk-level/{riskLevel}")
    public ResponseEntity<ApiResponse<List<WatchlistDTO.Response>>> getWatchlistByRiskLevel(
            @PathVariable String riskLevel) {
        return ResponseEntity.ok(watchlistService.getWatchlistByRiskLevel(riskLevel));
    }

    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<WatchlistDTO.StatisticsResponse>> getWatchlistStatistics() {
        return ResponseEntity.ok(watchlistService.getWatchlistStatistics());
    }

    @GetMapping("/by-face-embedding/{faceEmbeddingId}")
    public ResponseEntity<ApiResponse<WatchlistDTO.Response>> findByFaceEmbeddingId(
            @PathVariable String faceEmbeddingId) {
        return ResponseEntity.ok(watchlistService.findByFaceEmbeddingId(faceEmbeddingId));
    }
}
