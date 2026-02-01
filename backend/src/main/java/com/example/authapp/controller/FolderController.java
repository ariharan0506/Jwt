package com.example.authapp.controller;

import com.example.authapp.dto.diaryDto.FolderDto;
import com.example.authapp.model.Folder;
import com.example.authapp.model.Status;
import com.example.authapp.service.DiaryService;
import com.example.authapp.service.FolderService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/folder")
public class FolderController {

    private DiaryService diaryService;
    private FolderService folderService;

    public FolderController(DiaryService diaryService, FolderService folderService) {
        this.diaryService = diaryService;
        this.folderService = folderService;
    }

    @PostMapping("/create")
    public ResponseEntity<FolderDto> createFolder (@RequestBody FolderDto request, Authentication auth){
        return ResponseEntity.ok(folderService.createFolder(request,auth));
    }

    @GetMapping("/fetch/{id}")
    public ResponseEntity<Folder> getFolderById(@PathVariable String id,Authentication auth){
        return ResponseEntity.ok(folderService.getFolderById(id,auth));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Folder> updateFolderById(@RequestBody FolderDto request,
                                                      @PathVariable String id,Authentication auth){
        return ResponseEntity.ok(folderService.updateFolder(request,id,auth));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteFolderById(@PathVariable String id, Authentication auth){
        folderService.deleteFolder(id,auth);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/achieve/id")
    public ResponseEntity<Folder> moveToAchieveFolder(@PathVariable String id, Authentication auth){
        return ResponseEntity.ok(folderService.moveToAchieveFolder(id,auth));
    }

    @GetMapping("/fetch_all")
    public ResponseEntity<List<Folder>> getAllFolderByUserId(@RequestParam(defaultValue = "ACTIVE") Status status, Authentication auth){
        return ResponseEntity.ok(folderService.fetchAllFolderByUserId(status,auth));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Folder>> getFolderByName(@RequestParam String text,Authentication auth){
        return ResponseEntity.ok(folderService.searchFolderByName(text,auth));
    }


}
