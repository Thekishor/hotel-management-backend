package com.hotel_management.dto.response;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Builder
public class ImageResponse {

    private String secureUrl;
    private String publicId;
}
