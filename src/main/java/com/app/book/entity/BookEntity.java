 package com.app.book.entity;

import java.util.List;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import io.quarkus.runtime.util.StringUtil;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tbl_book")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookEntity extends PanacheEntity {

    @Column(name = "title", nullable = false)
    public String title;

    @Column(name = "author")
    public String author;

    public static List<BookEntity> findAllBooks() {
        return findAll().list();
    }
    
    public static BookEntity findBookById(Long id) {
		return findById(id);
    }

    public static List<BookEntity> searchBook(String title, String author) {
        var query = new StringBuilder("1=1");
        var params = new java.util.HashMap<String, Object>();

        if (!StringUtil.isNullOrEmpty(title)) {
            query.append(" AND LOWER(title) LIKE :title");
            params.put("title", "%" + title.trim().toLowerCase() + "%");
        }

        if (!StringUtil.isNullOrEmpty(author)) {
            query.append(" AND LOWER(author) LIKE :author");
            params.put("author", "%" + author.trim().toLowerCase() + "%");
        }

        return find(query.toString(), params).list();
    }
}
