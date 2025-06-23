package com.health.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.sql.Timestamp;

@Entity
@Table(name = "hot_question")
@Data
public class HotQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "question", unique = true, nullable = false)
    private String question;

    @Column(name = "count", nullable = false)
    private Integer count;

    @Column(name = "last_asked", nullable = false)
    private Timestamp lastAsked;


}