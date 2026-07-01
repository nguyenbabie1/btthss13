package com.example.karaokepos.controller;

import com.example.karaokepos.dto.request.BranchRequest;
import com.example.karaokepos.dto.response.BranchResponse;
import com.example.karaokepos.service.BranchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/branches")
@RequiredArgsConstructor
public class BranchController {
    private final BranchService branchService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public List<BranchResponse> findAll() { return branchService.findAll(); }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public BranchResponse create(@Valid @RequestBody BranchRequest request) { return branchService.create(request); }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public BranchResponse update(@PathVariable Long id, @Valid @RequestBody BranchRequest request) { return branchService.update(id, request); }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public BranchResponse deactivate(@PathVariable Long id) { return branchService.deactivate(id); }
}
