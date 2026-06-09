package com.techmedic.crashcart.opening;

import com.techmedic.crashcart.opening.dto.*;
import com.techmedic.crashcart.report.AuditReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/openings")
@RequiredArgsConstructor
public class CartOpeningController {

    private final CartOpeningService openingService;
    private final AuditReportService reportService;

    // Inicia una nueva apertura del carro
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'NURSE')")
    public ResponseEntity<CartOpeningResponse> startOpening(
            @Valid @RequestBody CartOpeningRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(openingService.startOpening(request));
    }

    // Escanea un código de barras y agrega el ítem a la apertura
    @PostMapping("/{id}/scan")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'NURSE')")
    public ResponseEntity<CartOpeningLineResponse> scanItem(
            @PathVariable Long id,
            @Valid @RequestBody ScanRequest request) {
        return ResponseEntity.ok(openingService.scanItem(id, request));
    }

    // Agrega un ítem manualmente (equipos biomédicos, ítems sin barcode)
    @PostMapping("/{id}/lines")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'NURSE')")
    public ResponseEntity<CartOpeningLineResponse> addManualLine(
            @PathVariable Long id,
            @Valid @RequestBody ManualLineRequest request) {
        return ResponseEntity.ok(openingService.addManualLine(id, request));
    }

    // Cierra la apertura y calcula el cumplimiento vs protocolo
    @PostMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'NURSE')")
    public ResponseEntity<CartOpeningResponse> completeOpening(
            @PathVariable Long id,
            @Valid @RequestBody CompleteOpeningRequest request) {
        return ResponseEntity.ok(openingService.completeOpening(id, request));
    }

    // Consulta el detalle de una apertura con todas sus líneas
    @GetMapping("/{id}")
    public ResponseEntity<CartOpeningResponse> getOpening(@PathVariable Long id) {
        return ResponseEntity.ok(openingService.findById(id));
    }

    // Historial de aperturas de un carro
    @GetMapping("/cart/{cartId}")
    public ResponseEntity<List<CartOpeningResponse>> getOpeningsByCart(
            @PathVariable Long cartId) {
        return ResponseEntity.ok(openingService.findByCart(cartId));
    }

    // Genera el acta de verificación en PDF para descargar o imprimir
    @GetMapping(value = "/{id}/report", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> getReport(@PathVariable Long id) {
        byte[] pdf = reportService.generateReport(id);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("acta-carro-paro-" + id + ".pdf")
                .build());
        return ResponseEntity.ok()
                .headers(headers)
                .body(pdf);
    }
}
