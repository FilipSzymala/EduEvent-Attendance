package pl.io.backend.event.service;

public record AttachmentFile(String fileName, String contentType, byte[] content) {
}