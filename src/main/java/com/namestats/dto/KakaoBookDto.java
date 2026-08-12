package com.namestats.dto;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class KakaoBookDto {

	private String title;

	private String contents;

	private String url;

	private String isbn;

	private String datetime;

	private List<String> authors;

	private String publisher;

	private List<String> translators;

	private Integer price;

	private Integer sale_price;

	private String thumbnail;

	private String status;

	/**
	 * 기존 화면에서 사용하던 image 필드 호환용
	 *
	 * 카카오 API에서는 thumbnail로 제공되지만
	 * Thymeleaf에서는 기존과 동일하게 ${book.image} 사용 가능
	 */
	public String getImage() {
		return thumbnail;
	}

	public String getAuthor() {

		if (authors == null || authors.isEmpty()) {
			return "";
		}

		return String.join(", ", authors);
	}

	public String getPubdate() {

		if (datetime == null || datetime.isBlank()) {
			return "";
		}

		try {
			OffsetDateTime dateTime =
					OffsetDateTime.parse(datetime);

			return dateTime.format(
					DateTimeFormatter.ofPattern("yyyy-MM-dd")
					);

		} catch (Exception e) {
			return "";
		}
	}
}