package com.fpt.service.impl;

import com.fpt.entity.Branch;
import com.fpt.entity.User;
import com.fpt.exception.ResourceNotFoundException;
import com.fpt.payload.BranchDto;
import com.fpt.repository.BranchRepository;
import com.fpt.repository.UserRepository;
import com.fpt.service.BranchService;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BranchServiceImpl implements BranchService {

    private final BranchRepository branchRepository;
    private final ModelMapper modelMapper;
    private final UserRepository userRepository;

    public BranchServiceImpl(BranchRepository branchRepository, ModelMapper modelMapper, UserRepository userRepository) {
        this.branchRepository = branchRepository;
        this.modelMapper = modelMapper;
        this.userRepository = userRepository;
    }

    private String getUserNameById(String userIdString) {
        if (userIdString != null && userIdString.matches("\\d+")) {
            return userRepository.findById(Long.parseLong(userIdString))
                    .map(User::getUserName)
                    .orElse(userIdString);
        }
        return userIdString;
    }

    @Override
    public BranchDto createBranch(BranchDto branchDto) {
        Branch branch = modelMapper.map(branchDto, Branch.class);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        branch.setCreatedAt(LocalDateTime.now().format(formatter));

        String createdBy = "System";
        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof UserDetails) {
                String email = ((UserDetails) principal).getUsername();
                createdBy = userRepository.findByEmail(email)
                        .map(user -> String.valueOf(user.getUserId()))
                        .orElse(email);
            }
        }
        
        if (branchDto.getCreatedBy() != null && !branchDto.getCreatedBy().isEmpty()) {
            createdBy = branchDto.getCreatedBy();
        }
        branch.setCreatedBy(createdBy);

        Branch savedBranch = branchRepository.save(branch);

        BranchDto savedDto = modelMapper.map(savedBranch, BranchDto.class);
        savedDto.setCreatedBy(getUserNameById(savedDto.getCreatedBy()));
        savedDto.setUpdatedBy(getUserNameById(savedDto.getUpdatedBy()));
        return savedDto;
    }

    @Override
    public List<BranchDto> getAllBranches() {
        List<Branch> branches = branchRepository.findAll();
        return branches.stream()
                .filter(branch -> "No".equalsIgnoreCase(branch.getIsDelete()))
                .map(branch -> {
                    BranchDto dto = modelMapper.map(branch, BranchDto.class);
                    dto.setCreatedBy(getUserNameById(dto.getCreatedBy()));
                    dto.setUpdatedBy(getUserNameById(dto.getUpdatedBy()));
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public BranchDto getBranchById(Long branchId) {
        Branch branch = branchRepository.findById(branchId).orElseThrow(
                () -> new ResourceNotFoundException("Branch", "id", branchId)
        );

        if ("Yes".equalsIgnoreCase(branch.getIsDelete())) {
            throw new ResourceNotFoundException("Branch", "id", branchId);
        }

        BranchDto dto = modelMapper.map(branch, BranchDto.class);
        dto.setCreatedBy(getUserNameById(dto.getCreatedBy()));
        dto.setUpdatedBy(getUserNameById(dto.getUpdatedBy()));
        return dto;
    }

    @Override
    public void deleteBranch(Long branchId) {
        Branch branch = branchRepository.findById(branchId).orElseThrow(
                () -> new ResourceNotFoundException("Branch", "id", branchId)
        );

        if ("Yes".equalsIgnoreCase(branch.getIsDelete())) {
            throw new ResourceNotFoundException("Branch", "id", branchId);
        }

        branch.setIsDelete("Yes");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        branch.setUpdatedAt(LocalDateTime.now().format(formatter));

        String updatedBy = "System";
        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof UserDetails) {
                String email = ((UserDetails) principal).getUsername();
                updatedBy = userRepository.findByEmail(email)
                        .map(user -> String.valueOf(user.getUserId()))
                        .orElse(email);
            }
        }
        branch.setUpdatedBy(updatedBy);

        branchRepository.save(branch);
    }

    @Override
    public BranchDto updateBranch(Long branchId, BranchDto branchDto) {
        // 1. Find the branch by ID
        Branch branch = branchRepository.findById(branchId).orElseThrow(
                () -> new ResourceNotFoundException("Branch", "id", branchId)
        );

        // Check if the branch is soft-deleted
        if ("Yes".equalsIgnoreCase(branch.getIsDelete())) {
            throw new ResourceNotFoundException("Branch", "id", branchId);
        }

        // 2. Update allowed fields
        branch.setBranchName(branchDto.getBranchName());
        branch.setBranchCode(branchDto.getBranchCode());
        branch.setPrefixRegno(branchDto.getPrefixRegno());
        branch.setIsActive(branchDto.getIsActive());

        // 3. Update audit fields
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        branch.setUpdatedAt(LocalDateTime.now().format(formatter));

        String updatedBy = "System";
        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof UserDetails) {
                String email = ((UserDetails) principal).getUsername();
                updatedBy = userRepository.findByEmail(email)
                        .map(user -> String.valueOf(user.getUserId()))
                        .orElse(email);
            }
        }
        branch.setUpdatedBy(updatedBy);

        // 4. Save to database and return as DTO
        Branch updatedBranch = branchRepository.save(branch);
        BranchDto updatedDto = modelMapper.map(updatedBranch, BranchDto.class);
        updatedDto.setCreatedBy(getUserNameById(updatedDto.getCreatedBy()));
        updatedDto.setUpdatedBy(getUserNameById(updatedDto.getUpdatedBy()));
        return updatedDto;
    }
}