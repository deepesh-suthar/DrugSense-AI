package com.drugsenseai.service;

import com.google.cloud.vision.v1.*;
import com.google.protobuf.ByteString;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Collections;

@Service
public class OCRService {

    private static final Logger logger = LoggerFactory.getLogger(OCRService.class);

    public String extractTextFromImage(MultipartFile image) throws IOException {
        try (ImageAnnotatorClient vision = ImageAnnotatorClient.create()) {

            ByteString imgBytes = ByteString.copyFrom(image.getBytes());
            Image img = Image.newBuilder().setContent(imgBytes).build();

            Feature feat = Feature.newBuilder().setType(Feature.Type.TEXT_DETECTION).build();
            AnnotateImageRequest request = AnnotateImageRequest.newBuilder()
                    .addFeatures(feat)
                    .setImage(img)
                    .build();

            BatchAnnotateImagesResponse response = vision.batchAnnotateImages(Collections.singletonList(request));

            // ✅ FIX: Changed .getFirst() to the universally compatible .get(0)
            AnnotateImageResponse res = response.getResponsesList().get(0);

            if (res.hasError()) {
                logger.error("Error from Vision API: {}", res.getError().getMessage());
                return "Error extracting text from image.";
            }

            TextAnnotation annotation = res.getFullTextAnnotation();
            return annotation.getText().replace("\n", " ");

        } catch (Exception e) {
            logger.error("Failed to process image due to an internal error.", e);
            return "Failed to process image due to an internal error.";
        }
    }
}