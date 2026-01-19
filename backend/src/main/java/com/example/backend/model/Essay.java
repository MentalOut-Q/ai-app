package com.example.backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Entity
@Table(name = "essay")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Essay {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // 关键：指定自增策略
    private Long id;

    private String title;

    @Column(columnDefinition = "MEDIUMTEXT")
    private String content;

    @Column(columnDefinition = "MEDIUMTEXT")
    private String correctedContent;

    //private Date createdAt;

    private int score;
}
