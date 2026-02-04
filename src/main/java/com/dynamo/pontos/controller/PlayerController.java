package com.dynamo.pontos.controller;

import com.dynamo.pontos.dto.ScoreDto;
import com.dynamo.pontos.entity.PlayerHistoryEntity;
import io.awspring.cloud.dynamodb.DynamoDbTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest;

import java.util.List;

@RestController
@RequestMapping("/v1/players")
public class PlayerController {

    private DynamoDbTemplate dynamoDbTemplate;


    public PlayerController(DynamoDbTemplate dynamoDbTemplate) {
        this.dynamoDbTemplate = dynamoDbTemplate;
    }

    @PostMapping("/{username}/games")
    public ResponseEntity<Void> save(@PathVariable("username") String username,
                                     @RequestBody ScoreDto scoreDto){
        var entity = PlayerHistoryEntity.fromScore(username, scoreDto);
        dynamoDbTemplate.save(entity);
        return ResponseEntity.ok().build();

    }

    @GetMapping("/{username}/games")
    public ResponseEntity<List<PlayerHistoryEntity>> list(@PathVariable("username") String username){
        var key = Key.builder()
                .partitionValue(username)
                .build();

        var condition = QueryConditional.keyEqualTo(key);

        var query = QueryEnhancedRequest.builder()
                .queryConditional(condition)
                .build();

        var listsPlayerHistoryEntity = dynamoDbTemplate.query(query, PlayerHistoryEntity.class);

        return ResponseEntity.ok(listsPlayerHistoryEntity.items().stream().toList());

    }

    @GetMapping("/{username}/games/{gameId}")
    public ResponseEntity<PlayerHistoryEntity> findById(@PathVariable("username") String username,
                                                        @PathVariable("gameId") String gameId){
        var key = Key.builder()
                .partitionValue(username)
                .sortValue(gameId)
                .build();
        var entity = dynamoDbTemplate.load(key, PlayerHistoryEntity.class);
        return entity != null ? ResponseEntity.ok(entity) : ResponseEntity.notFound().build();

    }

    @PutMapping("/{username}/games/{gameId}")
    public ResponseEntity<Void> updateScore(@PathVariable("username") String username,
                                                        @PathVariable("gameId") String gameId,
                                                           @RequestBody ScoreDto scoreDto) {
        var key = Key.builder()
                .partitionValue(username)
                .sortValue(gameId)
                .build();
        var entity = dynamoDbTemplate.load(key, PlayerHistoryEntity.class);

        if (entity == null) {
            return ResponseEntity.notFound().build();
        }
        entity.setScore(scoreDto.score());
        dynamoDbTemplate.save(entity);
        return ResponseEntity.ok().build();
        //return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{username}/games/{gameId}")
    public ResponseEntity<Void> delete(@PathVariable("username") String username,
                                            @PathVariable("gameId") String gameId) {
        var key = Key.builder()
                .partitionValue(username)
                .sortValue(gameId)
                .build();
        var entity = dynamoDbTemplate.load(key, PlayerHistoryEntity.class);

        if (entity == null) {
            return ResponseEntity.notFound().build();
        }
        dynamoDbTemplate.delete(entity);
        return ResponseEntity.ok().build();
        //return ResponseEntity.noContent().build();
    }




}
