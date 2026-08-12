package com.namestats.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.namestats.dto.KakaoBookDto;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class KakaoBookSearchService {

	private final RestTemplate restTemplate;
	private final ObjectMapper objectMapper = new ObjectMapper();

	@Value("${api.kakao-rest-api-key}")
	private String kakaoRestApiKey;

	private static final String BASE_URL =
			"https://dapi.kakao.com/v3/search/book";

	/**
	 * 카카오 API 한 페이지 최대 검색 결과
	 */
	private static final int PAGE_SIZE = 50;

	/**
	 * 기존 네이버 API의 display=100과 동일하게
	 * 최대 100건까지 조회
	 */
	private static final int MAX_RESULT_COUNT = 100;


	/**
	 * 도서 검색
	 *
	 * 카카오 API는 한 번에 최대 50건만 조회 가능하므로
	 * 최대 100건까지 조회하기 위해 페이지를 나누어 요청한다.
	 *
	 * @param query 검색어 또는 ISBN
	 * @return 도서 검색 결과
	 */
	public List<KakaoBookDto> searchBookByQuery(String query) {

		List<KakaoBookDto> result = new ArrayList<>();

		try {

			for (int page = 1;
					result.size() < MAX_RESULT_COUNT;
					page++) {

				// URI 구성
				String uri = UriComponentsBuilder
						.fromHttpUrl(BASE_URL)
						.queryParam("query", query)
						.queryParam("page", page)
						.queryParam("size", PAGE_SIZE)
						.build()
						.toUriString();


				// 헤더 설정
				HttpHeaders headers = new HttpHeaders();

				headers.set(
						HttpHeaders.AUTHORIZATION,
						"KakaoAK " + kakaoRestApiKey
						);

				headers.setAccept(
						Collections.singletonList(
								MediaType.APPLICATION_JSON
								)
						);


				// HttpEntity 생성
				HttpEntity<String> entity =
						new HttpEntity<>(headers);


				// API 호출
				ResponseEntity<String> response =
						restTemplate.exchange(
								uri,
								HttpMethod.GET,
								entity,
								String.class
								);


				// JSON 파싱
				JsonNode root =
						objectMapper.readTree(response.getBody());


				// 검색 결과
				JsonNode documents =
						root.path("documents");


				if (documents.isArray()) {

					for (JsonNode document : documents) {

						KakaoBookDto book =
								objectMapper.treeToValue(
										document,
										KakaoBookDto.class
										);


						/*
						 * ISBN 처리
						 *
						 * 1. ISBN-13이 있으면 ISBN-13 사용
						 * 2. ISBN-13이 없으면 ISBN-10 사용
						 * 3. "-"가 포함되어 있으면 제거
						 */
						book.setIsbn(
								extractIsbn(book.getIsbn())
								);


						result.add(book);


						// 최대 100건까지만 반환
						if (result.size() >= MAX_RESULT_COUNT) {
							break;
						}
					}
				}


				/*
				 * 마지막 페이지라면
				 * 더 이상 API 호출하지 않음
				 */
				boolean isEnd =
						root.path("meta")
						.path("is_end")
						.asBoolean(true);

				if (isEnd) {
					break;
				}
			}

		} catch (HttpClientErrorException e) {

			System.err.println(
					"KAKAO API 오류: "
							+ e.getStatusCode()
							+ " - "
							+ e.getResponseBodyAsString()
					);

		} catch (Exception e) {

			e.printStackTrace();
		}

		return result;
	}


	/**
	 * ISBN 추출
	 *
	 * ISBN-13을 우선적으로 반환하고,
	 * ISBN-13이 없으면 ISBN-10을 반환한다.
	 *
	 * 예)
	 *
	 * 9788937460449 8937460440
	 * -> 9788937460449
	 *
	 * 8937460440
	 * -> 8937460440
	 *
	 * 9788937460449
	 * -> 9788937460449
	 *
	 * 978-89-374-6044-9 89-374-6044-0
	 * -> 9788937460449
	 */
	private String extractIsbn(String isbn) {

		if (isbn == null || isbn.isBlank()) {
			return null;
		}


		// 공백 기준으로 ISBN 분리
		String[] isbnList =
				isbn.trim().split("\\s+");


		String isbn10 = null;


		for (String value : isbnList) {

			// 하이픈 제거
			String normalized =
					value.replaceAll("-", "");


			/*
			 * ISBN-13 우선
			 */
			if (normalized.length() == 13) {
				return normalized;
			}


			/*
			 * ISBN-13이 없을 경우를 대비하여
			 * ISBN-10 임시 저장
			 */
			if (normalized.length() == 10) {
				isbn10 = normalized;
			}
		}


		/*
		 * ISBN-13이 없으면 ISBN-10 반환
		 */
		return isbn10;
	}
}
