package com.devcors.javaacademy.lesson5.facade;

import com.devcors.javaacademy.lesson5.service.OutputService;
import org.springframework.stereotype.Component;

@Component
public class OutputFacadeImpl implements OutputFacade {

    private final OutputService numericTextOutputService;
    private final OutputService stringOutputService;

    public OutputFacadeImpl(OutputService numericTextOutputService, OutputService stringOutputService) {
        this.stringOutputService = stringOutputService;
        this.numericTextOutputService = numericTextOutputService;
    }

    @Override
    public String outputText() {
        return stringOutputService.output();
    }

    @Override
    public String outputNumber() {
        return numericTextOutputService.output();
    }
}
