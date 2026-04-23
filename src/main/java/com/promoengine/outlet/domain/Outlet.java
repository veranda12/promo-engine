package com.promoengine.outlet.domain;

import com.promoengine.shared.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "outlets")
@Getter
@Setter
public class Outlet extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String address;

    @Column
    private String city;

    @Column(nullable = false)
    private String timezone = "Asia/Jakarta";

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    // Optional metadata field
    @Column(columnDefinition = "jsonb")
    private String metadata = "{}";
}
