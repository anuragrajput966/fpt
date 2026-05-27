package com.fpt.controller;

import com.fpt.payload.BranchDto;
import com.fpt.service.BranchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/branches")
@Tag(name = "Branch Management", description = "APIs for managing branches")
@CrossOrigin(origins = "http://localhost:4200")
public class BranchController {

    private final BranchService branchService;

    public BranchController(BranchService branchService) {
        this.branchService = branchService;
    }
 
    //localhost:8080/api/v1/branches
    @Operation(summary = "Create a new branch", description = "Adds a new branch to the database")
    @PostMapping
    public ResponseEntity<BranchDto> createBranch(@Valid @RequestBody BranchDto branchDto) {
        BranchDto savedBranch = branchService.createBranch(branchDto);
        return new ResponseEntity<>(savedBranch, HttpStatus.CREATED);
    }

    // GET mapping to fetch all branches
    // localhost:8080/api/v1/branches
    @Operation(summary = "Get all branches", description = "Fetches a list of all available branches")
    @GetMapping
    public ResponseEntity<List<BranchDto>> getAllBranches() {
        List<BranchDto> branches = branchService.getAllBranches();
        return ResponseEntity.ok(branches);
    }

    // GET mapping to fetch a branch by its ID
    // localhost:8080/api/v1/branches/1
    @Operation(summary = "Get a branch by ID", description = "Fetches a specific branch based on its ID")
    @GetMapping("/{id}")
    public ResponseEntity<BranchDto> getBranchById(@PathVariable(name = "id") Long branchId) {
        BranchDto branchDto = branchService.getBranchById(branchId);
        return ResponseEntity.ok(branchDto);
    }

    // DELETE mapping to perform a soft delete on a branch by ID
    // localhost:8080/api/v1/branches/1
    @Operation(summary = "Delete a branch", description = "Soft deletes a branch by marking is_delete as 'Yes'")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteBranch(@PathVariable(name = "id") Long branchId) {
        branchService.deleteBranch(branchId);
        return new ResponseEntity<>("Branch deleted successfully", HttpStatus.OK);
    }

    // PUT mapping to handle updating an existing branch
    // localhost:8080/api/v1/branches/1
    @Operation(summary = "Update a branch", description = "Updates branch details like name, code, prefix regno, and active status")
    @PutMapping("/{id}")
    public ResponseEntity<BranchDto> updateBranch(
            @PathVariable(name = "id") Long branchId,
            @Valid @RequestBody BranchDto branchDto) {
        BranchDto updatedBranch = branchService.updateBranch(branchId, branchDto);
        return ResponseEntity.ok(updatedBranch);
    }
}