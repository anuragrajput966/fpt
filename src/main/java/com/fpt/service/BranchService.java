package com.fpt.service;

import com.fpt.payload.BranchDto;

import java.util.List;

public interface BranchService {
    BranchDto createBranch(BranchDto branchDto);
    List<BranchDto> getAllBranches();
    BranchDto getBranchById(Long branchId);
    void deleteBranch(Long branchId);
    BranchDto updateBranch(Long branchId, BranchDto branchDto);
}