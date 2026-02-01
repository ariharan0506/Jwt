package com.example.authapp.service;

import com.example.authapp.dto.diaryDto.DiaryDto;
import com.example.authapp.dto.diaryDto.DiaryRequest;
import com.example.authapp.model.Diary;
import com.example.authapp.model.Status;
import com.example.authapp.model.User;
import com.example.authapp.repository.DiaryRepository;
import com.example.authapp.repository.FolderRepository;
import com.example.authapp.repository.UserRepository;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class DiaryService {

    private UserRepository userRepository;
    private DiaryRepository diaryRepository;
    private FolderRepository folderRepository;

    public DiaryService(UserRepository userRepository, DiaryRepository diaryRepository, FolderRepository folderRepository) {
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

    public @Nullable DiaryDto createdDiary(DiaryRequest request, Authentication authentication) {

        Diary diary = Diary.builder()
                .userId(getCurrentUserId(authentication))
                .title(request.getTitle())
                .content(request.getContent())
                .createdAt(LocalDateTime.now())
                .status(Status.ACTIVE)
                .build();
        diaryRepository.save(diary);

        return new DiaryDto(diary.getId(),diary.getUserId(),diary.getTitle(),
                diary.getContent(),diary.getCreatedAt(),diary.getStatus(),diary.getFolderId(),diary.getFolderName());
    }

    public @Nullable DiaryDto getDiaryById(String id, Authentication currentUserId) {

        Diary diary = diaryRepository.findById(id).orElseThrow(()->
                new BadCredentialsException("Diary Not found!"));

        if(!diary.getUserId().equals(getCurrentUserId(currentUserId))) throw new BadCredentialsException("unauthoriezed! ");

        return new DiaryDto(diary.getId(),diary.getUserId(),diary.getTitle(),
                diary.getContent(),diary.getCreatedAt(),diary.getStatus(),diary.getFolderId(),diary.getFolderName());
    }

    public Diary updateDiary(String id, DiaryRequest request, Authentication currentUserId) {
        Diary diary = diaryRepository.findById(id).orElseThrow(()->
                new BadCredentialsException("invaild DiaryId Check it!"));

        if(!diary.getUserId().equals(getCurrentUserId(currentUserId))) throw new BadCredentialsException("unauthoriezed! ");

        diary.setTitle(request.getTitle());
        diary.setContent(request.getContent());
        return diaryRepository.save(diary);
    }

    public void deleteToTrash(String id, Authentication currentUserId) {
        Diary diary = diaryRepository.findById(id).orElseThrow(()->
                new BadCredentialsException("invalid DiaryId Check it!"));
        if(!diary.getUserId().equals(getCurrentUserId(currentUserId))) throw new BadCredentialsException("unAuthoriezed!");

        diary.setStatus(Status.TRASH);
        diary.setCreatedAt(LocalDateTime.now());
        diaryRepository.save(diary);
    }

    public void deletePermanent(String id,Authentication currentUserId){
        Diary diary = diaryRepository.findById(id).orElseThrow(()->
                new BadCredentialsException("invalid DiaryId Check It!"));
        if(!diary.getUserId().equals(getCurrentUserId(currentUserId))) throw new BadCredentialsException("unAuthoriezed");

        diaryRepository.deleteById(id);
    }

    public @Nullable List<Diary> getRecentDiaryCollection( Status status ,Authentication currentUserId) {

        Pageable pageable = PageRequest.of(0,80,
                Sort.by(Sort.Direction.DESC,"createdAt"));

        List<Diary> diary = diaryRepository.findByUserIdAndStatusOrderByCreatedAtDesc(getCurrentUserId(currentUserId),status,pageable);

        return diary;
    }

    public @Nullable List<Diary> dateWiseDiares(Authentication currentUserId, LocalDateTime start, LocalDateTime end) {

        Pageable pageable = PageRequest.of(0,80,
                Sort.by(Sort.Direction.DESC,"createdAt"));

        return diaryRepository.findByUserIdAndCreatedAtBetweenAndStatus(getCurrentUserId(currentUserId),start,end,Status.ACTIVE,pageable);
    }

    public @Nullable List<Diary> searchByText(String text, Authentication currentUserId) {

        Pageable pageable = PageRequest.of(0,80,
                Sort.by(Sort.Direction.DESC,"createdAt"));

        return diaryRepository.searchByUserIdAndText(getCurrentUserId(currentUserId),text,Status.ACTIVE,pageable);
    }

    public void moveToAchieved(String id, Authentication currentUserId) {
        Diary diary = diaryRepository.findById(id).orElseThrow(()->
                new BadCredentialsException("invalid DiaryId Check it!"));
        if(!diary.getUserId().equals(getCurrentUserId(currentUserId))) throw new BadCredentialsException("unAuthoriezed!");

        diary.setStatus(Status.ACHIEVED);
        diary.setCreatedAt(LocalDateTime.now());
        diaryRepository.save(diary);
    }
}

