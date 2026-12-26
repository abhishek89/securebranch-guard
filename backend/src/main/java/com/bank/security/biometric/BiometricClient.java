package com.bank.security.biometric;

import com.bank.security.dto.BiometricResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.client.MultipartBodyBuilder;

import java.io.IOException;
import java.util.Map;

@Component
public class BiometricClient {
    private final RestClient restClient;
    private final String baseUrl;

    public BiometricClient(RestClient.Builder builder,
                           @Value("${biometric.service.url:http://localhost:8000}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
        this.baseUrl = baseUrl;
    }

    public Map register(String customerId, MultipartFile image) throws IOException {
//        MultipartBodyBuilder body = multipart(customerId, image);
//        return restClient.post().uri("/api/biometric/register")
//                .contentType(MediaType.MULTIPART_FORM_DATA)
//                .body(body.build()).retrieve().body(Map.class);
//        return restClient.post()
//                .uri("/api/biometric/register")
//                .contentType(MediaType.MULTIPART_FORM_DATA)
//                .body(body.build())
//                .retrieve()
//                .onStatus(
//                        status -> status.isError(),
//                        (request, response) -> {
//                            System.out.println(response.getBody());
//                        })
//                .body(Map.class);
        RestTemplate restTemplate = new RestTemplate();

        LinkedMultiValueMap<String, Object> body =
                new LinkedMultiValueMap<>();

        body.add("customerId", customerId);
        body.add("image", image.getResource());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        HttpEntity<MultiValueMap<String, Object>> request =
                new HttpEntity<>(body, headers);

        Map response = restTemplate.postForObject(
                baseUrl + "/api/biometric/register",
                request,
                Map.class
        );
        return response;
    }

//    public BiometricResult verify(String customerId, MultipartFile image) throws IOException {
//        MultipartBodyBuilder body = multipart(customerId, image);
//        return restClient.post().uri("/api/biometric/verify")
//                .contentType(MediaType.MULTIPART_FORM_DATA)
//                .body(body.build()).retrieve().body(BiometricResult.class);
//    }

    public BiometricResult verify(String customerId, MultipartFile image) throws IOException {

        LinkedMultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        body.add("customerId", customerId);
        body.add("image", image.getResource());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        HttpEntity<MultiValueMap<String, Object>> request =
                new HttpEntity<>(body, headers);

        RestTemplate restTemplate = new RestTemplate();

        ResponseEntity<BiometricResult> response =
                restTemplate.postForEntity(
                        baseUrl + "/api/biometric/verify",
                        request,
                        BiometricResult.class);

        return response.getBody();
    }


private MultipartBodyBuilder multipart(String customerId,
                                       MultipartFile image) throws IOException {

    MultipartBodyBuilder body = new MultipartBodyBuilder();

    body.part("customerId", customerId)
            .contentType(MediaType.TEXT_PLAIN);

    String filename = image.getOriginalFilename() == null
            ? "face.jpg"
            : image.getOriginalFilename();

    MediaType type = image.getContentType() == null
            ? MediaType.IMAGE_JPEG
            : MediaType.parseMediaType(image.getContentType());

    body.part("image", image.getResource())
            .filename(filename)
            .contentType(type);

    return body;
}
}
