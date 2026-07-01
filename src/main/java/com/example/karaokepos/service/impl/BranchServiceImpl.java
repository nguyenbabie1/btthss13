package com.example.karaokepos.service.impl;

import com.example.karaokepos.dto.request.BranchRequest;
import com.example.karaokepos.dto.response.BranchResponse;
import com.example.karaokepos.entity.Branch;
import com.example.karaokepos.enums.ActiveStatus;
import com.example.karaokepos.exception.ResourceNotFoundException;
import com.example.karaokepos.mapper.EntityMapper;
import com.example.karaokepos.repository.BranchRepository;
import com.example.karaokepos.service.BranchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BranchServiceImpl implements BranchService {
    private final BranchRepository branchRepository;
    private final EntityMapper mapper;

    public List<BranchResponse> findAll() {
        return branchRepository.findAll().stream().map(mapper::toBranchResponse).toList();
    }

    @Transactional
    public BranchResponse create(BranchRequest r) {
        return mapper.toBranchResponse(branchRepository.save(Branch.builder().name(r.name()).address(r.address()).phone(r.phone()).status(ActiveStatus.ACTIVE).build()));
    }

    @Transactional
    public BranchResponse update(Long id, BranchRequest r) {
        Branch b = branchRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Branch not found"));
        b.setName(r.name()); b.setAddress(r.address()); b.setPhone(r.phone());
        return mapper.toBranchResponse(branchRepository.save(b));
    }

    @Transactional
    public BranchResponse deactivate(Long id) {
        Branch b = branchRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Branch not found"));
        b.setStatus(ActiveStatus.INACTIVE);
        return mapper.toBranchResponse(branchRepository.save(b));
    }
}
