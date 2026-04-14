package com.hotel_management.service;

import com.hotel_management.dto.response.ImageResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface FileService {

    ImageResponse uploadFile(MultipartFile file);

    void deleteFile(String imgUrl) throws IOException;
}
