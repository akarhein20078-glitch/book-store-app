package org.meobook.bookstore.dtos;

import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
public class BookDto {
    private String title;
    private String author;
    private String publishedDate;
    private String description;
    private MultipartFile bookCover; //(bookCoverUrl)
    private Double price;
    private Integer stock;
    private Integer categoryId;
}
