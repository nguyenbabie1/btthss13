package com.example.karaokepos.service;

import com.example.karaokepos.dto.request.BranchRequest;
import com.example.karaokepos.dto.response.BranchResponse;
import java.util.List;

public interface BranchService {
    List<BranchResponse> findAll();
    BranchResponse create(BranchRequest request);
    BranchResponse update(Long id, BranchRequest request);
    BranchResponse deactivate(Long id);
}
