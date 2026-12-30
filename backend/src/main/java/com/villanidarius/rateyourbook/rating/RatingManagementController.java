package com.villanidarius.rateyourbook.rating;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//only admins and managers can use /api/v1/management routes, see SecurityConfig
@RestController
@RequestMapping("/api/v1/management/ratings")
@RequiredArgsConstructor
public class RatingManagementController {

    private final RatingService service;

    //recalculates the average rating of every book now, without waiting for the job
    @PostMapping("/recalculate")
    public ResponseEntity<AverageRatingResponse> recalculateAverages(){
        return ResponseEntity.ok(new AverageRatingResponse(service.recalculateAverages()));
    }
}
