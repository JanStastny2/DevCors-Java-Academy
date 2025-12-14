package com.devcors.javaacademy.lesson5.service;

import com.devcors.javaacademy.lesson5.repository.DocumentRepository;
import org.springframework.stereotype.Service;

@Service
public class NumericTextOutputService implements OutputService {

    private final DocumentRepository documentRepository;

    public NumericTextOutputService(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    @Override
    public String output() {
        return documentRepository.retrieveNumber().toString();
    }
}
