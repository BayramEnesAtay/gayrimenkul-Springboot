package com.gazi.springboot.ilk.gayrimenkul.service;

import com.gazi.springboot.ilk.gayrimenkul.entity.Ilan;
import com.gazi.springboot.ilk.gayrimenkul.entity.Kullanici;
import com.gazi.springboot.ilk.gayrimenkul.entity.Yorum;
import com.gazi.springboot.ilk.gayrimenkul.repository.IlanRepository;
import com.gazi.springboot.ilk.gayrimenkul.repository.KullaniciRepository;
import com.gazi.springboot.ilk.gayrimenkul.repository.YorumRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class YorumService implements IYorumService  {

    private final YorumRepository yorumRepository;
    private final IlanRepository ilanRepository;
    private final KullaniciRepository kullaniciRepository;

    public YorumService(YorumRepository yorumRepository, KullaniciRepository kullaniciRepository, IlanRepository ilanRepository){
        this.yorumRepository = yorumRepository;
        this.kullaniciRepository = kullaniciRepository;
        this.ilanRepository = ilanRepository;
    }

    @Override
    public List<Yorum> ilanaAitYorumlariGetir(Long ilanId) {
        return yorumRepository.findByIlanId(ilanId);
    }

    @Override
    @Transactional
    public void yorumEkle(Long ilanId, Long kullaniciId, Yorum yorum) {
        Ilan ilan = ilanRepository.findById(ilanId)
                .orElseThrow(() -> new RuntimeException("Yorum yapılmak istenen ilan bulunamadı!"));

        Kullanici kullanici = kullaniciRepository.findById(kullaniciId)
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı!"));

        yorum.setIlan(ilan);
        yorum.setKullanici(kullanici);

        yorumRepository.save(yorum);
    }

    @Override
    public void yorumSil(Long yorumId, Long mevcutKullaniciId) {
        Optional<Yorum> yorumOpt = yorumRepository.findById(yorumId);

        if (yorumOpt.isPresent()) {
            Yorum yorum = yorumOpt.get();

            if (Objects.equals(mevcutKullaniciId, yorum.getKullanici().getId())) {
                yorumRepository.deleteById(yorumId);
            }else {
                throw new RuntimeException("Silmek için yetkliniz bulunmamaktadır!");
            }
        }else{
            throw new RuntimeException("Silinecek yorum bulunamadı!");
        }
    }

    @Override
    public List<Yorum> kullanicininYorumlariniGetir(Long kullaniciId) {
        return yorumRepository.findByKullaniciId(kullaniciId);
    }
}
