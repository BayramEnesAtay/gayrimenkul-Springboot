package com.gazi.springboot.ilk.gayrimenkul.repository;

import com.gazi.springboot.ilk.gayrimenkul.entity.Ilan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface IlanRepository extends JpaRepository<Ilan, Long> {

    // Başlığa göre arama
    List<Ilan> findByBaslikContainingIgnoreCase(String baslik);

    // Konuma göre arama
    List<Ilan> findByKonumContainingIgnoreCase(String konum);

    // Fiyat aralığına göre arama
    List<Ilan> findByFiyatBetween(Double min, Double max);

    // Hem başlık hem konum aynı anda aranıyor — JPQL
    @Query("SELECT i FROM Ilan i WHERE " +
            "LOWER(i.baslik) LIKE LOWER(CONCAT('%', :ara, '%')) OR " +
            "LOWER(i.konum) LIKE LOWER(CONCAT('%', :ara, '%'))")
    List<Ilan> aramaYap(@Param("ara") String ara);
}