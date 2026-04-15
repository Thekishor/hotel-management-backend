package com.hotel_management.service;

import com.cloudinary.Cloudinary;
import com.hotel_management.dto.response.ImageResponse;
import com.hotel_management.exception.BusinessException;
import com.hotel_management.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
@Slf4j
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    public static final long MAX_FILE_SIZE = 5242880; // (5 * 1024 * 1024) = 5MB

    private final Cloudinary cloudinary;

    @Override
    public ImageResponse uploadFile(MultipartFile file) {

        if (file.isEmpty()) {
            throw new BusinessException(ErrorCode.FILE_EMPTY);
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException(ErrorCode.FILE_TOO_LARGE);
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new BusinessException(ErrorCode.INVALID_FILE);
        }

        try {
            Map<?, ?> uploadedFile = cloudinary.uploader()
                    .upload(originalFilename.getBytes(), Map.of("folder", "rooms_hotel"));
            final String public_id = (String) uploadedFile.get("public_id");
            final String secure_url = (String) uploadedFile.get("secure_url");
            return ImageResponse.builder()
                    .secureUrl(secure_url)
                    .publicId(public_id)
                    .build();
        } catch (IOException e) {
            throw new BusinessException(ErrorCode.FILE_UPLOAD_FAILED);
        }
    }

    @Override
    public void deleteFile(String publicId) {
        Map<?, ?> result;
        try {
            result = cloudinary.uploader()
                    .destroy(publicId, Map.of("folder", "rooms_hotel"));
            log.info(result.toString());
        } catch (IOException e) {
            log.error(e.getMessage());
            throw new BusinessException(ErrorCode.FILE_DELETE_FAILED);
        }
    }
}
