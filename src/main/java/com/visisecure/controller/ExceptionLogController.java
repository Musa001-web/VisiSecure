package com.visisecure.controller;

import com.visisecure.entity.ExceptionLog;
import com.visisecure.repository.ExceptionLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/exceptions")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class ExceptionLogController {

    private final ExceptionLogRepository exceptionLogRepository;

    @GetMapping
    public ResponseEntity<Page<ExceptionLog>> getAllExceptions(Pageable pageable) {
        return ResponseEntity.ok(exceptionLogRepository.findAll(pageable));
    }

    @GetMapping("/unhandled")
    public ResponseEntity<List<ExceptionLog>> getUnhandledExceptions() {
        return ResponseEntity.ok(exceptionLogRepository.findByHandled(false));
    }

    @GetMapping("/count/unhandled")
    public ResponseEntity<Long> countUnhandledExceptions() {
        return ResponseEntity.ok(exceptionLogRepository.countByHandled(false));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExceptionLog> getExceptionById(@PathVariable UUID id) {
        return exceptionLogRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/mark-handled")
    public ResponseEntity<ExceptionLog> markAsHandled(@PathVariable UUID id) {
        return exceptionLogRepository.findById(id)
                .map(exceptionLog -> {
                    exceptionLog.setHandled(true);
                    return ResponseEntity.ok(exceptionLogRepository.save(exceptionLog));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteException(@PathVariable UUID id) {
        if (exceptionLogRepository.existsById(id)) {
            exceptionLogRepository.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}
