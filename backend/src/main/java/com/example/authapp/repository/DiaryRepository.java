package com.example.authapp.repository;

import com.example.authapp.model.Diary;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import com.example.authapp.model.Status;
import org.springframework.data.mongodb.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface DiaryRepository extends MongoRepository<Diary,String> {

    @Query("{'userId': ?0}")
    List<Diary> findByUserId(String userId);

    @Query(value = "{'userId':?0 , 'status': ?1}",
           sort = "{'createdAt': -1}")
    List<Diary> findByUserIdAndStatusOrderByCreatedAtDesc (String userId,Status status,Pageable pageable );

    @Query("{ 'userId': ?0, 'status': ?3, 'createdAt': { '$gte': ?1 , '$lte': ?2 }}")
    List<Diary> findByUserIdAndCreatedAtBetweenAndStatus(String userId, LocalDateTime start,
                                                         LocalDateTime end, Status status,
                                                         Pageable pageable);

    @Query(value = "{'userId': ?0 , '$text': { '$search': ?1}, 'status': ?2}")
    List<Diary> searchByUserIdAndText(String userId ,String text, Status status, Pageable pageable);

    @Query(value = "{'userId': ?0 , 'folderId': 1, 'status': ?2}",
    sort = "{'createdAt': -1}")
    List<Diary> findByUserIdAndFolderIdAndStatusOrderByCreatedAtDesc(String userId, String folderId,
                                                                     Status status, Pageable pageable);

}
