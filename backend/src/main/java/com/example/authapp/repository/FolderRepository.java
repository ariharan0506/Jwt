package com.example.authapp.repository;

import com.example.authapp.model.Folder;
import com.example.authapp.model.Status;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Optional;

public interface FolderRepository extends MongoRepository<Folder,String> {

    List<Folder> findByUserId(String userId);

    Optional<Folder> findByIdAndUserId(String folderId, String userId);

    @Query(value = "{'userId':?0 , 'status': ?1}",
            sort = "{'createdAt': -1}")
    List<Folder> findByUserIdAndStatusOrderByCreatedAtDesc (String userId, Status status, Pageable pageable );

    @Query(value = "{'userId': ?0 , 'folderId': 1, 'status': ?2}",
            sort = "{'createdAt': -1}")
    List<Folder> findByUserIdAndFolderIdAndStatusOrderByCreatedAtDesc(String userId, String folderId,
                                                                     Status status, Pageable pageable);

    @Query(value = "{'userId': ?0 , '$text': { '$search': ?1}, 'status': ?2}")
    List<Folder> searchByUserIdAndText(String userId,String text,Status status,Pageable pageable);


    List<Folder> findByUserIdAndFolderNameAndStatusOrderByCreatedAtDesc(String userId,String folderName,Status status,Pageable pageable);
}
