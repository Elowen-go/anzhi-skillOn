package com.skillon.controller;

import com.skillon.entity.Response;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping({"/api/files", "/files"})
public class FileController {

    private static final long MAX_IMAGE_SIZE = 10 * 1024 * 1024;
    private static final String[] ALLOWED_EXTENSIONS = {".jpg", ".jpeg", ".png", ".gif", ".webp"};

    @Value("${file.upload.path}")
    private String uploadPath;

    @PostMapping("/upload")
    @PreAuthorize("isAuthenticated()")
    public Response<String> uploadFile(@RequestParam("file") MultipartFile file) {
        return saveImage(file, uploadPath, "");
    }

    @PostMapping("/badge-upload")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<String> uploadBadge(@RequestParam("file") MultipartFile file) {
        return saveImage(file, uploadPath + File.separator + "badges", "badges/");
    }

    @PostMapping("/coupon-upload")
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<String> uploadCouponImage(@RequestParam("file") MultipartFile file) {
        return saveImage(file, uploadPath + File.separator + "coupons", "coupons/");
    }

    @GetMapping("/**")
    public ResponseEntity<Resource> downloadFile(HttpServletRequest request) {
        try {
            String filePath = extractFilePath(request.getRequestURI());
            if (filePath == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
            }

            filePath = java.net.URLDecoder.decode(filePath, java.nio.charset.StandardCharsets.UTF_8);
            Path root = Paths.get(uploadPath).toAbsolutePath().normalize();
            Path requested = root.resolve(filePath).normalize();
            if (!requested.startsWith(root)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
            }

            File file = requested.toFile();
            if (!file.exists() || !file.isFile()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
            }

            Resource resource = new FileSystemResource(file);
            String encodedFileName = java.net.URLEncoder.encode(file.getName(), java.nio.charset.StandardCharsets.UTF_8);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename*=UTF-8''" + encodedFileName)
                    .contentLength(file.length())
                    .contentType(resolveMediaType(file.getName()))
                    .body(resource);
        } catch (Exception e) {
            log.error("File download failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    private Response<String> saveImage(MultipartFile file, String targetPath, String returnPrefix) {
        if (file.isEmpty() || file.getSize() > MAX_IMAGE_SIZE) {
            return Response.error(400, "File is empty or too large");
        }

        try {
            File directory = new File(targetPath);
            if (!directory.exists() && !directory.mkdirs()) {
                return Response.error(500, "Upload directory creation failed");
            }

            String fileExtension = getAllowedExtension(file.getOriginalFilename());
            if (fileExtension == null || !isValidImageContent(file, fileExtension)) {
                return Response.error(400, "Only jpg, jpeg, png, gif and webp images are supported");
            }

            String fileName = UUID.randomUUID() + fileExtension;
            File dest = new File(directory, fileName);
            file.transferTo(dest);
            return Response.success(returnPrefix + fileName);
        } catch (IOException e) {
            log.error("File upload failed", e);
            return Response.error(500, "File upload failed");
        }
    }

    private String extractFilePath(String requestURI) {
        if (requestURI.startsWith("/api/files/")) {
            return requestURI.substring("/api/files/".length());
        }
        if (requestURI.startsWith("/files/")) {
            return requestURI.substring("/files/".length());
        }
        return null;
    }

    private MediaType resolveMediaType(String fileName) {
        String lower = fileName.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
            return MediaType.IMAGE_JPEG;
        }
        if (lower.endsWith(".gif")) {
            return MediaType.IMAGE_GIF;
        }
        if (lower.endsWith(".webp")) {
            return new MediaType("image", "webp");
        }
        return MediaType.IMAGE_PNG;
    }

    private String getAllowedExtension(String originalFilename) {
        if (originalFilename == null) {
            return null;
        }
        String lower = originalFilename.toLowerCase(Locale.ROOT);
        for (String extension : ALLOWED_EXTENSIONS) {
            if (lower.endsWith(extension)) {
                return extension;
            }
        }
        return null;
    }

    private boolean isValidImageContent(MultipartFile file, String extension) throws IOException {
        byte[] header = new byte[12];
        int length;
        try (InputStream inputStream = file.getInputStream()) {
            length = inputStream.read(header);
        }
        if (length < 4) {
            return false;
        }
        return switch (extension) {
            case ".jpg", ".jpeg" -> isJpeg(header, length);
            case ".png" -> isPng(header, length);
            case ".gif" -> isGif(header, length);
            case ".webp" -> isWebp(header, length);
            default -> false;
        };
    }

    private boolean isJpeg(byte[] header, int length) {
        return length >= 3 && (header[0] & 0xFF) == 0xFF && (header[1] & 0xFF) == 0xD8 && (header[2] & 0xFF) == 0xFF;
    }

    private boolean isPng(byte[] header, int length) {
        return length >= 8
                && (header[0] & 0xFF) == 0x89 && header[1] == 0x50 && header[2] == 0x4E && header[3] == 0x47
                && header[4] == 0x0D && header[5] == 0x0A && header[6] == 0x1A && header[7] == 0x0A;
    }

    private boolean isGif(byte[] header, int length) {
        return length >= 6 && header[0] == 0x47 && header[1] == 0x49 && header[2] == 0x46
                && header[3] == 0x38 && (header[4] == 0x37 || header[4] == 0x39) && header[5] == 0x61;
    }

    private boolean isWebp(byte[] header, int length) {
        return length >= 12 && header[0] == 0x52 && header[1] == 0x49 && header[2] == 0x46 && header[3] == 0x46
                && header[8] == 0x57 && header[9] == 0x45 && header[10] == 0x42 && header[11] == 0x50;
    }
}
