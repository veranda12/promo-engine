package com.promoengine.outlet.repository;

import com.promoengine.outlet.domain.Outlet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface OutletRepository extends JpaRepository<Outlet, UUID> {
}
