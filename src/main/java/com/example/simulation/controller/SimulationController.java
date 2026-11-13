package com.example.simulation.controller;

import com.example.simulation.dto.*;
import com.example.simulation.enums.ExportFormat;
import com.example.simulation.exception.CustomerNotFoundException;
import com.example.simulation.service.MessageHelper;
import com.example.simulation.service.SimulationExporter;
import com.example.simulation.service.SimulationExporterFactory;
import com.example.simulation.service.SimulationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Slf4j
@RestController
@RequestMapping("/simulations")
public class SimulationController {
    private final SimulationService simulationService;
    private final SimulationExporterFactory exporterFactory;

    public SimulationController(
        SimulationService simulationService,
        SimulationExporterFactory exporterFactory
    ) {
        this.simulationService = simulationService;
        this.exporterFactory = exporterFactory;
    }

    @PostMapping("/customers/{customerId}")
    public ResponseEntity<?> save(
        @PathVariable Long customerId,
        @RequestBody
        @Valid
        @Size(min = 1, max = 5)
        List<@Valid SimulationRequest> requests
    ) {
        log.info("Creating {} simulations to the customer {}", requests.size(), customerId);

        try {
            List<SimulationResponse> response = simulationService.save(customerId, requests);

            return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
        } catch (CustomerNotFoundException e) {
            log.error(e.getMessage());

            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            log.error("{} {}", MessageHelper.get("internal.server.error.customer.simulation"), requests, e);

            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .build();
        }
    }

    @GetMapping("/customers/{customerId}")
    public ResponseEntity<?> findByCustomerId(
        @PathVariable Long customerId,

        @RequestParam(defaultValue = "JSON")
        ExportFormat format,

        @RequestParam(defaultValue = "1")
        @Min(value = 1)
        int page,

        @RequestParam(name = "quantity_per_page", defaultValue = "10")
        @Min(value = 1)
        @Max(value = 100)
        int quantityPerPage
    ) {
        try {
            Page<SimulationResponse> simulations = simulationService.findByCustomerId(
                customerId,
                // The pagination index starts on zero
                PageRequest.of(page - 1, quantityPerPage)
            );

            return switch (format) {
                case JSON -> ResponseEntity.ok(PageResponse.from(simulations));
                case CSV, TXT -> buildExportResponse(simulations, customerId, format);
            };
        } catch (CustomerNotFoundException e) {
            log.error(e.getMessage());

            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .build();
        } catch (Exception e) {
            log.error("{} {}", MessageHelper.get("internal.server.error.customer.simulation"), customerId, e);

            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .build();
        }
    }

    private ResponseEntity<byte[]> buildExportResponse(
        Page<SimulationResponse> simulations,
        Long customerId,
        ExportFormat format
    ) throws IOException {
        Optional<SimulationExporter> result = exporterFactory.find(format);

        if (result.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        SimulationExporter exporter = result.get();

        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(exporter.contentType()))
            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"" + exporter.filename(customerId) + "\""
            )
            .body(exporter.export(simulations.getContent()));
    }
}