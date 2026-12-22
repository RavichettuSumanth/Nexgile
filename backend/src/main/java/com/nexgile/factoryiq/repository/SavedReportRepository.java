package com.nexgile.factoryiq.repository;

import com.nexgile.factoryiq.entity.SavedReport;

import java.util.Optional;

public interface SavedReportRepository extends BaseRepository<SavedReport> {
    Optional<SavedReport> findByShareToken(String token);
}
