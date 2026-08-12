package com.namestats.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.namestats.dto.KakaoBookDto;
import com.namestats.service.KakaoBookSearchService;
import com.namestats.service.KcisaRecommendedBookService;
import com.namestats.service.RecommendedBookExcelImportService;
import com.namestats.vo.KcisaRecommendedBook;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class RecommededBookApiController {

	
    private final RecommendedBookExcelImportService recommendedBookExcelImportService;
    private final KcisaRecommendedBookService kcisaRecommendedBookService;
    private final KakaoBookSearchService kakaoBookSearchService;
    
    @GetMapping("/excel-import-recommendedbooks")
    public String excelImportRecommendedBooks() {
    	recommendedBookExcelImportService.importExcelData();
        return "사서 추천 도서 excel import 완료";
    }

    @GetMapping("/api-import-recommendedbooks")
    public String apiImportRecommendedBooks() {
    	kcisaRecommendedBookService.fetchAndSaveBooks();
        return "사서 추천 도서 API import 완료";
    }

    @GetMapping("/searchKcisaBook")
    public ResponseEntity<KcisaRecommendedBook> searchKcisaBook(
            @RequestParam String title,
            @RequestParam String isbn) {

        // title로 DB에서 추천도서 정보 조회
        KcisaRecommendedBook book =
                kcisaRecommendedBookService.searchKcisaBook(
                        normalizeTitle(title)
                );

        // ISBN으로 카카오 API에서 도서 이미지 조회
        List<KakaoBookDto> bookList =
                kakaoBookSearchService.searchBookByQuery(isbn);

        // ISBN으로 카카오 조회 결과가 없으면 title로 다시 조회
        if (bookList.isEmpty()) {
            bookList =
                    kakaoBookSearchService.searchBookByQuery(title);
        }

        // 검색 결과가 있으면 카카오의 thumbnail을 이미지로 저장
        if (!bookList.isEmpty()) {
            book.setImage(bookList.get(0).getThumbnail());
        }

        return ResponseEntity.ok(book);
    }
	private String normalizeTitle(String title) {
	    return title == null ? "" :
	        title.trim()
	             .replaceAll("[ \\n\\t]", "")    // 공백, 줄바꿈, 탭 제거
	             .toLowerCase()
	             .replaceAll("[^가-힣a-z0-9]", "");  // 한글/영문/숫자 외 제거
	}
}