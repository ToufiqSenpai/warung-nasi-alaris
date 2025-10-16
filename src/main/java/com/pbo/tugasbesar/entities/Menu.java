package com.pbo.tugasbesar.entities;

import com.pbo.tugasbesar.enums.MenuCategory;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.SQLDelete;

import java.time.LocalDateTime;

@Entity
@SQLDelete(sql = "UPDATE menu SET deleted_at = NOW() WHERE id = ?")
@EqualsAndHashCode(callSuper = true)
@Data
public class Menu extends BaseEntity {
    private String name;

    @Enumerated(EnumType.STRING)
    private MenuCategory category;
    private double price;
    private int stock;
    private boolean available;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public boolean isDeleted() {
        return deletedAt != null;
    }
}
