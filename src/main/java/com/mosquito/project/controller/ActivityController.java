package com.mosquito.project.controller;

import com.mosquito.project.domain.Activity;
import com.mosquito.project.dto.CreateActivityRequest;
import com.mosquito.project.dto.UpdateActivityRequest;
import com.mosquito.project.dto.ActivityStatsResponse;
import com.mosquito.project.dto.ActivityGraphResponse;
import com.mosquito.project.service.ActivityService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/activities")
public class ActivityController {

    private final ActivityService activityService;

    public ActivityController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @PostMapping
    public ResponseEntity<Activity> createActivity(@Valid @RequestBody CreateActivityRequest request) {
        Activity createdActivity = activityService.createActivity(request);
        return new ResponseEntity<>(createdActivity, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Activity> updateActivity(@PathVariable Long id, @Valid @RequestBody UpdateActivityRequest request) {
        Activity updatedActivity = activityService.updateActivity(id, request);
        return ResponseEntity.ok(updatedActivity);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Activity> getActivityById(@PathVariable Long id) {
        Activity activity = activityService.getActivityById(id);
        return ResponseEntity.ok(activity);
    }

    @GetMapping("/{id}/stats")
    public ResponseEntity<ActivityStatsResponse> getActivityStats(@PathVariable Long id) {
        ActivityStatsResponse stats = activityService.getActivityStats(id);
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/{id}/graph")
    public ResponseEntity<ActivityGraphResponse> getActivityGraph(@PathVariable Long id) {
        ActivityGraphResponse graph = activityService.getActivityGraph(id);
        return ResponseEntity.ok(graph);
    }
}