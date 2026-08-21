package com.campusconnect.service;

import com.cloudinary.Cloudinary;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UploadServiceTest {

    @Test
    void uploadImage_rejectsUnsupportedContentType() {
        UploadService service = new UploadService(Mockito.mock(Cloudinary.class));
        ReflectionTestUtils.setField(service, "cloudName", "demo-cloud");

        MockMultipartFile file = new MockMultipartFile("file", "resume.pdf", "application/pdf", "not an image".getBytes());

        assertThatThrownBy(() -> service.uploadImage(file))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unsupported file type");
    }

    @Test
    void uploadImage_rejectsOversizedFile() {
        UploadService service = new UploadService(Mockito.mock(Cloudinary.class));
        ReflectionTestUtils.setField(service, "cloudName", "demo-cloud");

        byte[] tooBig = new byte[11 * 1024 * 1024]; // 11MB > 10MB limit
        MockMultipartFile file = new MockMultipartFile("file", "big.png", "image/png", tooBig);

        assertThatThrownBy(() -> service.uploadImage(file))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("10MB");
    }

    @Test
    void uploadImage_withoutCloudinaryConfigured_throwsIllegalState() {
        UploadService service = new UploadService(Mockito.mock(Cloudinary.class));
        ReflectionTestUtils.setField(service, "cloudName", "");

        MockMultipartFile file = new MockMultipartFile("file", "avatar.png", "image/png", "fake-bytes".getBytes());

        assertThatThrownBy(() -> service.uploadImage(file))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Cloudinary is not configured");
    }

    @Test
    void uploadImage_rejectsEmptyFile() {
        UploadService service = new UploadService(Mockito.mock(Cloudinary.class));
        MockMultipartFile file = new MockMultipartFile("file", "empty.png", "image/png", new byte[0]);

        assertThatThrownBy(() -> service.uploadImage(file))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("No file provided");
    }
}
