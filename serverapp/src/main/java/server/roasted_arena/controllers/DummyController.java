package server.roasted_arena.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.*;
import server.roasted_arena.exception.*;

@RestController
@RequestMapping("/test-exceptions")
public class DummyController {

    @Operation(
            summary = "Trigger CreationNotFoundException (404)",
            description = "Simulasi resource Creation tidak ditemukan. " +
                    "Gunakan untuk mengetes handler 404 di GlobalExceptionHandler."
    )
    @ApiResponse(
            responseCode = "404",
            description = "Creation not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @GetMapping("/creation-not-found")
    public void throwCreationNotFound() {
        throw new CreationNotFoundException("Dummy: Creation dengan ID ini tidak ditemukan.");
    }

    @Operation(
            summary = "Trigger FeedbackNotFoundException (404)",
            description = "Simulasi resource Feedback tidak ditemukan."
    )
    @ApiResponse(
            responseCode = "404",
            description = "Feedback not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @GetMapping("/feedback-not-found")
    public void throwFeedbackNotFound() {
        throw new FeedbackNotFoundException("Dummy: Feedback dengan ID ini tidak ditemukan.");
    }

    @Operation(
            summary = "Trigger IllegalArgumentException (400)",
            description = "Simulasi kesalahan input yang tidak valid."
    )
    @ApiResponse(
            responseCode = "400",
            description = "Invalid argument",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @GetMapping("/illegal-argument")
    public void throwIllegalArgument() {
        throw new IllegalArgumentException("Dummy: Argumen yang diberikan tidak valid.");
    }

    @Operation(
            summary = "Trigger InvalidFeedbackTypeException (400)",
            description = "Simulasi tipe feedback tidak valid. Harus ROASTING atau TOSTING."
    )
    @ApiResponse(
            responseCode = "400",
            description = "Invalid feedback type",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @GetMapping("/invalid-feedback-type")
    public void throwInvalidFeedbackType() {
        throw new InvalidFeedbackTypeException("Dummy: Tipe feedback harus ROASTING atau TOSTING.");
    }

    @Data
    static class ValidationTestDto {
        @NotNull(message = "Field 'requiredField' tidak boleh null")
        private String requiredField;
    }

    @Operation(
            summary = "Trigger MethodArgumentNotValidException (400)",
            description = "Kirim request POST dengan body kosong `{}` untuk memicu validasi gagal."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Data valid"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    @PostMapping("/validation-error")
    public String testValidation(@Valid @RequestBody ValidationTestDto dto) {
        return "Data Anda valid: " + dto.getRequiredField();
    }

    @Operation(
            summary = "Trigger DataIntegrityViolationException (409)",
            description = "Simulasi error konflik data, misalnya duplikasi email."
    )
    @ApiResponse(
            responseCode = "409",
            description = "Data conflict",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @GetMapping("/data-conflict")
    public void throwDataConflict() {
        throw new DataIntegrityViolationException("Dummy: Pelanggaran unique constraint (misal: email sudah terdaftar).");
    }

    @Operation(
            summary = "Trigger Generic Exception (500)",
            description = "Simulasi error tak terduga seperti NullPointerException."
    )
    @ApiResponse(
            responseCode = "500",
            description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @GetMapping("/internal-error")
    public void throwInternalError() {
        String s = null;
        s.length();
    }
}
