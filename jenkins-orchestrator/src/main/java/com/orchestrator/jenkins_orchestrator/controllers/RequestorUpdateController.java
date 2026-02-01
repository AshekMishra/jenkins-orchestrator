package com.orchestrator.jenkins_orchestrator.controllers;

import com.orchestrator.jenkins_orchestrator.dtos.RequestorDto;
import com.orchestrator.jenkins_orchestrator.services.RequestorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class RequestorUpdateController {

    private final RequestorService requestorService;

    @PostMapping("/user")
    public ResponseEntity<?> addRequestor(@RequestBody RequestorDto requestorDto) {
        return ResponseEntity.ok(requestorService.addRequestor(requestorDto));
    }

    @DeleteMapping("/user")
    public ResponseEntity<?> removeRequestor(@RequestParam UUID requestorId) {
        return ResponseEntity.ok(requestorService.removeRequestor(requestorId));
    }
}
