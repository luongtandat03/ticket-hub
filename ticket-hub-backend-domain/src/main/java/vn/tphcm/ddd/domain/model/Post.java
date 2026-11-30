/*
 * @ (#) PostSection.java       1.0     11/26/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.domain.model;
/*
 * @author: Luong Tan Dat
 * @date: 11/26/2026
 */

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tbl_post")
@Entity
@Builder
public class Post extends AbstractEntity<String>{
    private String slug;

    private String title;

    private String subtitle;

    private String excerpt;

    private String coverUrl;

    private String authorName;

    private String authorAvatar;

    private int readMinutes;

    @JdbcTypeCode(SqlTypes.JSON)
    private List<PostSection> sections;

    private long viewCount;

    private LocalDateTime publishedAt;

    private int status;
}
