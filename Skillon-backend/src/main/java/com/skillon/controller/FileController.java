package com.skillon.controller;

import com.skillon.entity.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;


/**
 * 文件控制器
 */
@RestController
@RequestMapping({"/api/files", "/files"})
@CrossOrigin(origins = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
public class FileController {

    @Value("${file.upload.path}")
    private String uploadPath;

    @Value("${file.upload.url}")
    private String uploadUrl;

    /**
     * 上传文件
     * @param file 文件对象
     * @return 文件访问URL或错误信息
     */
    @PostMapping("/upload")
    public Response<String> uploadFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Response.error(400, "文件不能为空");
        }

        try {
            // 确保上传目录存在
            File directory = new File(uploadPath);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String fileName = UUID.randomUUID().toString() + fileExtension;

            // 保存文件
            File dest = new File(uploadPath + File.separator + fileName);
            file.transferTo(dest);

            // 返回文件名（不是完整URL，更灵活）
            return Response.success(fileName);
        } catch (IOException e) {
            e.printStackTrace();
            return Response.error(500, "文件上传失败");
        }
    }

    /**
     * 下载文件（支持子目录）
     * @param filePath 文件路径或错误信息
     * @return 文件资源或错误信息
     */
    @GetMapping("/**")
    public ResponseEntity<Resource> downloadFile(jakarta.servlet.http.HttpServletRequest request) {
        try {
            String requestURI = request.getRequestURI();
            System.out.println("收到文件请求: " + requestURI);
            
            String filePath;
            if (requestURI.startsWith("/api/files/")) {
                filePath = requestURI.substring("/api/files/".length());
            } else if (requestURI.startsWith("/files/")) {
                filePath = requestURI.substring("/files/".length());
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
            }
            
            // URL解码处理中文文件名
            filePath = java.net.URLDecoder.decode(filePath, "UTF-8");
            System.out.println("解码后的文件路径: " + filePath);
            System.out.println("uploadPath: " + uploadPath);
            
            File file = new File(uploadPath + File.separator + filePath);
            System.out.println("完整文件路径: " + file.getAbsolutePath());
            System.out.println("文件是否存在: " + file.exists());
            
            if (!file.exists()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
            }

            Resource resource = new FileSystemResource(file);
            HttpHeaders headers = new HttpHeaders();
            // URL编码文件名，避免中文导致的错误
            String encodedFileName = java.net.URLEncoder.encode(file.getName(), "UTF-8");
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "inline; filename*=UTF-8''" + encodedFileName);

            // 根据文件类型设置Content-Type
            MediaType mediaType = MediaType.IMAGE_PNG;
            String fileName = file.getName().toLowerCase();
            if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) {
                mediaType = MediaType.IMAGE_JPEG;
            } else if (fileName.endsWith(".png")) {
                mediaType = MediaType.IMAGE_PNG;
            } else if (fileName.endsWith(".gif")) {
                mediaType = MediaType.IMAGE_GIF;
            } else if (fileName.endsWith(".webp")) {
                mediaType = new MediaType("image", "webp");
            }

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(file.length())
                    .contentType(mediaType)
                    .body(resource);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
    
    /**
     * 上传徽章图片
     * @param file 徽章图片文件
     * @return 文件访问URL或错误信息
     */
    @PostMapping("/badge-upload")
    public Response<String> uploadBadge(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Response.error(400, "文件不能为空");
        }

        try {
            // 徽章上传目录
            String badgePath = uploadPath + File.separator + "badges";
            File directory = new File(badgePath);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String fileName = UUID.randomUUID().toString() + fileExtension;

            // 保存文件
            File dest = new File(badgePath + File.separator + fileName);
            file.transferTo(dest);

            // 返回完整的访问URL
            String badgeUrl = uploadUrl + "/badges/" + fileName;
            return Response.success(badgeUrl);
        } catch (IOException e) {
            e.printStackTrace();
            return Response.error(500, "徽章上传失败");
        }
    }
}
