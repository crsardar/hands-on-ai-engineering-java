package com.crsardar.ai.java.ai.image;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequestMapping("/ai-test")
public class ImageController {

    @Autowired
    @Qualifier("geminiChatClient")
    private ChatClient geminiChatClient;

    @Value("classpath:image.png")
    private Resource imageResource;

    @GetMapping("/image")
    public String describeImage() {

        Media media = Media.builder()
                .mimeType(MimeTypeUtils.IMAGE_PNG)
                .data(imageResource)
                .build();

        UserMessage message = UserMessage.builder()
                .text("What is in this picture? Answer in one sentence.")
                .media(media)
                .build();

        log.info("describeImage: sending image '{}' with prompt", imageResource.getFilename());

        return geminiChatClient.prompt(new Prompt(message))
                .call()
                .content();
    }

    /**
     * Accepts an uploaded image (multipart/form-data) and an optional question.
     */
    @PostMapping(value = "/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> describeUploadedImage(
            @RequestParam("image") MultipartFile multiPartImage,
            @RequestParam(value = "question", defaultValue = "What is in this picture? Answer in one sentence.") String question) {

        if (multiPartImage.isEmpty()) {
            return ResponseEntity.badRequest().body("Image file is empty.");
        }

        String contentType = multiPartImage.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                    .body("Only image files are supported, got: " + contentType);
        }

        Media media = Media.builder()
                .mimeType(MimeTypeUtils.parseMimeType(contentType))
                .data(multiPartImage.getResource())
                .build();

        UserMessage message = UserMessage.builder()
                .text(question)
                .media(media)
                .build();

        log.info("describeUploadedImage: image='{}', type={}, size={} bytes, question='{}'",
                multiPartImage.getOriginalFilename(), contentType, multiPartImage.getSize(), question);

        String answer = geminiChatClient.prompt(new Prompt(message))
                .call()
                .content();

        return ResponseEntity.ok(answer);
    }
}
