package com.gazi.springboot.ilk.gayrimenkul.repository;

import com.gazi.springboot.ilk.gayrimenkul.entity.Yorum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface YorumRepository extends JpaRepository<Yorum, Long> {

    // Belirli bir ilana ait tüm yorumları getir
    List<Yorum> findByIlanId(Long ilanId);

    // Belirli bir kullanıcının tüm yorumlarını getir
    List<Yorum> findByKullaniciId(Long kullaniciId);
}