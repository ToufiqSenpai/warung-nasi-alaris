package com.pbo.tugasbesar.entities;

import com.pbo.tugasbesar.entities.listeners.CustomIdEntityListener;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@MappedSuperclass
@EntityListeners({AuditingEntityListener.class, CustomIdEntityListener.class})
@Getter
public abstract class BaseEntity {

    @Id
    @Column(name = "id", updatable = false, nullable = false, unique = true, length = 20)
    @Setter
    private String id;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}