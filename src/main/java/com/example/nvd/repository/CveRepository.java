package com.example.nvd.repository;



import com.example.nvd.model.Cve;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface CveRepository extends JpaRepository<Cve, String> {

    List<Cve> findByBaseScoreGreaterThanEqual(Double score);

    List<Cve> findByLastModifiedAfter(LocalDateTime date);

}