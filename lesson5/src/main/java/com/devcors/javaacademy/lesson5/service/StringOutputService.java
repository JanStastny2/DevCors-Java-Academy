package com.devcors.javaacademy.lesson5.service;

import com.devcors.javaacademy.lesson5.repository.DocumentRepository;
import org.springframework.stereotype.Service;

@Service
public class StringOutputService implements OutputService {

    private final DocumentRepository documentRepository;

    public StringOutputService(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    @Override
    public String output() {
        return documentRepository.retrieveConcatenatedText();
    }
}
