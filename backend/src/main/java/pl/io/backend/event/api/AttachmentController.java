package pl.io.backend.event.api;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import pl.io.backend.event.domain.enums.AttachmentType;
import pl.io.backend.event.integration.provided.EventInfo;
import pl.io.backend.event.service.AttachmentFile;
import pl.io.backend.event.service.EventQueryService;
import pl.io.backend.event.service.EventService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@RestController
@RequestMapping("/api/events/{eventId}/attachments")
public class AttachmentController {

    private final EventService eventService;
    private final EventQueryService queryService;

    public AttachmentController(EventService eventService, EventQueryService queryService) {
        this.eventService = eventService;
        this.queryService = queryService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public EventInfo upload(@RequestHeader(value = CurrentUser.HEADER, required = false) UUID userId,
                            @PathVariable UUID eventId,
                            @RequestParam("file") MultipartFile file,
                            @RequestParam(defaultValue = "FILE") AttachmentType type,
                            @RequestParam(required = false) String description) throws IOException {
        eventService.addAttachment(userId, eventId, type, description,
                file.getOriginalFilename(), file.getContentType(), file.getBytes());
        return queryService.getEventDetails(userId, eventId);
    }

    @GetMapping("/{attachmentId}")
    public ResponseEntity<byte[]> download(@RequestHeader(value = CurrentUser.HEADER, required = false) UUID userId,
                                           @PathVariable UUID eventId,
                                           @PathVariable UUID attachmentId) {
        AttachmentFile file = queryService.getAttachmentFile(userId, eventId, attachmentId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(file.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline().filename(file.fileName(), StandardCharsets.UTF_8).build().toString())
                .body(file.content());
    }

    @DeleteMapping("/{attachmentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@RequestHeader(value = CurrentUser.HEADER, required = false) UUID userId,
                       @PathVariable UUID eventId,
                       @PathVariable UUID attachmentId) {
        eventService.removeAttachment(userId, eventId, attachmentId);
    }
}