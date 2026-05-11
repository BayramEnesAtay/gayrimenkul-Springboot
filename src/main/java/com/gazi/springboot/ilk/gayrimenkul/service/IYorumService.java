package com.gazi.springboot.ilk.gayrimenkul.service;

import com.gazi.springboot.ilk.gayrimenkul.entity.Yorum;

import java.util.List;

public interface IYorumService {
    List<Yorum> ilanaAitYorumlariGetir(Long ilanId);
    void yorumEkle(Long ilanId, Long kullaniciId, Yorum yorum);
    void yorumSil(Long yorumId, Long mevcutKullaniciId);
    List<Yorum> kullanicininYorumlariniGetir(Long kullaniciId);
}
