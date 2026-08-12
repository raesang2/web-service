package com.namestats.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.namestats.dto.KakaoBookDto;
import com.namestats.service.KakaoBookSearchService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class KakaoBookSearchApiController {

    private final KakaoBookSearchService kakaoBookSearchService;

    @GetMapping("/kakaoSearchBooks")
    public ResponseEntity<List<KakaoBookDto>> searchBooks(
            @RequestParam(required = true) String query
    ) {

        List<KakaoBookDto> kakaoBookDtoList =
                kakaoBookSearchService.searchBookByQuery(query);

        return ResponseEntity.ok(kakaoBookDtoList);
    }
}