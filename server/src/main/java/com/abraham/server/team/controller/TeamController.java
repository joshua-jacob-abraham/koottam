package com.abraham.server.team.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.abraham.server.team.dto.CreateTeamRequest;
import com.abraham.server.team.dto.TeamResponse;
import com.abraham.server.team.dto.TeamSummaryResponse;
import com.abraham.server.team.dto.UpdateTeamRequest;
import com.abraham.server.team.service.TeamService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/teams")
public class TeamController {
    private final TeamService teamService;

    @PostMapping
    public ResponseEntity<TeamResponse> createTeam(@Valid @RequestBody CreateTeamRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(teamService.createTeam(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TeamResponse> getTeam(@PathVariable UUID id){
        return ResponseEntity.ok(teamService.getTeam(id));
    }

    @GetMapping("/feed")
    public ResponseEntity<List<TeamSummaryResponse>> getFeed(){
        return ResponseEntity.ok(teamService.getFeed());
    }

    @PutMapping("/{id}")
    public ResponseEntity<TeamResponse> updateTeam(@Valid @RequestBody UpdateTeamRequest request, @PathVariable UUID id){
        return ResponseEntity.ok(teamService.updateTeam(request, id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTeam(@PathVariable UUID id) {
        teamService.deleteTeam(id);
        return ResponseEntity.noContent().build();
    }
}
