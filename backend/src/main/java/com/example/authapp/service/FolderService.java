package com.example.authapp.service;

import com.example.authapp.dto.diaryDto.FolderDto;
import com.example.authapp.exception.ResourceNotFoundException;
import com.example.authapp.model.Folder;
import com.example.authapp.model.Status;
import com.example.authapp.model.User;
import com.example.authapp.repository.DiaryRepository;
import com.example.authapp.repository.FolderRepository;
import com.example.authapp.repository.UserRepository;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.querydsl.QPageRequest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Service
public class FolderService {


    private DiaryRepository diaryRepository;
    private FolderRepository folderRepository;
    private UserRepository userRepository;

    public FolderService(UserRepository userRepository, DiaryRepository diaryRepository, FolderRepository folderRepository) {
        this.userRepository = userRepository;
        this.diaryRepository = diaryRepository;
        this.folderRepository = folderRepository;
    }

    private String getCurrentUserId(Authentication auth){
        String email = auth.getPrincipal().toString();
        User user = userRepository.findByEmail(email).orElseThrow();
        String userId = user.getId();
        return userId;
    }

    public Pageable pageable (int start,int end) {
        return PageRequest.of(start,end,
                Sort.by(Sort.Direction.DESC,"createdAt"));
    }


    public @Nullable FolderDto createFolder(FolderDto request, Authentication auth) {
        Folder folder = Folder.builder()
                .userId(getCurrentUserId(auth))
                .folderName(request.getFolderName())
                .createdAt(LocalDateTime.now())
                .status(Status.ACTIVE)
                .build();

        folderRepository.save(folder);
        return new FolderDto(folder.getId(),folder.getUserId(),folder.getFolderName(),folder.getCreatedAt(),folder.getStatus());
    }

    public @Nullable Folder getFolderById(String id, Authentication auth) {
       return  folderRepository.findByIdAndUserId(id,getCurrentUserId(auth)).orElseThrow(()-> new ResourceNotFoundException("folder not found"));
    }

    public Folder updateFolder(FolderDto request, String id, Authentication auth){
        Folder folder = folderRepository.findByIdAndUserId(id,getCurrentUserId(auth))
                .orElseThrow(()-> new ResourceNotFoundException("folder not found"));

        folder.setFolderName(request.getFolderName());

        return folderRepository.save(folder);

    }

    public void deleteFolder(String id, Authentication auth){

        Folder folder = folderRepository.findByIdAndUserId(id,getCurrentUserId(auth))
                .orElseThrow(()-> new ResourceNotFoundException("folder not found"));

        folderRepository.deleteById(folder.getId());
    }

    public Folder moveToAchieveFolder(String id, Authentication auth) {

        Folder folder = folderRepository.findByIdAndUserId(id,getCurrentUserId(auth))
                .orElseThrow(()-> new ResourceNotFoundException("folder not found"));

        folder.setStatus(Status.ACHIEVED);

        return  folderRepository.save(folder);
    }

    public @Nullable List<Folder> fetchAllFolderByUserId(Status status, Authentication auth) {

        return folderRepository.findByUserIdAndStatusOrderByCreatedAtDesc(getCurrentUserId(auth),status,pageable(0,80));
    }

    public @Nullable List<Folder> searchFolderByName(String text, Authentication auth) {

        return folderRepository.searchByUserIdAndText(
                getCurrentUserId(auth), text, Status.ACTIVE, pageable(0, 50));
    }
}
