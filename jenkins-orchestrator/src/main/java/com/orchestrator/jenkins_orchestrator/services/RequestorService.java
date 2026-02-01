package com.orchestrator.jenkins_orchestrator.services;


import com.orchestrator.jenkins_orchestrator.dtos.RequestorDto;
import com.orchestrator.jenkins_orchestrator.entities.Requestor;
import com.orchestrator.jenkins_orchestrator.repositories.RequestorRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RequestorService {

    private final RequestorRepository requestorRepository;

    public String addRequestor(RequestorDto requestorDto) {
        Requestor requestor = new Requestor();
        requestor.setRequestorRole(requestorDto.getRequestorRole());
        requestor.setName(requestorDto.getName());
        requestor.setUpdatedAt(new Date());
        requestorRepository.save(requestor);
        return "Requestor Added";
    }


    public String removeRequestor(UUID requestorId) {
        requestorRepository.deleteById(requestorId);
        return "Requestor Deleted";
    }
}
